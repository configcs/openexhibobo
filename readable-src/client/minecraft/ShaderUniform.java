package client.minecraft;

import java.util.Arrays;
import org.lwjgl.opengl.ARBShaderObjects;

public abstract class ShaderUniform {
   public String name;
   public int programId = 0;
   public int[] valueArray = new int[]{-1};
   public static final int INVALID_LOCATION = -1;
   public static final int PENDING_LOCATION = Integer.MIN_VALUE;

   public ShaderUniform(String var1) {
      this.name = var1;
   }

   public void setProgram(int var1) {
      if (this.programId != var1) {
         this.programId = var1;
         this.ensureLocationCacheSize();
         this.ensureCapacity(var1);
      }

   }

   public void ensureLocationCacheSize() {
      if (this.programId >= this.valueArray.length) {
         int[] var1 = new int[this.programId * 2];
         Arrays.fill(var1, Integer.MIN_VALUE);
         System.arraycopy(this.valueArray, 0, var1, 0, this.valueArray.length);
         this.valueArray = var1;
      }

   }

   public abstract void ensureCapacity(int var1);

   public String getText() {
      return this.name;
   }

   public int getProgramId() {
      return this.programId;
   }

   public int getLocation() {
      if (this.programId <= 0) {
         return -1;
      } else {
         int var1 = this.valueArray[this.programId];
         if (var1 == Integer.MIN_VALUE) {
            var1 = ARBShaderObjects.glGetUniformLocationARB(this.programId, this.name);
            this.valueArray[this.programId] = var1;
         }

         return var1;
      }
   }

   public boolean isValid() {
      return this.getLocation() >= 0;
   }

   public void invalidateLocation() {
      this.valueArray[this.programId] = -1;
   }

   public void resetState() {
      this.programId = 0;
      this.valueArray = new int[]{-1};
      this.reset();
   }

   public abstract void reset();

   public void invalidateOnGlError() {
      if (Shaders.checkGLError(this.name) != 0) {
         this.invalidateLocation();
      }

   }

   public String toString() {
      return this.name;
   }
}
