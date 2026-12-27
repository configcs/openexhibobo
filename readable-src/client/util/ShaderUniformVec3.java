package client.util;

import client.minecraft.ShaderUniform;
import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniformVec3 extends ShaderUniform {
   public float[][] amountMatrix;
   public static final float EMPTY_VALUE = -Float.MAX_VALUE;

   public ShaderUniformVec3(String var1) {
      super(var1);
      this.reset();
   }

   public void setValue(float var1, float var2, float var3) {
      int var4 = this.getProgramId();
      float[] var5 = this.amountMatrix[var4];
      if (var5[0] != var1 || var5[1] != var2 || var5[2] != var3) {
         var5[0] = var1;
         var5[1] = var2;
         var5[2] = var3;
         int var6 = this.getLocation();
         if (var6 >= 0) {
            ARBShaderObjects.glUniform3fARB(var6, var1, var2, var3);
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
         this.amountMatrix[var1] = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
      }

   }

   public void reset() {
      this.amountMatrix = new float[][]{{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}};
   }
}
