package client.minecraft.optifine;

import client.minecraft.ShaderUniform;
import org.lwjgl.opengl.ARBShaderObjects;

public class UniformIntTracker extends ShaderUniform {
   public int[] valueArray;
   public static final int UNSET_VALUE = Integer.MIN_VALUE;

   public UniformIntTracker(String var1) {
      super(var1);
      this.reset();
   }

   public void setValue(int var1) {
      int var2 = this.getProgramId();
      int var3 = this.valueArray[var2];
      if (var1 != var3) {
         this.valueArray[var2] = var1;
         int var4 = this.getLocation();
         if (var4 >= 0) {
            ARBShaderObjects.glUniform1iARB(var4, var1);
            this.invalidateOnGlError();
         }
      }

   }

   public int getIntValue() {
      int var1 = this.getProgramId();
      int var2 = this.valueArray[var1];
      return var2;
   }

   public void ensureCapacity(int var1) {
      if (var1 >= this.valueArray.length) {
         int[] var3 = this.valueArray;
         int[] var4 = new int[var1 + 10];
         System.arraycopy(var3, 0, var4, 0, var3.length);

         for(int var5 = var3.length; var5 < var4.length; ++var5) {
            var4[var5] = Integer.MIN_VALUE;
         }

         this.valueArray = var4;
      }

   }

   public void reset() {
      this.valueArray = new int[]{Integer.MIN_VALUE};
   }
}
