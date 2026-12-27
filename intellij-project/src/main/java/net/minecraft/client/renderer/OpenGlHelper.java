package net.minecraft.client.renderer;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings$Options;
import net.minecraft.src.Config;
import org.lwjgl.opengl.ARBCopyBuffer;
import org.lwjgl.opengl.ARBFramebufferObject;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.ARBVertexBufferObject;
import org.lwjgl.opengl.ARBVertexShader;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.EXTBlendFuncSeparate;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GLContext;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;

public class OpenGlHelper {
   public static boolean isNvidia = false;
   public static boolean isAti = false;
   public static int GL_FRAMEBUFFER = 0;
   public static int GL_RENDERBUFFER = 0;
   public static int GL_COLOR_ATTACHMENT0 = 0;
   public static int GL_DEPTH_ATTACHMENT = 0;
   public static int GL_FRAMEBUFFER_COMPLETE = 0;
   public static int GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 0;
   public static int z = 0;
   public static int GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 0;
   public static int GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 0;
   public static int framebufferType = 0;
   public static boolean framebufferSupported = false;
   public static boolean shadersAvailable = false;
   public static boolean arbShaders = false;
   public static int GL_LINK_STATUS = 0;
   public static int GL_COMPILE_STATUS = 0;
   public static int GL_VERTEX_SHADER = 0;
   public static int GL_FRAGMENT_SHADER = 0;
   public static boolean arbMultitexture = false;
   public static int defaultTexUnit = 0;
   public static int lightmapTexUnit = 0;
   public static int GL_TEXTURE2 = 0;
   public static boolean arbTextureEnvCombine = false;
   public static int GL_COMBINE = 0;
   public static int GL_INTERPOLATE = 0;
   public static int g = 0;
   public static int GL_CONSTANT = 0;
   public static int GL_PREVIOUS = 0;
   public static int GL_COMBINE_RGB = 0;
   public static int GL_SOURCE0_RGB = 0;
   public static int GL_SOURCE1_RGB = 0;
   public static int GL_SOURCE2_RGB = 0;
   public static int x = 0;
   public static int GL_OPERAND1_RGB = 0;
   public static int GL_OPERAND2_RGB = 0;
   public static int GL_COMBINE_ALPHA = 0;
   public static int GL_SOURCE0_ALPHA = 0;
   public static int GL_SOURCE1_ALPHA = 0;
   public static int GL_SOURCE2_ALPHA = 0;
   public static int GL_OPERAND0_ALPHA = 0;
   public static int GL_OPERAND1_ALPHA = 0;
   public static int GL_OPERAND2_ALPHA = 0;
   public static boolean blendFuncSeparateSupported = false;
   public static boolean extBlendFuncSeparate = false;
   public static boolean openGl21 = false;
   public static boolean shadersSupported = false;
   public static String logText = "";
   public static String cpu = null;
   public static boolean vboSupported = false;
   public static boolean atiVboWorkaround = false;
   public static boolean arbVbo = false;
   public static int GL_ARRAY_BUFFER = 0;
   public static int GL_STATIC_DRAW = 0;
   public static float lastBrightnessX = 0.0F;
   public static float lastBrightnessY = 0.0F;
   public static boolean openGl31 = false;
   public static boolean copyBufferSupported = false;
   public static int GL_COPY_READ_BUFFER = 0;
   public static int GL_COPY_WRITE_BUFFER = 0;
   public static final int UNUSED_CONSTANT_7 = 7;
   public static final int b = 4;
   public static final Integer[] UNUSED_SWITCH_TABLE = new Integer[]{null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, 7, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, 4, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null};

   public static void initializeTextures() {
      Config.initialize();
      ContextCapabilities var1 = GLContext.getCapabilities();
      arbMultitexture = var1.GL_ARB_multitexture && !var1.OpenGL13;
      arbTextureEnvCombine = var1.GL_ARB_texture_env_combine && !var1.OpenGL13;
      openGl31 = var1.OpenGL31;
      if (openGl31) {
         GL_COPY_READ_BUFFER = 36662;
         GL_COPY_WRITE_BUFFER = 36663;
      } else {
         GL_COPY_READ_BUFFER = 36662;
         GL_COPY_WRITE_BUFFER = 36663;
      }

      boolean var2 = openGl31 || var1.GL_ARB_copy_buffer;
      boolean var3 = var1.OpenGL14;
      copyBufferSupported = var2 && var3;
      if (!copyBufferSupported) {
         ArrayList var4 = new ArrayList();
         if (!var2) {
            var4.add("OpenGL 1.3, ARB_copy_buffer");
         }

         if (!var3) {
            var4.add("OpenGL 1.4");
         }

         String var5 = "VboRegions not supported, missing: " + Config.join((List)var4);
         Config.info(var5);
         logText = logText + var5 + "\n";
      }

      if (arbMultitexture) {
         logText = logText + "Using ARB_multitexture.\n";
         defaultTexUnit = 33984;
         lightmapTexUnit = 33985;
         GL_TEXTURE2 = 33986;
      } else {
         logText = logText + "Using GL 1.3 multitexturing.\n";
         defaultTexUnit = 33984;
         lightmapTexUnit = 33985;
         GL_TEXTURE2 = 33986;
      }

      if (arbTextureEnvCombine) {
         logText = logText + "Using ARB_texture_env_combine.\n";
         GL_COMBINE = 34160;
         GL_INTERPOLATE = 34165;
         g = 34167;
         GL_CONSTANT = 34166;
         GL_PREVIOUS = 34168;
         GL_COMBINE_RGB = 34161;
         GL_SOURCE0_RGB = 34176;
         GL_SOURCE1_RGB = 34177;
         GL_SOURCE2_RGB = 34178;
         x = 34192;
         GL_OPERAND1_RGB = 34193;
         GL_OPERAND2_RGB = 34194;
         GL_COMBINE_ALPHA = 34162;
         GL_SOURCE0_ALPHA = 34184;
         GL_SOURCE1_ALPHA = 34185;
         GL_SOURCE2_ALPHA = 34186;
         GL_OPERAND0_ALPHA = 34200;
         GL_OPERAND1_ALPHA = 34201;
         GL_OPERAND2_ALPHA = 34202;
      } else {
         logText = logText + "Using GL 1.3 texture combiners.\n";
         GL_COMBINE = 34160;
         GL_INTERPOLATE = 34165;
         g = 34167;
         GL_CONSTANT = 34166;
         GL_PREVIOUS = 34168;
         GL_COMBINE_RGB = 34161;
         GL_SOURCE0_RGB = 34176;
         GL_SOURCE1_RGB = 34177;
         GL_SOURCE2_RGB = 34178;
         x = 34192;
         GL_OPERAND1_RGB = 34193;
         GL_OPERAND2_RGB = 34194;
         GL_COMBINE_ALPHA = 34162;
         GL_SOURCE0_ALPHA = 34184;
         GL_SOURCE1_ALPHA = 34185;
         GL_SOURCE2_ALPHA = 34186;
         GL_OPERAND0_ALPHA = 34200;
         GL_OPERAND1_ALPHA = 34201;
         GL_OPERAND2_ALPHA = 34202;
      }

      extBlendFuncSeparate = var1.GL_EXT_blend_func_separate && !var1.OpenGL14;
      blendFuncSeparateSupported = var1.OpenGL14 || var1.GL_EXT_blend_func_separate;
      framebufferSupported = blendFuncSeparateSupported && (var1.GL_ARB_framebuffer_object || var1.GL_EXT_framebuffer_object || var1.OpenGL30);
      if (framebufferSupported) {
         logText = logText + "Using framebuffer objects because ";
         if (var1.OpenGL30) {
            logText = logText + "OpenGL 3.0 is supported and separate blending is supported.\n";
            framebufferType = 0;
            GL_FRAMEBUFFER = 36160;
            GL_RENDERBUFFER = 36161;
            GL_COLOR_ATTACHMENT0 = 36064;
            GL_DEPTH_ATTACHMENT = 36096;
            GL_FRAMEBUFFER_COMPLETE = 36053;
            GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
            z = 36055;
            GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
            GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
         } else if (var1.GL_ARB_framebuffer_object) {
            logText = logText + "ARB_framebuffer_object is supported and separate blending is supported.\n";
            framebufferType = 1;
            GL_FRAMEBUFFER = 36160;
            GL_RENDERBUFFER = 36161;
            GL_COLOR_ATTACHMENT0 = 36064;
            GL_DEPTH_ATTACHMENT = 36096;
            GL_FRAMEBUFFER_COMPLETE = 36053;
            z = 36055;
            GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
            GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
            GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
         } else if (var1.GL_EXT_framebuffer_object) {
            logText = logText + "EXT_framebuffer_object is supported.\n";
            framebufferType = 2;
            GL_FRAMEBUFFER = 36160;
            GL_RENDERBUFFER = 36161;
            GL_COLOR_ATTACHMENT0 = 36064;
            GL_DEPTH_ATTACHMENT = 36096;
            GL_FRAMEBUFFER_COMPLETE = 36053;
            z = 36055;
            GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
            GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
            GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
         }
      } else {
         String var10000 = logText;
         logText = var10000 + "Not using framebuffer objects because ";
         var10000 = logText;
         logText = var10000 + "OpenGL 1.4 is " + (var1.OpenGL14 ? "" : "not ") + "supported, ";
         var10000 = logText;
         logText = var10000 + "EXT_blend_func_separate is " + (var1.GL_EXT_blend_func_separate ? "" : "not ") + "supported, ";
         var10000 = logText;
         logText = var10000 + "OpenGL 3.0 is " + (var1.OpenGL30 ? "" : "not ") + "supported, ";
         var10000 = logText;
         logText = var10000 + "ARB_framebuffer_object is " + (var1.GL_ARB_framebuffer_object ? "" : "not ") + "supported, and ";
         logText = logText + "EXT_framebuffer_object is " + (var1.GL_EXT_framebuffer_object ? "" : "not ") + "supported.\n";
      }

      openGl21 = var1.OpenGL21;
      shadersAvailable = openGl21 || var1.GL_ARB_vertex_shader && var1.GL_ARB_fragment_shader && var1.GL_ARB_shader_objects;
      logText = logText + "Shaders are " + (shadersAvailable ? "" : "not ") + "available because ";
      if (shadersAvailable) {
         if (var1.OpenGL21) {
            logText = logText + "OpenGL 2.1 is supported.\n";
            arbShaders = false;
            GL_LINK_STATUS = 35714;
            GL_COMPILE_STATUS = 35713;
            GL_VERTEX_SHADER = 35633;
            GL_FRAGMENT_SHADER = 35632;
         } else {
            logText = logText + "ARB_shader_objects, ARB_vertex_shader, and ARB_fragment_shader are supported.\n";
            arbShaders = true;
            GL_LINK_STATUS = 35714;
            GL_COMPILE_STATUS = 35713;
            GL_VERTEX_SHADER = 35633;
            GL_FRAGMENT_SHADER = 35632;
         }
      } else {
         String var13 = logText;
         logText = var13 + "OpenGL 2.1 is " + (var1.OpenGL21 ? "" : "not ") + "supported, ";
         var13 = logText;
         logText = var13 + "ARB_shader_objects is " + (var1.GL_ARB_shader_objects ? "" : "not ") + "supported, ";
         var13 = logText;
         logText = var13 + "ARB_vertex_shader is " + (var1.GL_ARB_vertex_shader ? "" : "not ") + "supported, and ";
         logText = logText + "ARB_fragment_shader is " + (var1.GL_ARB_fragment_shader ? "" : "not ") + "supported.\n";
      }

      shadersSupported = framebufferSupported && shadersAvailable;
      String var7 = GL11.glGetString(7936).toLowerCase();
      isNvidia = var7.contains("nvidia");
      arbVbo = !var1.OpenGL15 && var1.GL_ARB_vertex_buffer_object;
      vboSupported = var1.OpenGL15 || arbVbo;
      logText = logText + "VBOs are " + (vboSupported ? "" : "not ") + "available because ";
      if (vboSupported) {
         if (arbVbo) {
            logText = logText + "ARB_vertex_buffer_object is supported.\n";
            GL_STATIC_DRAW = 35044;
            GL_ARRAY_BUFFER = 34962;
         } else {
            logText = logText + "OpenGL 1.5 is supported.\n";
            GL_STATIC_DRAW = 35044;
            GL_ARRAY_BUFFER = 34962;
         }
      }

      isAti = var7.contains("ati");
      if (isAti) {
         if (vboSupported) {
            atiVboWorkaround = true;
         } else {
            GameSettings$Options.RENDER_DISTANCE.setValueMax(16.0F);
         }
      }

      try {
         CentralProcessor var8 = (new SystemInfo()).getHardware().getProcessor();
         cpu = var8.getProcessorIdentifier().getName();
      } catch (Throwable var6) {
      }

   }

   public static boolean areShadersSupported() {
      return shadersSupported;
   }

   public static String getLogText() {
      return logText;
   }

   public static int glGetProgrami(int var0, int var1) {
      return arbShaders ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetProgrami(var0, var1);
   }

   public static void glAttachShader(int var0, int var1) {
      if (arbShaders) {
         ARBShaderObjects.glAttachObjectARB(var0, var1);
      } else {
         GL20.glAttachShader(var0, var1);
      }

   }

   public static void glDeleteShader(int var0) {
      if (arbShaders) {
         ARBShaderObjects.glDeleteObjectARB(var0);
      } else {
         GL20.glDeleteShader(var0);
      }

   }

   public static int glCreateShader(int var0) {
      return arbShaders ? ARBShaderObjects.glCreateShaderObjectARB(var0) : GL20.glCreateShader(var0);
   }

   public static void glShaderSource(int var0, ByteBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glShaderSourceARB(var0, var1);
      } else {
         GL20.glShaderSource(var0, var1);
      }

   }

   public static void glCompileShader(int var0) {
      if (arbShaders) {
         ARBShaderObjects.glCompileShaderARB(var0);
      } else {
         GL20.glCompileShader(var0);
      }

   }

   public static int glGetShaderi(int var0, int var1) {
      return arbShaders ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetShaderi(var0, var1);
   }

   public static String glGetShaderInfoLog(int var0, int var1) {
      return arbShaders ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetShaderInfoLog(var0, var1);
   }

   public static String glGetProgramInfoLog(int var0, int var1) {
      return arbShaders ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetProgramInfoLog(var0, var1);
   }

   public static void glUseProgram(int var0) {
      if (arbShaders) {
         ARBShaderObjects.glUseProgramObjectARB(var0);
      } else {
         GL20.glUseProgram(var0);
      }

   }

   public static int glCreateProgram() {
      return arbShaders ? ARBShaderObjects.glCreateProgramObjectARB() : GL20.glCreateProgram();
   }

   public static void glDeleteProgram(int var0) {
      if (arbShaders) {
         ARBShaderObjects.glDeleteObjectARB(var0);
      } else {
         GL20.glDeleteProgram(var0);
      }

   }

   public static void glLinkProgram(int var0) {
      if (arbShaders) {
         ARBShaderObjects.glLinkProgramARB(var0);
      } else {
         GL20.glLinkProgram(var0);
      }

   }

   public static int glGetUniformLocation(int var0, CharSequence var1) {
      return arbShaders ? ARBShaderObjects.glGetUniformLocationARB(var0, var1) : GL20.glGetUniformLocation(var0, var1);
   }

   public static void glUniform1(int var0, IntBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform1ARB(var0, var1);
      } else {
         GL20.glUniform1(var0, var1);
      }

   }

   public static void glUniform1i(int var0, int var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform1iARB(var0, var1);
      } else {
         GL20.glUniform1i(var0, var1);
      }

   }

   public static void glUniform1(int var0, FloatBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform1ARB(var0, var1);
      } else {
         GL20.glUniform1(var0, var1);
      }

   }

   public static void glUniform2(int var0, IntBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform2ARB(var0, var1);
      } else {
         GL20.glUniform2(var0, var1);
      }

   }

   public static void glUniform2(int var0, FloatBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform2ARB(var0, var1);
      } else {
         GL20.glUniform2(var0, var1);
      }

   }

   public static void glUniform3(int var0, IntBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform3ARB(var0, var1);
      } else {
         GL20.glUniform3(var0, var1);
      }

   }

   public static void glUniform3(int var0, FloatBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform3ARB(var0, var1);
      } else {
         GL20.glUniform3(var0, var1);
      }

   }

   public static void glUniform4(int var0, IntBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform4ARB(var0, var1);
      } else {
         GL20.glUniform4(var0, var1);
      }

   }

   public static void glUniform4(int var0, FloatBuffer var1) {
      if (arbShaders) {
         ARBShaderObjects.glUniform4ARB(var0, var1);
      } else {
         GL20.glUniform4(var0, var1);
      }

   }

   public static void glUniformMatrix2(int var0, boolean var1, FloatBuffer var2) {
      if (arbShaders) {
         ARBShaderObjects.glUniformMatrix2ARB(var0, var1, var2);
      } else {
         GL20.glUniformMatrix2(var0, var1, var2);
      }

   }

   public static void glUniformMatrix3(int var0, boolean var1, FloatBuffer var2) {
      if (arbShaders) {
         ARBShaderObjects.glUniformMatrix3ARB(var0, var1, var2);
      } else {
         GL20.glUniformMatrix3(var0, var1, var2);
      }

   }

   public static void glUniformMatrix4(int var0, boolean var1, FloatBuffer var2) {
      if (arbShaders) {
         ARBShaderObjects.glUniformMatrix4ARB(var0, var1, var2);
      } else {
         GL20.glUniformMatrix4(var0, var1, var2);
      }

   }

   public static int glGetAttribLocation(int var0, CharSequence var1) {
      return arbShaders ? ARBVertexShader.glGetAttribLocationARB(var0, var1) : GL20.glGetAttribLocation(var0, var1);
   }

   public static int glGenBuffers() {
      return arbVbo ? ARBVertexBufferObject.glGenBuffersARB() : GL15.glGenBuffers();
   }

   public static void glBindBuffer(int var0, int var1) {
      if (arbVbo) {
         ARBVertexBufferObject.glBindBufferARB(var0, var1);
      } else {
         GL15.glBindBuffer(var0, var1);
      }

   }

   public static void glBufferData(int var0, ByteBuffer var1, int var2) {
      if (arbVbo) {
         ARBVertexBufferObject.glBufferDataARB(var0, var1, var2);
      } else {
         GL15.glBufferData(var0, var1, var2);
      }

   }

   public static void glDeleteBuffers(int var0) {
      if (arbVbo) {
         ARBVertexBufferObject.glDeleteBuffersARB(var0);
      } else {
         GL15.glDeleteBuffers(var0);
      }

   }

   public static boolean useVbo() {
      return Config.isTextureFilteringEnhanced() ? false : (Config.isRenderRegions() && !copyBufferSupported ? false : vboSupported && Minecraft.getMinecraft().gameSettings.useVbo);
   }

   public static void glBindFramebuffer(int var0, int var1) {
      if (framebufferSupported) {
         switch (framebufferType) {
            case 0 -> GL30.glBindFramebuffer(var0, var1);
            case 1 -> ARBFramebufferObject.glBindFramebuffer(var0, var1);
            case 2 -> EXTFramebufferObject.glBindFramebufferEXT(var0, var1);
         }
      }

   }

   public static void glBindRenderbuffer(int var0, int var1) {
      if (framebufferSupported) {
         switch (framebufferType) {
            case 0 -> GL30.glBindRenderbuffer(var0, var1);
            case 1 -> ARBFramebufferObject.glBindRenderbuffer(var0, var1);
            case 2 -> EXTFramebufferObject.glBindRenderbufferEXT(var0, var1);
         }
      }

   }

   public static void glDeleteRenderbuffers(int var0) {
      if (framebufferSupported) {
         switch (framebufferType) {
            case 0 -> GL30.glDeleteRenderbuffers(var0);
            case 1 -> ARBFramebufferObject.glDeleteRenderbuffers(var0);
            case 2 -> EXTFramebufferObject.glDeleteRenderbuffersEXT(var0);
         }
      }

   }

   public static void glDeleteFramebuffers(int var0) {
      if (framebufferSupported) {
         switch (framebufferType) {
            case 0 -> GL30.glDeleteFramebuffers(var0);
            case 1 -> ARBFramebufferObject.glDeleteFramebuffers(var0);
            case 2 -> EXTFramebufferObject.glDeleteFramebuffersEXT(var0);
         }
      }

   }

   public static int glGenFramebuffers() {
      if (!framebufferSupported) {
         return -1;
      } else {
         switch (framebufferType) {
            case 0 -> {
               return GL30.glGenFramebuffers();
            }
            case 1 -> {
               return ARBFramebufferObject.glGenFramebuffers();
            }
            case 2 -> {
               return EXTFramebufferObject.glGenFramebuffersEXT();
            }
            default -> {
               return -1;
            }
         }
      }
   }

   public static int glGenRenderbuffers() {
      if (!framebufferSupported) {
         return -1;
      } else {
         switch (framebufferType) {
            case 0 -> {
               return GL30.glGenRenderbuffers();
            }
            case 1 -> {
               return ARBFramebufferObject.glGenRenderbuffers();
            }
            case 2 -> {
               return EXTFramebufferObject.glGenRenderbuffersEXT();
            }
            default -> {
               return -1;
            }
         }
      }
   }

   public static void glRenderbufferStorage(int var0, int var1, int var2, int var3) {
      if (framebufferSupported) {
         switch (framebufferType) {
            case 0 -> GL30.glRenderbufferStorage(var0, var1, var2, var3);
            case 1 -> ARBFramebufferObject.glRenderbufferStorage(var0, var1, var2, var3);
            case 2 -> EXTFramebufferObject.glRenderbufferStorageEXT(var0, var1, var2, var3);
         }
      }

   }

   public static void glFramebufferRenderbuffer(int var0, int var1, int var2, int var3) {
      if (framebufferSupported) {
         switch (framebufferType) {
            case 0 -> GL30.glFramebufferRenderbuffer(var0, var1, var2, var3);
            case 1 -> ARBFramebufferObject.glFramebufferRenderbuffer(var0, var1, var2, var3);
            case 2 -> EXTFramebufferObject.glFramebufferRenderbufferEXT(var0, var1, var2, var3);
         }
      }

   }

   public static int glCheckFramebufferStatus(int var0) {
      if (!framebufferSupported) {
         return -1;
      } else {
         switch (framebufferType) {
            case 0 -> {
               return GL30.glCheckFramebufferStatus(var0);
            }
            case 1 -> {
               return ARBFramebufferObject.glCheckFramebufferStatus(var0);
            }
            case 2 -> {
               return EXTFramebufferObject.glCheckFramebufferStatusEXT(var0);
            }
            default -> {
               return -1;
            }
         }
      }
   }

   public static void glFramebufferTexture2D(int var0, int var1, int var2, int var3, int var4) {
      if (framebufferSupported) {
         switch (framebufferType) {
            case 0 -> GL30.glFramebufferTexture2D(var0, var1, var2, var3, var4);
            case 1 -> ARBFramebufferObject.glFramebufferTexture2D(var0, var1, var2, var3, var4);
            case 2 -> EXTFramebufferObject.glFramebufferTexture2DEXT(var0, var1, var2, var3, var4);
         }
      }

   }

   public static void setActiveTexture(int var0) {
      if (arbMultitexture) {
         ARBMultitexture.glActiveTextureARB(var0);
      } else {
         GL13.glActiveTexture(var0);
      }

   }

   public static void setClientActiveTexture(int var0) {
      if (arbMultitexture) {
         ARBMultitexture.glClientActiveTextureARB(var0);
      } else {
         GL13.glClientActiveTexture(var0);
      }

   }

   public static void setLightmapTextureCoords(int var0, float var1, float var2) {
      if (arbMultitexture) {
         ARBMultitexture.glMultiTexCoord2fARB(var0, var1, var2);
      } else {
         GL13.glMultiTexCoord2f(var0, var1, var2);
      }

      if (var0 == lightmapTexUnit) {
         lastBrightnessX = var1;
         lastBrightnessY = var2;
      }

   }

   public static void glBlendFunc(int var0, int var1, int var2, int var3) {
      if (blendFuncSeparateSupported) {
         if (extBlendFuncSeparate) {
            EXTBlendFuncSeparate.glBlendFuncSeparateEXT(var0, var1, var2, var3);
         } else {
            GL14.glBlendFuncSeparate(var0, var1, var2, var3);
         }
      } else {
         GL11.glBlendFunc(var0, var1);
      }

   }

   public static boolean isFramebufferEnabled() {
      return Config.isFastRender() ? false : (Config.hasFsaa() ? false : framebufferSupported && Minecraft.getMinecraft().gameSettings.fboEnable);
   }

   public static void glBufferData(int var0, long var1, int var3) {
      if (arbVbo) {
         ARBVertexBufferObject.glBufferDataARB(var0, var1, var3);
      } else {
         GL15.glBufferData(var0, var1, var3);
      }

   }

   public static void glBufferSubData(int var0, long var1, ByteBuffer var3) {
      if (arbVbo) {
         ARBVertexBufferObject.glBufferSubDataARB(var0, var1, var3);
      } else {
         GL15.glBufferSubData(var0, var1, var3);
      }

   }

   public static void glCopyBufferSubData(int var0, int var1, long var2, long var4, long var6) {
      if (openGl31) {
         GL31.glCopyBufferSubData(var0, var1, var2, var4, var6);
      } else {
         ARBCopyBuffer.glCopyBufferSubData(var0, var1, var2, var4, var6);
      }

   }

   public static String getCpu() {
      return cpu == null ? "<unknown>" : cpu;
   }
}
