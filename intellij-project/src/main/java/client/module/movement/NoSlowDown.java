package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.MovementInputEvent;
import client.event.PlayerMotionEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.ItemUtil;
import client.util.ModeSetting;
import client.util.Setting;
import java.util.Random;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class NoSlowDown extends Module {
   public final Random random = new Random();
   public int swapCooldown = 0;
   public boolean predictionSwapped = false;
   public ModeSetting modeSetting = new ModeSetting("Sword", "None", new String[]{"None", "Vanilla", "Post", "Swap", "NoGround", "Prediction"});
   public ModeSetting modeSetting_2 = new ModeSetting("Food", "None", new String[]{"None", "Vanilla", "Post", "Swap", "NoGround"});
   public ModeSetting modeSetting_3 = new ModeSetting("Bow", "None", new String[]{"None", "Vanilla", "Post", "Swap", "NoGround"});

   public NoSlowDown(ModuleInfo var1) {
      super(var1);
      this.isSetting(new Setting("SWORD", this.modeSetting, "Which bypass method should be used when holding sword."));
      this.isSetting(new Setting("FOOD", this.modeSetting_2, "Which bypass method should be used when holding food."));
      this.isSetting(new Setting("BOW", this.modeSetting_3, "Which bypass method should be used when holding bow."));
   }

   public boolean isSwordModeEnabled() {
      return !this.modeSetting.getText_2().equalsIgnoreCase("None") && ItemUtil.isHoldingSword();
   }

   public boolean isFoodModeEnabled() {
      return !this.modeSetting_2.getText_2().equalsIgnoreCase("None") && ItemUtil.isHoldingConsumable();
   }

   public boolean isBowModeEnabled() {
      return !this.modeSetting_3.getText_2().equalsIgnoreCase("None") && ItemUtil.isHoldingBow();
   }

   public boolean isSlowdownActive() {
      if (this.modeSetting.getText_2().equalsIgnoreCase("Prediction")) {
         if (this.modeSetting.getText_2().equalsIgnoreCase("Prediction") && this.isSwordModeEnabled()) {
            return this.swapCooldown == 0;
         } else {
            return false;
         }
      } else {
         return mc.thePlayer.isUsingItem() && (this.isSwordModeEnabled() || this.isFoodModeEnabled() || this.isBowModeEnabled());
      }
   }

   public String getActiveModeName() {
      if (!mc.thePlayer.isUsingItem()) {
         return "None";
      } else if (ItemUtil.isHoldingSword()) {
         return this.modeSetting.getText_2();
      } else if (ItemUtil.isHoldingConsumable()) {
         return this.modeSetting_2.getText_2();
      } else {
         return ItemUtil.isHoldingBow() ? this.modeSetting_3.getText_2() : "None";
      }
   }

   public Category getCategory() {
      return Category.category_8;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, MovementInputEvent.class, MotionUpdateEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof MotionUpdateEvent) {
            MotionUpdateEvent var3 = (MotionUpdateEvent)var1;
            if (ItemUtil.isHoldingSword() && mc.thePlayer.isUsingItem()) {
               if (this.isSwordModeEnabled() && this.modeSetting.getText_2().equalsIgnoreCase("Prediction") && var3.isPre()) {
                  --this.swapCooldown;
                  if (this.swapCooldown < 0) {
                     int var4;
                     for(var4 = (new Random()).nextInt(9); var4 == mc.thePlayer.inventory.currentItem; var4 = (new Random()).nextInt(9)) {
                     }

                     PacketUtil.processPacket_2(new C09PacketHeldItemChange(var4));
                     PacketUtil.processPacket_2(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem));
                     this.predictionSwapped = true;
                     this.swapCooldown = 0;
                  }
               }
            } else if (this.predictionSwapped) {
               this.predictionSwapped = false;
            }
         }

         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var5 = (PlayerMotionEvent)var1.getEvent();
            if (var5.isPre()) {
               if (this.getActiveModeName().equalsIgnoreCase("Post")) {
                  mc.thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging$Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
               } else if (this.getActiveModeName().equalsIgnoreCase("NoGround")) {
                  var5.computePlayerMotionEvent_3(false);
               }
            } else {
               if (!ItemUtil.isHoldingSword() || !mc.thePlayer.isUsingItem()) {
                  return;
               }

               if (this.isSwordModeEnabled() && this.modeSetting.getText_2().equalsIgnoreCase("Prediction") && this.predictionSwapped) {
                  this.predictionSwapped = false;
               }

               if (this.getActiveModeName().equalsIgnoreCase("Post")) {
                  mc.thePlayer.sendQueue.addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
               }
            }
         }

         if (var1 instanceof MovementInputEvent && this.getActiveModeName().equalsIgnoreCase("Swap")) {
            MovementInputEvent var6 = (MovementInputEvent)var1.getEvent();
            if (Math.abs(var6.getAmount()) > 0.0F || Math.abs(var6.getAmount_2()) > 0.0F) {
               var6.setAmount(var6.getAmount() * 0.2F);
               var6.setAmount_2(var6.getAmount_2() * 0.2F);
               mc.thePlayer.setSprinting(true);
            }
         }

      }
   }

   public void onDisable() {
   }
}
