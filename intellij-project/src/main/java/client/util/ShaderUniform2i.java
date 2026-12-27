package client.util;

import client.minecraft.ShaderUniform;
import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniform2i extends ShaderUniform {
   public int[][] valueMatrix;
   public static final int EMPTY_VALUE = Integer.MIN_VALUE;

   public ShaderUniform2i(String var1) {
      super(var1);
      this.reset();
   }

   public void setValue(int var1, int var2) {
      int var3 = this.getProgramId();
      int[] var4 = this.valueMatrix[var3];
      if (var4[0] != var1 || var4[1] != var2) {
         var4[0] = var1;
         var4[1] = var2;
         int var5 = this.getLocation();
         if (var5 >= 0) {
            ARBShaderObjects.glUniform2iARB(var5, var1, var2);
            this.invalidateOnGlError();
         }
      }

   }

   public int[] getValueArray() {
      int var1 = this.getProgramId();
      int[] var2 = this.valueMatrix[var1];
      return var2;
   }

   public void ensureCapacity(int var1) {
      if (var1 >= this.valueMatrix.length) {
         int[][] var2 = this.valueMatrix;
         int[][] var3 = new int[var1 + 10][];
         System.arraycopy(var2, 0, var3, 0, var2.length);
         this.valueMatrix = var3;
      }

      if (this.valueMatrix[var1] == null) {
         this.valueMatrix[var1] = new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE};
      }

   }

   public void reset() {
      this.valueMatrix = new int[][]{{Integer.MIN_VALUE, Integer.MIN_VALUE}};
   }
}
