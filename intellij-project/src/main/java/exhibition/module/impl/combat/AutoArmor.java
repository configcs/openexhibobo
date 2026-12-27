package exhibition.module.impl.combat;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.KillAura;
import client.network.PacketUtil;
import client.util.CombatUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.other.ChestStealer;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;

public class AutoArmor extends Module {
   public Timer timer = new Timer();
   public boolean openedSilently;
   public Setting invOnly = new Setting("INV-ONLY", true, "Only clean when inventory is open.");
   public Setting attacking = new Setting("ATTACKING", true, "Does not remove armor when attacking players.");
   public Setting noMoving = new Setting("NO-MOVING", false, "Do not change when is moving.");
   public static boolean equippingArmor = false;
   public static final long COOLDOWN_OFFSET = -100L;

   public AutoArmor(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.attacking.getText(), this.attacking);
      this.settingMap.put(this.noMoving.getText(), this.noMoving);
   }

   public static boolean isEquipping() {
      return equippingArmor;
   }

   public void onToggle() {
      equippingArmor = false;
   }

   public Category getCategory() {
      return Category.category_3;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer.capabilities.allowEdit && !AutoSword.isSwapping() && !(mc.currentScreen instanceof GuiContainer) && !AutoPot.splashing && mc.thePlayer.openContainer == mc.thePlayer.inventoryContainer && !ChestStealer.missRoll && !HypixelUtil.isScoreboardLineContaining("Game end")) {
         if (!(Boolean)this.noMoving.getValue() || !CombatUtil.isMoving()) {
            PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
            if (var3.isPre()) {
               equippingArmor = false;
               KillAura var4 = (KillAura)Client.getModuleManager().getObjectForClass(KillAura.class);
               boolean var5 = (Boolean)this.attacking.getValue() && var4.isEnabled() && KillAura.getEntityLivingBase_2() != null;
               boolean var6 = mc.currentScreen instanceof GuiInventory;
               boolean var7 = (Boolean)this.invOnly.getValue() && (mc.currentScreen == null || mc.currentScreen instanceof GuiChat) || var6;
               if (mc.thePlayer != null && var7) {
                  int var8 = -1;
                  double var9 = (double)-1.0F;
                  int var11 = -1;
                  boolean var12 = false;

                  for(int var13 = 9; var13 < 45; ++var13) {
                     ItemStack var14 = mc.thePlayer.inventoryContainer.getSlot(var13).getStack();
                     if (var14 != null && this.isItemStack_2(var14)) {
                        double var15 = this.getDoubleForItemStack(var14);
                        if (var15 > var9) {
                           var12 = true;
                           var8 = var13;
                           var9 = var15;
                        }
                     }
                  }

                  if (!var12) {
                     var9 = (double)-1.0F;

                     for(int var18 = 9; var18 < 45; ++var18) {
                        ItemStack var19 = mc.thePlayer.inventoryContainer.getSlot(var18).getStack();
                        if (var19 != null && this.isItemStack(var19)) {
                           if (var11 == -1 & !var5) {
                              var11 = this.getIntForItemStack(var19);
                           }

                           double var20 = this.getDoubleForItemStack(var19);
                           if (var20 > var9) {
                              var8 = var18;
                              var9 = var20;
                           }
                        }
                     }
                  }

                  if (var8 != -1) {
                     equippingArmor = true;
                     if (this.timer.matches((long)((double)50.0F + Math.random() * (double)200.0F))) {
                        if (!this.openedSilently && !var6) {
                           PacketUtil.processPacket_2(new C16PacketClientStatus(C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT));
                           this.openedSilently = true;
                        }

                        if (var11 != -1) {
                           mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, 4 + var11, 0, 4, mc.thePlayer);
                           this.timer.resetWithDelay(COOLDOWN_OFFSET);
                        } else {
                           mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, var8, 0, 1, mc.thePlayer);
                           this.timer.reset();
                        }
                     }
                  } else {
                     if (this.openedSilently && !var6) {
                        PacketUtil.processPacket_2(new C0DPacketCloseWindow(mc.thePlayer.inventoryContainer.windowId));
                        this.openedSilently = false;
                     }

                     this.timer.reset();
                     equippingArmor = false;
                  }
               } else {
                  equippingArmor = false;
                  this.timer.reset();
               }

            }
         }
      } else {
         this.timer.reset();
         equippingArmor = false;
      }
   }

   public boolean isItemStack(ItemStack var1) {
      try {
         if (var1.getItem() instanceof ItemArmor) {
            if (mc.thePlayer.getEquipmentInSlot(1) != null && var1.getUnlocalizedName().contains("boots") && this.getDoubleForItemStack(var1) > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(1))) {
               return true;
            }

            if (mc.thePlayer.getEquipmentInSlot(2) != null && var1.getUnlocalizedName().contains("leggings") && this.getDoubleForItemStack(var1) > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(2))) {
               return true;
            }

            if (mc.thePlayer.getEquipmentInSlot(3) != null && var1.getUnlocalizedName().contains("chestplate") && this.getDoubleForItemStack(var1) > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(3))) {
               return true;
            }

            if (mc.thePlayer.getEquipmentInSlot(4) != null && var1.getUnlocalizedName().contains("helmet") && this.getDoubleForItemStack(var1) > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(4))) {
               return true;
            }
         }

         return false;
      } catch (Exception var3) {
         return false;
      }
   }

   public int getIntForItemStack(ItemStack var1) {
      if (var1.getItem() instanceof ItemArmor) {
         if (mc.thePlayer.getEquipmentInSlot(3) != null && var1.getUnlocalizedName().contains("chestplate") && this.getDoubleForItemStack(var1) > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(3))) {
            return 2;
         }

         if (mc.thePlayer.getEquipmentInSlot(2) != null && var1.getUnlocalizedName().contains("leggings") && this.getDoubleForItemStack(var1) > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(2))) {
            return 3;
         }

         if (mc.thePlayer.getEquipmentInSlot(1) != null && var1.getUnlocalizedName().contains("boots") && this.getDoubleForItemStack(var1) > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(1))) {
            return 4;
         }

         if (mc.thePlayer.getEquipmentInSlot(4) != null && var1.getUnlocalizedName().contains("helmet") && this.getDoubleForItemStack(var1) > this.getDoubleForItemStack(mc.thePlayer.getEquipmentInSlot(4))) {
            return 1;
         }
      }

      return -1;
   }

   public boolean isItemStack_2(ItemStack var1) {
      return var1.getItem() instanceof ItemArmor && (mc.thePlayer.getEquipmentInSlot(1) == null && var1.getUnlocalizedName().contains("boots") || mc.thePlayer.getEquipmentInSlot(2) == null && var1.getUnlocalizedName().contains("leggings") || mc.thePlayer.getEquipmentInSlot(3) == null && var1.getUnlocalizedName().contains("chestplate") || mc.thePlayer.getEquipmentInSlot(4) == null && var1.getUnlocalizedName().contains("helmet"));
   }

   public double getDoubleForItemStack(ItemStack var1) {
      return var1.getItem() instanceof ItemArmor ? (double)((ItemArmor)var1.getItem()).damageReduceAmount + (double)((100 - ((ItemArmor)var1.getItem()).damageReduceAmount) * EnchantmentHelper.getEnchantmentLevel(Enchantment.o.effectId, var1)) * 0.0075 : (double)0.0F;
   }
}
