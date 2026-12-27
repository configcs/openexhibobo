package client.minecraft;

import client.util.OperatingSystemSwitchMap;
import client.util.ShaderMacro;
import net.minecraft.src.Config;
import net.minecraft.util.Util;
import net.minecraft.util.Util$EnumOS;

public class ShaderMacros {
   public static String prefix = "MC_";
   public static final String MC_VERSION = "MC_VERSION";
   public static final String MC_GL_VERSION = "MC_GL_VERSION";
   public static final String MC_GLSL_VERSION = "MC_GLSL_VERSION";
   public static final String MC_OS_WINDOWS = "MC_OS_WINDOWS";
   public static final String MC_OS_MAC = "MC_OS_MAC";
   public static final String MC_OS_LINUX = "MC_OS_LINUX";
   public static final String MC_OS_OTHER = "MC_OS_OTHER";
   public static final String MC_GL_VENDOR_ATI = "MC_GL_VENDOR_ATI";
   public static final String MC_GL_VENDOR_INTEL = "MC_GL_VENDOR_INTEL";
   public static final String MC_GL_VENDOR_NVIDIA = "MC_GL_VENDOR_NVIDIA";
   public static final String MC_GL_VENDOR_XORG = "MC_GL_VENDOR_XORG";
   public static final String MC_GL_VENDOR_OTHER = "MC_GL_VENDOR_OTHER";
   public static final String MC_GL_RENDERER_RADEON = "MC_GL_RENDERER_RADEON";
   public static final String MC_GL_RENDERER_GEFORCE = "MC_GL_RENDERER_GEFORCE";
   public static final String MC_GL_RENDERER_QUADRO = "MC_GL_RENDERER_QUADRO";
   public static final String MC_GL_RENDERER_INTEL = "MC_GL_RENDERER_INTEL";
   public static final String MC_GL_RENDERER_GALLIUM = "MC_GL_RENDERER_GALLIUM";
   public static final String MC_GL_RENDERER_MESA = "MC_GL_RENDERER_MESA";
   public static final String MC_GL_RENDERER_OTHER = "MC_GL_RENDERER_OTHER";
   public static final String MC_FXAA_LEVEL = "MC_FXAA_LEVEL";
   public static final String MC_NORMAL_MAP = "MC_NORMAL_MAP";
   public static final String MC_SPECULAR_MAP = "MC_SPECULAR_MAP";
   public static final String MC_RENDER_QUALITY = "MC_RENDER_QUALITY";
   public static final String MC_SHADOW_QUALITY = "MC_SHADOW_QUALITY";
   public static final String MC_HAND_DEPTH = "MC_HAND_DEPTH";
   public static final String MC_OLD_HAND_LIGHT = "MC_OLD_HAND_LIGHT";
   public static final String MC_OLD_LIGHTING = "MC_OLD_LIGHTING";
   public static ShaderMacro[] shaderMacroArray;

   public static String getOsMacro() {
      Util$EnumOS var0 = Util.getOSType();
      switch (OperatingSystemSwitchMap.valueArray[var0.ordinal()]) {
         case 1:
            return "MC_OS_WINDOWS";
         case 2:
            return "MC_OS_MAC";
         case 3:
            return "MC_OS_LINUX";
         default:
            return "MC_OS_OTHER";
      }
   }

   public static String getVendorMacro() {
      String var0 = Config.glVendorString;
      if (var0 == null) {
         return "MC_GL_VENDOR_OTHER";
      }

      var0 = var0.toLowerCase();
      return var0.startsWith("ati")
         ? "MC_GL_VENDOR_ATI"
         : (
            var0.startsWith("intel")
               ? "MC_GL_VENDOR_INTEL"
               : (var0.startsWith("nvidia") ? "MC_GL_VENDOR_NVIDIA" : (var0.startsWith("x.org") ? "MC_GL_VENDOR_XORG" : "MC_GL_VENDOR_OTHER"))
         );
   }

   public static String getRendererMacro() {
      String var0 = Config.glRendererString;
      if (var0 == null) {
         return "MC_GL_RENDERER_OTHER";
      }

      var0 = var0.toLowerCase();
      return var0.startsWith("amd")
         ? "MC_GL_RENDERER_RADEON"
         : (
            var0.startsWith("ati")
               ? "MC_GL_RENDERER_RADEON"
               : (
                  var0.startsWith("radeon")
                     ? "MC_GL_RENDERER_RADEON"
                     : (
                        var0.startsWith("gallium")
                           ? "MC_GL_RENDERER_GALLIUM"
                           : (
                              var0.startsWith("intel")
                                 ? "MC_GL_RENDERER_INTEL"
                                 : (
                                    var0.startsWith("geforce")
                                       ? "MC_GL_RENDERER_GEFORCE"
                                       : (
                                          var0.startsWith("nvidia")
                                             ? "MC_GL_RENDERER_GEFORCE"
                                             : (
                                                var0.startsWith("quadro")
                                                   ? "MC_GL_RENDERER_QUADRO"
                                                   : (
                                                      var0.startsWith("nvs")
                                                         ? "MC_GL_RENDERER_QUADRO"
                                                         : (var0.startsWith("mesa") ? "MC_GL_RENDERER_MESA" : "MC_GL_RENDERER_OTHER")
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   public static String getText() {
      return prefix;
   }

   public static ShaderMacro[] getShaderMacroArray() {
      if (shaderMacroArray == null) {
         String[] var1 = Config.getGlExtensions();
         ShaderMacro[] var2 = new ShaderMacro[var1.length];

         for (int var3 = 0; var3 < var1.length; var3++) {
            var2[var3] = new ShaderMacro(prefix + var1[var3], "");
         }

         shaderMacroArray = var2;
      }

      return shaderMacroArray;
   }

   public static String getSystemMacros() {
      StringBuilder var0 = new StringBuilder();
      appendIntMacro(var0, "MC_VERSION", Config.getMcVersionNumber());
      appendFlagMacro(var0, "MC_GL_VERSION " + Config.getGlVersion().getVersionNumber());
      appendFlagMacro(var0, "MC_GLSL_VERSION " + Config.getGlslVersion().getVersionNumber());
      appendFlagMacro(var0, getOsMacro());
      appendFlagMacro(var0, getVendorMacro());
      appendFlagMacro(var0, getRendererMacro());
      return var0.toString();
   }

   public static String getConfigMacros() {
      StringBuilder var0 = new StringBuilder();
      if (Shaders.configAntialiasingLevel > 0) {
         appendIntMacro(var0, "MC_FXAA_LEVEL", Shaders.configAntialiasingLevel);
      }

      if (Shaders.configNormalMap) {
         appendFlagMacro(var0, "MC_NORMAL_MAP");
      }

      if (Shaders.configSpecularMap) {
         appendFlagMacro(var0, "MC_SPECULAR_MAP");
      }

      appendFloatMacro(var0, "MC_RENDER_QUALITY", Shaders.configRenderResMul);
      appendFloatMacro(var0, "MC_SHADOW_QUALITY", Shaders.configShadowResMul);
      appendFloatMacro(var0, "MC_HAND_DEPTH", Shaders.configHandDepthMul);
      if (Shaders.isOldHandLight()) {
         appendFlagMacro(var0, "MC_OLD_HAND_LIGHT");
      }

      if (Shaders.isOldLighting()) {
         appendFlagMacro(var0, "MC_OLD_LIGHTING");
      }

      return var0.toString();
   }

   public static void appendIntMacro(StringBuilder var0, String var1, int var2) {
      var0.append("#define ");
      var0.append(var1);
      var0.append(" ");
      var0.append(var2);
      var0.append("\n");
   }

   public static void appendFloatMacro(StringBuilder var0, String var1, float var2) {
      var0.append("#define ");
      var0.append(var1);
      var0.append(" ");
      var0.append(var2);
      var0.append("\n");
   }

   public static void appendFlagMacro(StringBuilder var0, String var1) {
      var0.append("#define ");
      var0.append(var1);
      var0.append("\n");
   }
}
