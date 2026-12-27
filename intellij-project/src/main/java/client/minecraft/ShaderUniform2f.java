package client.minecraft;

import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniform2f extends ShaderUniform {
   public float[][] amountMatrix;
   public static final float UNSET_AMOUNT = -Float.MAX_VALUE;

   public ShaderUniform2f(String var1) {
      super(var1);
      this.reset();
   }

   public void setAmount(float var1, float var2) {
      int var3 = this.getProgramId();
      float[] var4 = this.amountMatrix[var3];
      if (var4[0] != var1 || var4[1] != var2) {
         var4[0] = var1;
         var4[1] = var2;
         int var5 = this.getLocation();
         if (var5 >= 0) {
            ARBShaderObjects.glUniform2fARB(var5, var1, var2);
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
         this.amountMatrix[var1] = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE};
      }

   }

   public void reset() {
      this.amountMatrix = new float[][]{{-Float.MAX_VALUE, -Float.MAX_VALUE}};
   }
}
