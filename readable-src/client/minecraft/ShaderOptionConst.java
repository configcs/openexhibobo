package client.minecraft;

import client.util.StringPathUtils;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShaderOptionConst extends ShaderOptionVariable {
   public String type = null;
   public static final Pattern PATTERN = Pattern.compile("^\\s*const\\s*(float|int)\\s*([A-Za-z0-9_]+)\\s*=\\s*(-?[0-9\\.]+f?F?)\\s*;\\s*(//.*)?$");

   public ShaderOptionConst(String var1, String var2, String var3, String var4, String[] var5, String var6) {
      super(var1, var3, var4, var5, var6);
      this.type = var2;
   }

   public String getSourceLine() {
      String var10000 = this.type;
      String var10001 = this.getText();
      String var1;
      String var2 = var1 = this.getText_3();
      String var3 = var10001;
      String var4 = var10000;
      return "const " + var4 + " " + var3 + " = " + var2 + "; // Shader option " + var1;
   }

   public boolean matchesOptionLine(String var1) {
      Matcher var2 = PATTERN.matcher(var1);
      if (!var2.matches()) {
         return false;
      } else {
         String var3 = var2.group(2);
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
         String var6 = var2.group(4);
         String var7 = StringPathUtils.extractBetween(var6, "[", "]");
         if (var7 != null && var7.length() > 0) {
            var6 = var6.replace(var7, "").trim();
         }

         String[] var8 = computeTextArray(var5, var7);
         if (var4 != null && var4.length() > 0) {
            var1 = StringPathUtils.removePrefix(var1, "/shaders/");
            ShaderOptionConst var9 = new ShaderOptionConst(var4, var3, var6, var5, var8, var1);
            return var9;
         } else {
            return null;
         }
      }
   }
}
