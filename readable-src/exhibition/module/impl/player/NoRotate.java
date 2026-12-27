package exhibition.module.impl.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.management.NotificationType;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.MathUtil;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.combat.AutoPot;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.movement.Speed;
import exhibition.util.Timer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer$C06PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook$EnumFlags;
import net.minecraft.util.MathHelper;

public class NoRotate extends Module {
   public int lagbackCount;
   public Timer timer = new Timer();
   public Timer timer_2 = new Timer();
   public static final long SPEED_DISABLE_TICKS = 6991687315953287158L;

   public NoRotate(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.thePlayer.ticksExisted > 0) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var3 = (PacketEvent)var1;
            Packet var4 = var3.getPacket();
            if (var4 instanceof S08PacketPlayerPosLook && mc.getNetHandler().doneLoadingTerrain && mc.thePlayer.ticksExisted > 5) {
               Speed.speedState = (int)SPEED_DISABLE_TICKS;
               if (this.timer_2.matches(2000L)) {
                  ++this.lagbackCount;
                  S08PacketPlayerPosLook var5 = (S08PacketPlayerPosLook)var4;
                  double var6 = var5.getX();
                  double var8 = var5.getY();
                  double var10 = var5.getZ();
                  float var12 = var5.getYaw();
                  float var13 = var5.getPitch();
                  if (var5.F().contains(S08PacketPlayerPosLook$EnumFlags.X)) {
                     var6 += mc.thePlayer.posX;
                  } else {
                     mc.thePlayer.motionX = (double)0.0F;
                  }

                  if (var5.F().contains(S08PacketPlayerPosLook$EnumFlags.Y)) {
                     var8 += mc.thePlayer.posY;
                  } else {
                     mc.thePlayer.motionY = (double)0.0F;
                  }

                  if (var5.F().contains(S08PacketPlayerPosLook$EnumFlags.Z)) {
                     var10 += mc.thePlayer.posZ;
                  } else {
                     mc.thePlayer.motionZ = (double)0.0F;
                  }

                  if (var5.F().contains(S08PacketPlayerPosLook$EnumFlags.X_ROT)) {
                     var13 += mc.thePlayer.rotationPitch;
                  }

                  if (var5.F().contains(S08PacketPlayerPosLook$EnumFlags.Y_ROT)) {
                     var12 += mc.thePlayer.rotationYaw;
                  }

                  mc.thePlayer.prevRotationYaw = var12;
                  mc.thePlayer.prevRotationPitch = var13;
                  double var14 = (double)(mc.thePlayer.prevRotationYaw - var12);
                  if (var14 < (double)-180.0F) {
                     EntityPlayerSP var10000 = mc.thePlayer;
                     var10000.prevRotationYaw += 360.0F;
                  }

                  if (var14 >= (double)180.0F) {
                     EntityPlayerSP var24 = mc.thePlayer;
                     var24.prevRotationYaw -= 360.0F;
                  }

                  float var16 = var12 % 360.0F;
                  float var17 = var13 % 360.0F;
                  if ((double)mc.thePlayer.fallDistance > (double)1.25F) {
                     mc.thePlayer.motionX = mc.thePlayer.motionZ = (double)0.0F;
                  }

                  float var18 = var16 + MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw - var16);
                  mc.thePlayer.setPositionAndRotation(var6, var8, var10, var18 + (float)MathUtil.randomInt(100, -100) / 100.0F, MathHelper.clamp_float(mc.thePlayer.rotationPitch + (float)MathUtil.randomInt(100, -100) / 100.0F, -89.5F, 89.5F));
                  PacketUtil.processPacket_2(new C03PacketPlayer$C06PacketPlayerPosLook(mc.thePlayer.posX, mc.thePlayer.getEntityBoundingBox().minY, mc.thePlayer.posZ, var16, var17, false));
                  var1.setCancelled(true);
               }

               if (((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).isEnabled()) {
                  ((LongJump)Client.getModuleManager().getObjectForClass(LongJump.class)).toggle();
                  NotificationManager.getInstance().postNotification("LagBack check!", "Disabled LongJump.", 750L, NotificationType.notificationType_3);
               }

               if (((exhibition.module.impl.other.Timer)Client.getModuleManager().getObjectForClass(exhibition.module.impl.other.Timer.class)).isEnabled()) {
                  ((exhibition.module.impl.other.Timer)Client.getModuleManager().getObjectForClass(exhibition.module.impl.other.Timer.class)).toggle();
                  NotificationManager.getInstance().postNotification("LagBack check!", "Disabled GameSpeed.", 750L, NotificationType.notificationType_3);
               }

               ((AutoPot)Client.getModuleManager().getObjectForClass(AutoPot.class)).resetJumpTimer();
               AutoPot.jumpTicks = 0;
            }
         } else if (this.timer.matches(750L) && this.lagbackCount > 5 && this.timer_2.matches(2000L)) {
            Module[] var19 = new Module[]{(Module)Client.getModuleManager().getObjectForClass(LongJump.class), (Module)Client.getModuleManager().getObjectForClass(Speed.class)};
            boolean var20 = false;

            for(Module var23 : var19) {
               if (var23.isEnabled()) {
                  var23.toggle();
                  var20 = true;
               }
            }

            if (var20) {
               NotificationManager.getInstance().postNotification("LagBack check!", "Disabled movement modules.", 500L, NotificationType.notificationType_3);
            }

            this.timer_2.reset();
            this.timer.reset();
            this.lagbackCount = 0;
         }
      }

   }
}
