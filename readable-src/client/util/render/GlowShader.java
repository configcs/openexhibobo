package client.util.render;

import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class GlowShader {
   public static final GlowShader INSTANCE = new GlowShader();
   Framebuffer framebuffer;
   Framebuffer framebuffer_2;
   public int programId = -1;
   public int vertexShaderId = -1;
   public int fragmentShaderId = -1;
   public int diffuseSamplerUniform = -1;
   public int texelSizeUniform = -1;

   public GlowShader() {
      this.createFramebuffers();
   }

   public void createFramebuffers() {
      this.framebuffer = new Framebuffer(Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight, false);
      this.framebuffer_2 = new Framebuffer(Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight, false);
   }

   public int compileShader(String var1, int var2) throws Exception {
      int var3 = 0;

      try {
         var3 = ARBShaderObjects.glCreateShaderObjectARB(var2);
         if (var3 == 0) {
            return 0;
         } else {
            ARBShaderObjects.glShaderSourceARB(var3, var1);
            ARBShaderObjects.glCompileShaderARB(var3);
            if (ARBShaderObjects.glGetObjectParameteriARB(var3, 35713) == 0) {
               throw new RuntimeException("_error_ creating shader: " + getShaderInfoLog(var3));
            } else {
               return var3;
            }
         }
      } catch (Exception var5) {
         ARBShaderObjects.glDeleteObjectARB(var3);
         throw var5;
      }
   }

   public static String getShaderInfoLog(int var0) {
      return ARBShaderObjects.glGetInfoLogARB(var0, ARBShaderObjects.glGetObjectParameteriARB(var0, 35716));
   }

   public void initShader() {
      if (this.programId == -1) {
         this.programId = ARBShaderObjects.glCreateProgramObjectARB();

         try {
            if (this.vertexShaderId == -1) {
               String var1 = "#version 120 \nvoid main() { \ngl_TexCoord[0] = gl_MultiTexCoord0; \ngl_Position = gl_ModelViewProjectionMatrix * gl_Vertex; \n}";
               this.vertexShaderId = this.compileShader(var1, 35633);
            }

            if (this.fragmentShaderId == -1) {
               String var3 = "#version 120 \nuniform sampler2D DiffuseSamper; \nuniform vec2 TexelSize; \nvoid main(){ \nvec4 centerCol = texture2D(DiffuseSamper, gl_TexCoord[0].st); \nif(centerCol.r == 1.0f && centerCol.g == 1.0f && centerCol.b == 1.0f) { \ngl_FragColor = vec4(0, 0, 0, 0); \nreturn; \n} \nvec4 colAvg = vec4(0, 0, 0, 0); \nfor(int xo = -7; xo < 7; xo++) { \nfor(int yo = -7; yo < 7; yo++) { \nvec4 currCol = texture2D(DiffuseSamper, gl_TexCoord[0].st + vec2(xo * TexelSize.x, yo * TexelSize.y)); \nif(currCol.r != 0.0F || currCol.g != 0.0F || currCol.b != 0.0F) { \ncolAvg += vec4(1, 0, 0, max(0, (6.0f - sqrt(xo*xo*1.0f + yo*yo*1.0f)) / 2.0F)); \n} \n} \n} \ncolAvg.a /= 64.0F; \ngl_FragColor = colAvg; \n}";
               this.fragmentShaderId = this.compileShader(var3, 35632);
            }
         } catch (Exception var2) {
            this.programId = -1;
            this.vertexShaderId = -1;
            this.fragmentShaderId = -1;
            var2.printStackTrace();
         }

         if (this.programId != -1) {
            ARBShaderObjects.glAttachObjectARB(this.programId, this.vertexShaderId);
            ARBShaderObjects.glAttachObjectARB(this.programId, this.fragmentShaderId);
            ARBShaderObjects.glLinkProgramARB(this.programId);
            if (ARBShaderObjects.glGetObjectParameteriARB(this.programId, 35714) == 0) {
               System.err.println(getShaderInfoLog(this.programId));
               return;
            }

            ARBShaderObjects.glValidateProgramARB(this.programId);
            if (ARBShaderObjects.glGetObjectParameteriARB(this.programId, 35715) == 0) {
               System.err.println(getShaderInfoLog(this.programId));
               return;
            }

            ARBShaderObjects.glUseProgramObjectARB(0);
            this.diffuseSamplerUniform = ARBShaderObjects.glGetUniformLocationARB(this.programId, "DiffuseSamper");
            this.texelSizeUniform = ARBShaderObjects.glGetUniformLocationARB(this.programId, "TexelSize");
         }
      }

   }

   public void bindTexture() {
      ARBShaderObjects.glUniform1iARB(this.diffuseSamplerUniform, 0);
      GL13.glActiveTexture(33984);
      GL11.glEnable(3553);
      this.framebuffer.bindFramebufferTexture();
   }

   public void updateTexelSize() {
      ScaledResolution var2 = new ScaledResolution(Minecraft.getMinecraft());
      FloatBuffer var3 = BufferUtils.createFloatBuffer(2);
      var3.position(0);
      var3.put(1.0F / (float)var2.getScaledWidth());
      var3.put(1.0F / (float)var2.getScaledHeight());
      var3.flip();
      ARBShaderObjects.glUniform2ARB(this.texelSizeUniform, var3);
   }

   public void clearFramebuffers() {
      this.framebuffer_2.bindFramebuffer(false);
      GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      GL11.glClear(16640);
      this.framebuffer.bindFramebuffer(false);
      GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      GL11.glClear(16640);
   }
}
