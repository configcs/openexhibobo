package client.module.movement;

import client.event.BlockPlaceEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.RotationUtil;
import client.util.Setting;
import exhibition.management.notifications.NotificationManager;
import java.util.List;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;

public class AutoMLG extends Module {
   public Setting fallDistance = new Setting("Fall Distance", (double)3.0F, "MLG active distance.", 0.1, (double)3.0F, (double)15.0F);
   public boolean mlgActive = false;
   public BlockPos blockPos;
   public boolean pendingWaterPlacement = false;
   public int previousSlot;
   public int timeoutTicks;
   public static final long DEFAULT_TIMEOUT_TICKS = -6465800928841695227L;

   public static boolean matches(double var0) {
      AxisAlignedBB var2 = mc.thePlayer.getEntityBoundingBox().offset((double)0.0F, var0, (double)0.0F);
      List var3 = mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var2);
      return !var3.isEmpty();
   }

   public AutoMLG(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.fallDistance);
   }

   @EventSubscribe(
      x = {GameTickEvent.class, BlockPlaceEvent.class}
   )
   public void onEvent(Event var1) {
      if (this.mlgActive) {
         RotationUtil.setRotation(mc.thePlayer.getRotationYawHead(), 90.0F);
      }

      if (var1 instanceof GameTickEvent && ((GameTickEvent)var1).isPreTick() && mc.thePlayer != null) {
         if (mc.thePlayer.fallDistance > ((Number)this.fallDistance.getValue()).floatValue()) {
            if (this.mlgActive && matches(mc.thePlayer.motionY)) {
               this.pendingWaterPlacement = true;
            } else if (matches(mc.thePlayer.motionY * (double)2.0F)) {
               for(int var3 = 0; var3 < 9; ++var3) {
                  ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var3);
                  if (var4 != null && var4.getItem() == Items.water_bucket) {
                     this.previousSlot = mc.thePlayer.inventory.currentItem;
                     mc.thePlayer.inventory.currentItem = var3;
                     this.mlgActive = true;
                     this.timeoutTicks = (int)DEFAULT_TIMEOUT_TICKS;
                  }
               }
            }
         }

         if (--this.timeoutTicks == 0 && this.mlgActive) {
            this.mlgActive = false;
            NotificationManager.getInstance().postNotification("AutoMLG", "Failed to place water!", 3000L, NotificationType.notificationType_2);
         }
      }

      if (var1 instanceof BlockPlaceEvent) {
         if (this.pendingWaterPlacement) {
            this.pendingWaterPlacement = false;
            if (mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK && mc.objectMouseOver.sideHit == EnumFacing.UP) {
               this.blockPos = new BlockPos(mc.objectMouseOver.getBlockPos().getX(), mc.objectMouseOver.getBlockPos().getY() + 1, mc.objectMouseOver.getBlockPos().getZ());
               var1.setCancelled(true);
            } else {
               NotificationManager.getInstance().postNotification("AutoMLG", "Failed to place water!", 3000L, NotificationType.notificationType_2);
            }
         } else if (this.blockPos != null) {
            this.mlgActive = false;
            BlockPos var5 = new BlockPos(mc.objectMouseOver.getBlockPos().getX(), mc.objectMouseOver.getBlockPos().getY() + 1, mc.objectMouseOver.getBlockPos().getZ());
            if (var5.equals(this.blockPos)) {
               var1.setCancelled(true);
            } else {
               NotificationManager.getInstance().postNotification("AutoMLG", "Failed to recycle the water dues to moving!", 3000L, NotificationType.notificationType_2);
            }

            mc.thePlayer.inventory.currentItem = this.previousSlot;
            this.previousSlot = -1;
            this.blockPos = null;
         }
      }

   }
}
