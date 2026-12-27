package client.minecraft;

import java.nio.IntBuffer;
import net.minecraft.src.Config;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.ARBDebugOutput;
import org.lwjgl.opengl.ARBDebugOutputCallback;
import org.lwjgl.opengl.ContextAttribs;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.PixelFormat;

public class GlDebug implements ARBDebugOutputCallback.Handler {
   public static final long GL_DEBUG_OUTPUT_SYNCHRONOUS = -1689973337809190334L;

   public static void initDebugOutput() throws LWJGLException {
      boolean var0 = GLContext.getCapabilities().GL_ARB_debug_output;
      ContextAttribs var1 = (new ContextAttribs()).withDebug(true);
      Display.create((new PixelFormat()).withDepthBits(24), var1);
      ARBDebugOutput.glDebugMessageCallbackARB(new ARBDebugOutputCallback(new GlDebug()));
      ARBDebugOutput.glDebugMessageControlARB(4352, 4352, 4352, (IntBuffer)null, true);
      GL11.glEnable((int)GL_DEBUG_OUTPUT_SYNCHRONOUS);
   }

   public void handleMessage(int var1, int var2, int var3, int var4, String var5) {
      if (!var5.contains("glBindFramebuffer") && !var5.contains("Wide lines") && !var5.contains("shader recompiled")) {
         String var10000 = this.getSourceName(var1);
         String var10001 = this.getTypeName(var2);
         String var7 = this.getSeverityName(var4);
         String var9 = var10001;
         String var10 = var10000;
         Config.info("[LWJGL] source: " + var10 + ", type: " + var9 + ", id: " + var3 + ", severity: " + var7 + ", message: " + var5);
         (new Throwable("StackTrace")).printStackTrace();
      }

   }

   public String getSourceName(int var1) {
      switch (var1) {
         case 33350 -> {
            return "API";
         }
         case 33351 -> {
            return "WIN";
         }
         case 33352 -> {
            return "SHADER";
         }
         case 33353 -> {
            return "EXT";
         }
         case 33354 -> {
            return "APP";
         }
         case 33355 -> {
            return "OTHER";
         }
         default -> {
            return this.getUnknownEnumName(var1);
         }
      }
   }

   public String getTypeName(int var1) {
      switch (var1) {
         case 33356 -> {
            return "ERROR";
         }
         case 33357 -> {
            return "DEPRECATED";
         }
         case 33358 -> {
            return "UNDEFINED";
         }
         case 33359 -> {
            return "PORTABILITY";
         }
         case 33360 -> {
            return "PERFORMANCE";
         }
         case 33361 -> {
            return "OTHER";
         }
         default -> {
            return this.getUnknownEnumName(var1);
         }
      }
   }

   public String getSeverityName(int var1) {
      switch (var1) {
         case 37190 -> {
            return "HIGH";
         }
         case 37191 -> {
            return "MEDIUM";
         }
         case 37192 -> {
            return "LOW";
         }
         default -> {
            return this.getUnknownEnumName(var1);
         }
      }
   }

   public String getUnknownEnumName(int var1) {
      return "Unknown (0x" + Integer.toHexString(var1).toUpperCase() + ")";
   }
}
