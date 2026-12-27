package client.minecraft;

import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniform4i extends ShaderUniform {
   public int[][] valueMatrix;
   public static final int UNSET_VALUE = Integer.MIN_VALUE;

   public ShaderUniform4i(String var1) {
      super(var1);
      this.reset();
   }

   public void setValue(int var1, int var2, int var3, int var4) {
      int var6 = this.getProgramId();
      int[] var7 = this.valueMatrix[var6];
      if (var7[0] != var1 || var7[1] != var2 || var7[2] != var3 || var7[3] != var4) {
         var7[0] = var1;
         var7[1] = var2;
         var7[2] = var3;
         var7[3] = var4;
         int var8 = this.getLocation();
         if (var8 >= 0) {
            ARBShaderObjects.glUniform4iARB(var8, var1, var2, var3, var4);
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
         this.valueMatrix[var1] = new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
      }

   }

   public void reset() {
      this.valueMatrix = new int[][]{{Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE}};
   }
}
