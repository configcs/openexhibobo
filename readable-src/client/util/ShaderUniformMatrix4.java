package client.util;

import client.minecraft.ShaderUniform;
import java.nio.FloatBuffer;
import org.lwjgl.opengl.ARBShaderObjects;

public class ShaderUniformMatrix4 extends ShaderUniform {
   public boolean transpose;
   public FloatBuffer floatBuffer;

   public ShaderUniformMatrix4(String var1) {
      super(var1);
   }

   public void setValue(boolean var1, FloatBuffer var2) {
      this.transpose = var1;
      this.floatBuffer = var2;
      int var3 = this.getLocation();
      if (var3 >= 0) {
         ARBShaderObjects.glUniformMatrix4ARB(var3, var1, var2);
         this.invalidateOnGlError();
      }

   }

   public float getMatrixElement(int var1, int var2) {
      if (this.floatBuffer == null) {
         return 0.0F;
      } else {
         int var3 = this.transpose ? var2 * 4 + var1 : var1 * 4 + var2;
         float var4 = this.floatBuffer.get(var3);
         return var4;
      }
   }

   public void ensureCapacity(int var1) {
   }

   public void reset() {
      this.floatBuffer = null;
   }
}
