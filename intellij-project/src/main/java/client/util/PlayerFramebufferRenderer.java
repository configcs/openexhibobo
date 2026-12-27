package client.util;

import net.minecraft.client.Minecraft;

public class PlayerFramebufferRenderer extends FramebufferRenderer {
   public Minecraft mc = Minecraft.getMinecraft();

   public PlayerFramebufferRenderer() {
      super(true);
   }

   public void updateState() {
      this.processEntity_2(this.mc.thePlayer);
      this.yaw = this.mc.thePlayer.rotationYaw + 180.0F;
      this.pitch = this.mc.thePlayer.rotationPitch;
      super.updateState();
   }
}
