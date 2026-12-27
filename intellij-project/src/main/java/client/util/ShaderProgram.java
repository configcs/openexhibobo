package client.util;

import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL20;

public final class ShaderProgram {
   public final String source;
   public volatile int programId = -1;
   public final Object lock = new Object();
   public static final long FRAGMENT_SHADER = -7908495579032810704L;

   public ShaderProgram(String var1) {
      this.source = var1;
   }

   public int getProgramId() {
      if (this.programId < 0) {
         synchronized(this.lock) {
            if (this.programId < 0) {
               int var2 = client.util.render.BlurShader.compileShader((int)FRAGMENT_SHADER, this.source);
               this.programId = client.util.render.BlurShader.createProgram(var2);
            }
         }
      }

      return this.programId;
   }

   public void use() {
      OpenGlHelper.glUseProgram(this.getProgramId());
   }

   public void unbind() {
      OpenGlHelper.glUseProgram(0);
   }

   public int getUniformLocation(String var1) {
      return GL20.glGetUniformLocation(this.getProgramId(), var1);
   }

   public void setUniform(String var1, float[] var2) {
      int var4 = GL20.glGetUniformLocation(this.getProgramId(), var1);
      switch (var2.length) {
         case 1 -> GL20.glUniform1f(var4, var2[0]);
         case 2 -> GL20.glUniform2f(var4, var2[0], var2[1]);
         case 3 -> GL20.glUniform3f(var4, var2[0], var2[1], var2[2]);
         case 4 -> GL20.glUniform4f(var4, var2[0], var2[1], var2[2], var2[3]);
      }

   }

   public void setUniform(String var1, int[] var2) {
      int var4 = GL20.glGetUniformLocation(this.getProgramId(), var1);
      if (var2.length > 1) {
         GL20.glUniform2i(var4, var2[0], var2[1]);
      } else {
         GL20.glUniform1i(var4, var2[0]);
      }

   }
}
