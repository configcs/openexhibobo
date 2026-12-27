package net.minecraft.client.renderer;

import net.minecraft.client.renderer.texture.Stitcher$Holder;

public class StitcherException extends RuntimeException {
   public final Stitcher$Holder holder;

   public StitcherException(Stitcher$Holder var1, String var2) {
      super(var2);
      this.holder = var1;
   }
}
