package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MovementInputEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C05PacketPlayerLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;

public class Stasis extends Module {
   public boolean teleportSyncPending;
   public double savedMotionY;
   public double savedMotionX;
   public double savedMotionZ;

   public Stasis(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, MovementInputEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var2 = (PlayerMotionEvent)var1;
            if (var2.isPre()) {
               mc.thePlayer.motionX = (double)0.0F;
               mc.thePlayer.motionY = (double)0.0F;
               mc.thePlayer.motionZ = (double)0.0F;
            }
         }

         if (var1 instanceof MovementInputEvent) {
            MovementInputEvent var3 = (MovementInputEvent)var1.getEvent();
            var3.setAmount(0.0F);
            var3.setAmount_2(0.0F);
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var4 = (PacketEvent)var1.getEvent();
            if (!var4.isOutbound()) {
               if (var4.getPacket() instanceof S08PacketPlayerPosLook) {
                  this.teleportSyncPending = true;
               }

               return;
            }

            if (this.teleportSyncPending) {
               this.teleportSyncPending = false;
               return;
            }

            if (!(var4.getPacket() instanceof C03PacketPlayer)) {
               return;
            }

            if (!(var4.getPacket() instanceof C03PacketPlayer$C05PacketPlayerLook)) {
               var4.setCancelled(true);
            }
         }

      }
   }

   public void onEnable() {
      this.teleportSyncPending = false;
      this.savedMotionY = mc.thePlayer.motionY;
      this.savedMotionX = mc.thePlayer.motionX;
      this.savedMotionZ = mc.thePlayer.motionZ;
   }

   public void onDisable() {
   }
}
