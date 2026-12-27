package exhibition.module.impl.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.module.movement.Scaffold;
import client.network.PacketUtil;
import client.util.CombatUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.util.Timer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;

public class AutoSword extends Module {
   public Timer timer = new Timer();
   public String swapSettingKey = "SWAP";
   public String gapplesSettingKey = "GAPPLES";
   public Setting invOnly = new Setting("INV-ONLY", true, "Only clean when inventory is open.");
   public Setting useSwap = new Setting("USE-SWAP", false, "Swaps to your sword even if you are using an item/eating.");
   public Setting replace = new Setting("REPLACE", true, "Replaces your sword slot with the best sword. Gapples too.");
   public Setting noMoving = new Setting("NO-MOVING", true, "Only when Player is not Moving.");
   public static boolean swappedItem = false;

   public AutoSword(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.swapSettingKey, new Setting(this.swapSettingKey, false, "Swaps to sword when attacking."));
      this.settingMap.put(this.gapplesSettingKey, new Setting(this.gapplesSettingKey, false, "Automatically moves gapples to the desired slot."));
      this.isSetting(this.useSwap);
      this.isSetting(this.replace);
      this.isSetting(this.noMoving);
      this.settingMap.put("SLOT", new Setting("SLOT", 1, "Slot number to put your sword in.", (double)1.0F, (double)1.0F, (double)9.0F));
      this.settingMap.put("GAPPLE-SLOT", new Setting("GAPPLE-SLOT", 1, "Slot number to put your gapples in.", (double)1.0F, (double)1.0F, (double)9.0F));
   }

   public Category getCategory() {
      return Category.category;
   }

   public void onToggle() {
      swappedItem = false;
   }

   public static boolean isSwapping() {
      return swappedItem;
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (!AutoArmor.isEquipping() && !(mc.currentScreen instanceof GuiContainer) && !AutoSoup.consuming && !AutoPot.splashing && mc.thePlayer.openContainer == mc.thePlayer.inventoryContainer) {
         if ((Boolean)this.noMoving.getValue() && CombatUtil.isMoving()) {
            this.timer.resetWithDelay(0L);
            swappedItem = false;
         } else {
            swappedItem = false;
            if (mc.currentScreen == null) {
               int var3 = ((Number)((Setting)this.settingMap.get("SLOT")).getValue()).intValue() - 1;
               boolean var4 = mc.currentScreen instanceof GuiInventory;
               boolean var5 = (Boolean)this.invOnly.getValue() && (mc.currentScreen == null || mc.currentScreen instanceof GuiChat) || var4;
               if ((Boolean)this.replace.getValue() && var5) {
                  boolean var6 = false;

                  for(int var7 = 9; var7 < 45; ++var7) {
                     if (mc.thePlayer.inventoryContainer.getSlot(var7).getHasStack()) {
                        Item var8 = mc.thePlayer.inventoryContainer.getSlot(var7).getStack().getItem();
                        if (var8 instanceof ItemSword) {
                           float var9 = this.getFloatForItemStack(mc.thePlayer.inventoryContainer.getSlot(var7).getStack());
                           float var10 = this.getFloatForItemStack(mc.thePlayer.inventoryContainer.getSlot(36 + var3).getStack());
                           if (var9 > var10 && var7 - 36 != var3) {
                              var6 = true;
                              if (this.timer.matches(300L)) {
                                 if (!var4) {
                                    PacketUtil.processPacket_2(new C16PacketClientStatus(C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT));
                                 }

                                 this.moveItem(var7, var3);
                                 this.timer.reset();
                                 swappedItem = true;
                                 return;
                              }
                              break;
                           }
                        }
                     }
                  }

                  boolean var12 = false;
                  if ((Boolean)((Setting)this.settingMap.get(this.gapplesSettingKey)).getValue()) {
                     int var14 = ((Number)((Setting)this.settingMap.get("GAPPLE-SLOT")).getValue()).intValue() - 1;

                     for(int var15 = 9; var15 < 45; ++var15) {
                        if (mc.thePlayer.inventoryContainer.getSlot(var15).getHasStack()) {
                           Item var16 = mc.thePlayer.inventoryContainer.getSlot(var15).getStack().getItem();
                           if (var16 instanceof ItemAppleGold && (!mc.thePlayer.inventoryContainer.getSlot(36 + var14).getHasStack() || !(mc.thePlayer.inventoryContainer.getSlot(36 + var14).getStack().getItem() instanceof ItemAppleGold))) {
                              var12 = true;
                              if (this.timer.matches(300L)) {
                                 if (!var4) {
                                    PacketUtil.processPacket_2(new C16PacketClientStatus(C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT));
                                 }

                                 this.moveItem(var15, var14);
                                 this.timer.reset();
                                 swappedItem = true;
                                 return;
                              }
                              break;
                           }
                        }
                     }
                  }

                  if (!var6 && !var12) {
                     this.timer.reset();
                  }

                  if (swappedItem && !var4) {
                     PacketUtil.processPacket_2(new C0DPacketCloseWindow(mc.thePlayer.inventoryContainer.windowId));
                  }
               }

               if ((Boolean)((Setting)this.settingMap.get(this.swapSettingKey)).getValue() && mc.thePlayer.inventory.currentItem != var3 && !AutoSoup.consuming && !AutoPot.splashing && !Client.getModuleManager().isClass(Scaffold.class) && ((Boolean)this.useSwap.getValue() || !mc.thePlayer.isUsingItem())) {
                  for(int var11 = 36; var11 < 45; ++var11) {
                     if (mc.thePlayer.inventoryContainer.getSlot(var11).getHasStack()) {
                        Item var13 = mc.thePlayer.inventoryContainer.getSlot(var11).getStack().getItem();
                        if (var13 instanceof ItemSword && (KillAura.getEntityLivingBase_2() != null || !((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).targetList.isEmpty())) {
                           mc.thePlayer.inventory.currentItem = var11 - 36;
                           mc.playerController.updateController();
                           break;
                        }
                     }
                  }
               }
            }

         }
      } else {
         this.timer.resetWithDelay(0L);
         swappedItem = false;
      }
   }

   public int getSwordHotbarSlot() {
      return ((Number)((Setting)this.settingMap.get("SLOT")).getValue()).intValue() - 1;
   }

   public void moveItem(int var1, int var2) {
      mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, var1, var2, 2, mc.thePlayer);
   }

   public float getFloatForItemStack(ItemStack var1) {
      return var1 != null && var1.getItem() instanceof ItemSword ? (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.h.effectId, var1) * 1.25F + ((ItemSword)var1.getItem()).getDamageVsEntity() + (float)EnchantmentHelper.getEnchantmentLevel(Enchantment.p.effectId, var1) * 0.01F : 0.0F;
   }
}
