package client.util;

import org.lwjgl.opengl.GL11;

public class StencilLayerState {
   public static int stencilFunc;
   public static int ref;
   public static int mask;
   public static int sfail;
   public static int dpfail;
   public static int dppass;

   public StencilLayerState(StencilLayerUtil var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      stencilFunc = var2;
      ref = var3;
      mask = var4;
      sfail = var5;
      dpfail = var6;
      dppass = var7;
   }

   public void apply() {
      GL11.glStencilFunc(stencilFunc, ref, mask);
      GL11.glStencilOp(sfail, dpfail, dppass);
   }
}
