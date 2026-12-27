package client.minecraft;

import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniform1f extends ShaderUniform {
   public float[] amountArray;
   public static final float UNSET_AMOUNT = -Float.MAX_VALUE;

   public ShaderUniform1f(String var1) {
      super(var1);
      this.reset();
   }

   public void setAmount(float var1) {
      int var2 = this.getProgramId();
      float var3 = this.amountArray[var2];
      if (var1 != var3) {
         this.amountArray[var2] = var1;
         int var4 = this.getLocation();
         if (var4 >= 0) {
            ARBShaderObjects.glUniform1fARB(var4, var1);
            this.invalidateOnGlError();
         }
      }

   }

   public float getAmount() {
      int var1 = this.getProgramId();
      float var2 = this.amountArray[var1];
      return var2;
   }

   public void ensureCapacity(int var1) {
      if (var1 >= this.amountArray.length) {
         float[] var3 = this.amountArray;
         float[] var4 = new float[var1 + 10];
         System.arraycopy(var3, 0, var4, 0, var3.length);

         for(int var5 = var3.length; var5 < var4.length; ++var5) {
            var4[var5] = -Float.MAX_VALUE;
         }

         this.amountArray = var4;
      }

   }

   public void reset() {
      this.amountArray = new float[]{-Float.MAX_VALUE};
   }
}
