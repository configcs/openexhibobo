package client.event;

import net.minecraft.client.gui.ScaledResolution;

public class RenderGuiOverlayEvent extends Event {
   public ScaledResolution scaledResolution;

   public void processScaledResolution(ScaledResolution var1) {
      this.scaledResolution = var1;
      super.fire();
   }

   public ScaledResolution getScaledResolution() {
      return this.scaledResolution;
   }
}
