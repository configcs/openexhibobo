package client.util;

import client.minecraft.ShaderExpression;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShaderPackParserHelper {
   public static Pattern pattern = Pattern.compile("\\s*uniform\\s+\\w+\\s+(\\w+).*");
   public static Pattern pattern_2 = Pattern.compile("\\s*attribute\\s+\\w+\\s+(\\w+).*");
   public static Pattern pattern_3 = Pattern.compile("\\s*const\\s+int\\s+(\\w+)\\s*=\\s*([-+.\\w]+)\\s*;.*");
   public static Pattern pattern_4 = Pattern.compile("\\s*const\\s+float\\s+(\\w+)\\s*=\\s*([-+.\\w]+)\\s*;.*");
   public static Pattern pattern_5 = Pattern.compile("\\s*const\\s+vec4\\s+(\\w+)\\s*=\\s*(.+)\\s*;.*");
   public static Pattern pattern_6 = Pattern.compile("\\s*const\\s+bool\\s+(\\w+)\\s*=\\s*(\\w+)\\s*;.*");
   public static Pattern pattern_7 = Pattern.compile("\\s*(/\\*|//)?\\s*([A-Z]+):\\s*(\\w+)\\s*(\\*/.*|\\s*)");
   public static Pattern pattern_8 = Pattern.compile("\\s*#\\s*extension\\s+(\\w+)\\s*:\\s*(\\w+).*");
   public static Pattern pattern_9 = Pattern.compile(".*deferred[0-9]*\\.fsh");
   public static Pattern pattern_10 = Pattern.compile(".*composite[0-9]*\\.fsh");
   public static Pattern pattern_11 = Pattern.compile(".*final\\.fsh");
   public static Pattern pattern_12 = Pattern.compile("[0-7N]*");

   public static ShaderExpression computeShaderExpression(String var0) {
      Matcher var1 = pattern.matcher(var0);
      if (var1.matches()) {
         return new ShaderExpression(1, var1.group(1), "", var0);
      } else {
         Matcher var2 = pattern_2.matcher(var0);
         if (var2.matches()) {
            return new ShaderExpression(2, var2.group(1), "", var0);
         } else {
            Matcher var3 = pattern_7.matcher(var0);
            if (var3.matches()) {
               return new ShaderExpression(6, var3.group(2), var3.group(3), var0);
            } else {
               Matcher var4 = pattern_3.matcher(var0);
               if (var4.matches()) {
                  return new ShaderExpression(3, var4.group(1), var4.group(2), var0);
               } else {
                  Matcher var5 = pattern_4.matcher(var0);
                  if (var5.matches()) {
                     return new ShaderExpression(4, var5.group(1), var5.group(2), var0);
                  } else {
                     Matcher var6 = pattern_6.matcher(var0);
                     if (var6.matches()) {
                        return new ShaderExpression(5, var6.group(1), var6.group(2), var0);
                     } else {
                        Matcher var7 = pattern_8.matcher(var0);
                        if (var7.matches()) {
                           return new ShaderExpression(7, var7.group(1), var7.group(2), var0);
                        } else {
                           Matcher var8 = pattern_5.matcher(var0);
                           return var8.matches() ? new ShaderExpression(8, var8.group(1), var8.group(2), var0) : null;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static int parseIndex(String var0, String var1, int var2, int var3) {
      if (var0.length() != var1.length() + 1) {
         return -1;
      } else if (!var0.startsWith(var1)) {
         return -1;
      } else {
         int var4 = var0.charAt(var1.length()) - 48;
         return var4 >= var2 && var4 <= var3 ? var4 : -1;
      }
   }

   public static int parseShadowTextureIndex(String var0) {
      return var0.equals("shadow") ? 0 : (var0.equals("watershadow") ? 1 : parseIndex(var0, "shadowtex", 0, 1));
   }

   public static int parseShadowColorIndex(String var0) {
      return var0.equals("shadowcolor") ? 0 : parseIndex(var0, "shadowcolor", 0, 1);
   }

   public static int parseDepthTextureIndex(String var0) {
      return parseIndex(var0, "depthtex", 0, 2);
   }

   public static int parseGauxOrColortexIndex(String var0) {
      int var1 = parseIndex(var0, "gaux", 1, 4);
      return var1 > 0 ? var1 + 3 : parseIndex(var0, "colortex", 4, 7);
   }

   public static boolean isDeferredProgram(String var0) {
      return pattern_9.matcher(var0).matches();
   }

   public static boolean isCompositeProgram(String var0) {
      return pattern_10.matcher(var0).matches();
   }

   public static boolean isFinalProgram(String var0) {
      return pattern_11.matcher(var0).matches();
   }

   public static boolean isValidDrawBuffers(String var0) {
      return pattern_12.matcher(var0).matches();
   }
}
