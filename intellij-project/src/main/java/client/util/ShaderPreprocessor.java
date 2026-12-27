package client.util;

import client.minecraft.ShaderMacros;
import client.minecraft.ShaderOption;
import client.minecraft.Shaders;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.src.Config;

public class ShaderPreprocessor {
   public static InputStream computeInputStream(InputStream var0, String var1) throws IOException {
      String var2 = Config.readText(var0, "ASCII");
      String var3 = buildMacroHeader(var2);
      if (!var3.isEmpty()) {
         var2 = var3 + var2;
         if (Shaders.SAVE_FINAL_SHADERS) {
            String var4 = var1.replace(':', '/') + ".pre";
            Shaders.processFile(var4, var2);
         }

         var2 = preprocess(var2);
      }

      if (Shaders.SAVE_FINAL_SHADERS) {
         String var7 = var1.replace(':', '/');
         Shaders.processFile(var7, var2);
      }

      byte[] var8 = var2.getBytes("ASCII");
      return new ByteArrayInputStream(var8);
   }

   public static String preprocess(String var0) throws IOException {
      StringReader var1 = new StringReader(var0);
      BufferedReader var2 = new BufferedReader(var1);
      client.minecraft.optifine.ShaderPreprocessor var3 = new client.minecraft.optifine.ShaderPreprocessor();
      StringBuilder var4 = new StringBuilder();

      while (true) {
         String var5 = var2.readLine();
         if (var5 == null) {
            return var4.toString();
         }

         if (var3.processLine(var5) && !client.minecraft.optifine.ShaderPreprocessor.isDirective(var5)) {
            var4.append(var5);
            var4.append("\n");
         }
      }
   }

   public static String buildMacroHeader(String var0) throws IOException {
      StringBuilder var2 = new StringBuilder();
      Object var3 = null;
      ArrayList var4 = null;
      StringReader var5 = new StringReader(var0);
      BufferedReader var6 = new BufferedReader(var5);

      while (true) {
         String var7 = var6.readLine();
         if (var7 == null) {
            return var2.toString();
         }

         if (client.minecraft.optifine.ShaderPreprocessor.isDirective(var7)) {
            if (var2.length() == 0) {
               var2.append(ShaderMacros.getSystemMacros());
            }

            if (var4 == null) {
               var4 = new ArrayList<>(Arrays.asList(ShaderMacros.getShaderMacroArray()));
            }

            Iterator var8 = var4.iterator();

            while (var8.hasNext()) {
               ShaderMacro var9 = (ShaderMacro)var8.next();
               if (var7.contains(var9.getText())) {
                  var2.append(var9.buildDefinition());
                  var2.append("\n");
                  var8.remove();
               }
            }
         }
      }
   }

   public static List getDirectiveOptions() {
      ArrayList var1 = new ArrayList();
      ShaderOption[] var2 = Shaders.getShaderOptionArray();

      for (int var3 = 0; var3 < var2.length; var3++) {
         ShaderOption var4 = var2[var3];
         String var5 = var4.getSourceLine();
         if (var5 != null && var5.startsWith("#")) {
            var1.add(var4);
         }
      }

      return var1;
   }
}
