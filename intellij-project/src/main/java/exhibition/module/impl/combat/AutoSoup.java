package exhibition.module.impl.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.management.SettingGroup;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.network.PacketUtil;
import client.util.ProtocolVersionUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class AutoSoup extends Module {
   public Timer timer = new Timer();
   public String delaySettingKey = "DELAY";
   public String healthSettingKey = "HEALTH";
   public final Setting soup = new Setting("SOUP", true);
   public final Setting heads = new Setting("HEADS", true);
   public final Setting mutton = new Setting("MUTTON", true);
   public final Setting gapples = new Setting("GAPPLES", true);
   public final Setting steak = new Setting("STEAK", true);
   public final Setting bread = new Setting("BREAD", true);
   public final Setting healingEgg = new Setting("HEALING EGG", true);
   public final Setting resHealth = new Setting("RES-HEALTH", 8.75, "Maximum health before consuming Mutton.", 0.25, 0.5, 10.0);
   public static boolean consuming = false;
   public int soupSlot = -1;
   public int previousSlot = -1;
   public final Item[] itemArray = new Item[]{Items.skull, Items.baked_potato, Items.magma_cream, Items.mutton};

   public AutoSoup(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.healthSettingKey, new Setting(this.healthSettingKey, 15.5, "Maximum health before healing.", 0.5, 1.0, 20.0));
      this.settingMap.put(this.delaySettingKey, new Setting(this.delaySettingKey, 350, "Delay before healing again.", 50.0, 100.0, 1000.0));
      this.isSetting(
         new Setting(
            "CONSUMABLES",
            new SettingGroup("Consumables", new Setting[]{this.soup, this.heads, this.mutton, this.gapples, this.steak, this.bread, this.healingEgg})
         )
      );
      this.isSetting(this.resHealth);
   }

   @Override
   public Category getCategory() {
      return Category.category;
   }

   @EventSubscribe(x = PlayerMotionEvent.class)
   @Override
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent var3) {
         if (var3.isPre()) {
            int var4 = this.findHealingSlot();
            float var5 = ((Number)((Setting)this.settingMap.get(this.healthSettingKey)).getValue()).floatValue();
            boolean var6 = var4 != -1
               && mc.thePlayer.inventoryContainer.getSlot(var4).getHasStack()
               && mc.thePlayer.inventoryContainer.getSlot(var4).getStack().getItem() == Items.cooked_beef;
            boolean var7 = var4 != -1
                  && mc.thePlayer.inventoryContainer.getSlot(var4).getHasStack()
                  && mc.thePlayer.inventoryContainer.getSlot(var4).getStack().getItem() == Items.mutton
                  && mc.thePlayer.getMaxHealth() == 20.0F
               ? mc.thePlayer.getHealth() / 2.0F <= ((Number)this.resHealth.getValue()).floatValue()
               : mc.thePlayer.getHealth() / mc.thePlayer.getMaxHealth() <= ((Number)this.resHealth.getValue()).floatValue() / 10.0F;
            boolean var8 = (
                  mc.thePlayer.getMaxHealth() == 20.0F
                     ? mc.thePlayer.getHealth() <= var5
                     : mc.thePlayer.getHealth() / mc.thePlayer.getMaxHealth() <= var5 / 20.0F
               )
               || var6 && mc.thePlayer.getFoodStats().needFood()
               || var7;
            KillAura var9 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);
            if (this.soupSlot != -1 && consuming) {
               PacketUtil.processPacket(new C03PacketPlayer(var3.isOnGround()));
               PacketUtil.processPacket(new C09PacketHeldItemChange((this.soupSlot + 1) % 9));
               PacketUtil.processPacket(new C09PacketHeldItemChange(this.soupSlot));
               PacketUtil.processPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
               PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
               if (var9.isEnabled() && var9.autoBlockActive && KillAura.getEntityLivingBase_2() != null) {
                  var9.autoBlockActive = false;
               }

               consuming = false;
               this.soupSlot = -1;
               this.previousSlot = -1;
               return;
            }

            if (var4 != -1 && var8 && this.timer.matches(((Number)((Setting)this.settingMap.get(this.delaySettingKey)).getValue()).longValue())) {
               int var10 = 6;
               if (var4 > 36) {
                  var10 = var4 - 36;
               } else {
                  this.clickSlot(var4, 6);
               }

               ItemStack var11 = mc.thePlayer.inventoryContainer.getSlot(var4).getStack();
               if (ProtocolVersionUtil.isProtocolAbove47() && HypixelUtil.isOnHypixel() && var11 != null && this.isItem(var11.getItem())) {
                  this.soupSlot = var10;
                  this.previousSlot = mc.thePlayer.inventory.currentItem;
                  if (var9.isEnabled() && var9.autoBlockActive || mc.thePlayer.isBlocking()) {
                     PacketUtil.processPacket(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
                  }

                  PacketUtil.processPacket(new C09PacketHeldItemChange(this.soupSlot));
                  PacketUtil.processPacket(new C08PacketPlayerBlockPlacement(var11));
                  PacketUtil.processPacket(new C09PacketHeldItemChange((this.soupSlot + 1) % 9));
                  PacketUtil.processPacket(new C09PacketHeldItemChange(this.soupSlot));
               } else {
                  int var12 = mc.thePlayer.inventory.currentItem;
                  PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var10));
                  PacketUtil.processPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getCurrentItem()));
                  PacketUtil.processPacket(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var12));
               }

               consuming = true;
               this.timer.reset();
            } else {
               consuming = false;
            }
         } else if (this.soupSlot != -1 && this.previousSlot == 1) {
         }
      }
   }

   public boolean isItem(Item var1) {
      for (Item var6 : this.itemArray) {
         if (var1 == var6) {
            return false;
         }
      }

      return true;
   }

   public void clickSlot(int var1, int var2) {
      mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, var1, var2, 2, mc.thePlayer);
   }

   public int findHealingSlot() {
      Minecraft var2 = Minecraft.getMinecraft();
      int var3 = -1;
      byte var4 = -1;
      boolean var5 = HypixelUtil.isScoreboardTitleContaining("PIT");
      float var6 = ((Number)((Setting)this.settingMap.get(this.healthSettingKey)).getValue()).floatValue();
      boolean var7 = var2.thePlayer.getMaxHealth() == 20.0F
         ? var2.thePlayer.getHealth() <= var6
         : var2.thePlayer.getHealth() / var2.thePlayer.getMaxHealth() <= var6 / 20.0F;
      boolean var8 = (
            !var2.thePlayer.isPotionActive(Potion.regeneration)
               || var2.thePlayer.getAbsorptionAmount() <= 0.0F
               || var2.thePlayer.isPotionActive(Potion.regeneration) && var2.thePlayer.getActivePotionEffect(Potion.regeneration).getDuration() < 5
         )
         && var7;
      boolean var9 = var2.thePlayer.getMaxHealth() == 20.0F
         ? var2.thePlayer.getHealth() / 2.0F <= ((Number)this.resHealth.getValue()).floatValue()
         : var2.thePlayer.getHealth() / var2.thePlayer.getMaxHealth() <= ((Number)this.resHealth.getValue()).floatValue() / 10.0F;
      int var10 = 9;
      if (var10 < 45) {
         if (var2.thePlayer.inventoryContainer.getSlot(var10).getHasStack()) {
            ItemStack var11 = var2.thePlayer.inventoryContainer.getSlot(var10).getStack();
            Item var12 = var11.getItem();
            boolean var13 = (Boolean)this.mutton.getValue() && var12 == Items.mutton && var9 && !var2.thePlayer.isPotionActive(Potion.resistance);
            boolean var14 = (Boolean)this.healingEgg.getValue() && var8 && var11.getDisplayName().equalsIgnoreCase("§cFirst-Aid Egg");
            boolean var15 = (Boolean)this.heads.getValue() && var8 && (var12 == Items.skull || var12 == Items.baked_potato || var12 == Items.magma_cream);
            if (var4 < 1 && var15) {
               var3 = var10;
               var4 = 1;
            }

            if (var4 < 2 && var14) {
               var3 = var10;
               var4 = 2;
            }

            if (var4 < 3 && var13) {
               var3 = var10;
               var4 = 3;
            }

            label159:
            if (ProtocolVersionUtil.isProtocolAbove47() && (var12 == Items.golden_apple || var12 == Items.cooked_beef || var12 == Items.bread)) {
               if (var5) {
                  if ((Boolean)this.gapples.getValue() && var4 < 3 && var8 && var12 == Items.golden_apple) {
                     var3 = var10;
                     var4 = 3;
                  }

                  if ((Boolean)this.bread.getValue()
                     && var4 < 2
                     && var12 == Items.bread
                     && (
                        !var2.thePlayer.isPotionActive(Potion.regeneration)
                           || var2.thePlayer.isPotionActive(Potion.regeneration)
                              && var2.thePlayer.getActivePotionEffect(Potion.regeneration).getAmplifier() < 2
                     )) {
                     var3 = var10;
                     var4 = 2;
                  }

                  if (!(Boolean)this.steak.getValue() || var4 >= 2 || !var8 || var12 != Items.cooked_beef) {
                     break label159;
                  }

                  var3 = var10;
                  var4 = 2;
               }

               if ((Boolean)this.gapples.getValue() && var4 < 3 && var8 && var12 == Items.golden_apple) {
                  var3 = var10;
                  var4 = 3;
               }

               if ((Boolean)this.steak.getValue() && var4 < 1 && var2.thePlayer.getFoodStats().needFood() && var12 == Items.cooked_beef) {
                  var3 = var10;
                  var4 = 1;
               }

               if ((Boolean)this.bread.getValue() && var4 < 1 && var2.thePlayer.getFoodStats().needFood() && var12 == Items.bread) {
                  var3 = var10;
                  var4 = 1;
               }
            }

            if (var4 == -1 && var12 == Items.mushroom_stew) {
               var3 = var10;
               boolean var16 = false;
            }
         }

         var10++;
      }

      return var3;
   }
}
