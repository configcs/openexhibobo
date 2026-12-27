package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.PacketEvent;
import client.event.WorldLoadEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.Setting;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer$C05PacketPlayerLook;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import org.lwjgl.util.vector.Vector2f;

public class AntiStuck extends Module {
   public Setting disableOnHurt = new Setting("DISABLE-ON-HURT", false, "Disable Stuck when taking damage");
   public double stuckX;
   public double stuckY;
   public double stuckZ;
   public boolean onGroundState = false;
   public Vector2f vector2f;

   public AntiStuck(ModuleInfo var1) {
      super(var1);
      this.registerSettings(new Setting[]{this.disableOnHurt});
   }

   public Category getCategory() {
      return super.getCategory();
   }

   public void onEnable() {
      if (mc.thePlayer != null) {
         this.onGroundState = mc.thePlayer.onGround;
         this.stuckX = mc.thePlayer.posX;
         this.stuckY = mc.thePlayer.posY;
         this.stuckZ = mc.thePlayer.posZ;
         this.vector2f = new Vector2f(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
         float var1 = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
         float var2 = var1 * var1 * var1 * 1.2F;
         Vector2f var3 = this.vector2f;
         var3.x -= this.vector2f.x % var2;
         Vector2f var4 = this.vector2f;
         var4.y -= this.vector2f.y % var2;
      }
   }

   @EventSubscribe(
      x = {MotionUpdateEvent.class, PacketEvent.class, WorldLoadEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof MotionUpdateEvent var2) {
         mc.thePlayer.motionX = (double)0.0F;
         mc.thePlayer.motionY = (double)0.0F;
         mc.thePlayer.motionZ = (double)0.0F;
         mc.thePlayer.setPosition(this.stuckX, this.stuckY, this.stuckZ);
      }

      if (var1 instanceof PacketEvent var6) {
         if (var6.getPacket() instanceof C08PacketPlayerBlockPlacement) {
            Vector2f var3 = new Vector2f(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
            float var4 = mc.gameSettings.mouseSensitivity + 0.2F;
            float var5 = var4 * var4 * var4 * 1.2F;
            var3.x -= var3.x % var5;
            var3.y -= var3.y % var5;
            if (this.vector2f.equals(var3)) {
               return;
            }

            this.vector2f = var3;
            var1.setCancelled(true);
            PacketUtil.processPacket(new C03PacketPlayer$C05PacketPlayerLook(var3.x, var3.y, this.onGroundState));
            PacketUtil.processPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
         }

         if (var6.getPacket() instanceof C03PacketPlayer) {
            var6.setCancelled(true);
         }

         if (var6.getPacket() instanceof S08PacketPlayerPosLook) {
            this.toggle();
         }

         if ((Boolean)this.disableOnHurt.getValue() && mc.thePlayer.hurtTime == 1) {
            this.toggle();
         }
      }

      if (var1 instanceof WorldLoadEvent) {
         this.toggle();
      }

   }
}
