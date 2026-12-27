package client.minecraft;

import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniform4f extends ShaderUniform {
   public float[][] amountMatrix;
   public static final float UNSET_AMOUNT = -Float.MAX_VALUE;

   public ShaderUniform4f(String var1) {
      super(var1);
      this.reset();
   }

   public void setAmount(float var1, float var2, float var3, float var4) {
      int var6 = this.getProgramId();
      float[] var7 = this.amountMatrix[var6];
      if (var7[0] != var1 || var7[1] != var2 || var7[2] != var3 || var7[3] != var4) {
         var7[0] = var1;
         var7[1] = var2;
         var7[2] = var3;
         var7[3] = var4;
         int var8 = this.getLocation();
         if (var8 >= 0) {
            ARBShaderObjects.glUniform4fARB(var8, var1, var2, var3, var4);
            this.invalidateOnGlError();
         }
      }

   }

   public float[] getAmountArray() {
      int var1 = this.getProgramId();
      float[] var2 = this.amountMatrix[var1];
      return var2;
   }

   public void ensureCapacity(int var1) {
      if (var1 >= this.amountMatrix.length) {
         float[][] var2 = this.amountMatrix;
         float[][] var3 = new float[var1 + 10][];
         System.arraycopy(var2, 0, var3, 0, var2.length);
         this.amountMatrix = var3;
      }

      if (this.amountMatrix[var1] == null) {
         this.amountMatrix[var1] = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
      }

   }

   public void reset() {
      this.amountMatrix = new float[][]{{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}};
   }
}
