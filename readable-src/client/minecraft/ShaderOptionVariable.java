package client.minecraft;

import client.util.StringPathUtils;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.src.Config;

public class ShaderOptionVariable extends ShaderOption {
   public static final Pattern PATTERN = Pattern.compile("^\\s*#define\\s+(\\w+)\\s+(-?[0-9\\.Ff]+|\\w+)\\s*(//.*)?$");

   public ShaderOptionVariable(String var1, String var2, String var3, String[] var4, String var5) {
      super(var1, var2, var3, var4, var3, var5);
      this.setVisible(this.getTextArray().length > 1);
   }

   public String getSourceLine() {
      String var10000 = this.getText();
      String var1;
      String var2 = var1 = this.getText_3();
      String var3 = var10000;
      return "#define " + var3 + " " + var2 + " // Shader option " + var1;
   }

   public String getValueText(String var1) {
      String var2 = Shaders.translate("prefix." + this.getText(), "");
      String var3 = super.getValueText(var1);
      String var4 = Shaders.translate("suffix." + this.getText(), "");
      String var5 = var2 + var3 + var4;
      return var5;
   }

   public String getValueColor(String var1) {
      String var2 = var1.toLowerCase();
      return !var2.equals("false") && !var2.equals("off") ? "§a" : "§c";
   }

   public boolean matchesOptionLine(String var1) {
      Matcher var2 = PATTERN.matcher(var1);
      if (!var2.matches()) {
         return false;
      } else {
         String var3 = var2.group(1);
         return var3.matches(this.getText());
      }
   }

   public static ShaderOption computeShaderOption(String var0, String var1) {
      Matcher var2 = PATTERN.matcher(var0);
      if (!var2.matches()) {
         return null;
      } else {
         String var3 = var2.group(1);
         String var4 = var2.group(2);
         String var5 = var2.group(3);
         String var6 = StringPathUtils.extractBetween(var5, "[", "]");
         if (var6 != null && var6.length() > 0) {
            var5 = var5.replace(var6, "").trim();
         }

         String[] var7 = computeTextArray(var4, var6);
         if (var3 != null && var3.length() > 0) {
            var1 = StringPathUtils.removePrefix(var1, "/shaders/");
            ShaderOptionVariable var8 = new ShaderOptionVariable(var3, var5, var4, var7, var1);
            return var8;
         } else {
            return null;
         }
      }
   }

   public static String[] computeTextArray(String var0, String var1) {
      String[] var2 = new String[]{var0};
      if (var1 == null) {
         return var2;
      } else {
         var1 = var1.trim();
         var1 = StringPathUtils.removePrefix(var1, "[");
         var1 = StringPathUtils.removeSuffix(var1, "]");
         var1 = var1.trim();
         if (var1.length() <= 0) {
            return var2;
         } else {
            String[] var3 = Config.tokenize(var1, " ");
            if (var3.length <= 0) {
               return var2;
            } else {
               if (!Arrays.asList(var3).contains(var0)) {
                  var3 = (String[])Config.insert(var3, var0, 0);
               }

               return var3;
            }
         }
      }
   }
}
