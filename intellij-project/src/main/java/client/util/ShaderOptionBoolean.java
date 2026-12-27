package client.util;

import client.minecraft.ShaderOption;
import client.minecraft.ShaderOptionSwitch;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShaderOptionBoolean extends ShaderOptionSwitch {
   public static final Pattern PATTERN = Pattern.compile("^\\s*const\\s*bool\\s*([A-Za-z0-9_]+)\\s*=\\s*(true|false)\\s*;\\s*(//.*)?$");

   public ShaderOptionBoolean(String var1, String var2, String var3, String var4) {
      super(var1, var2, var3, var4);
   }

   public String getSourceLine() {
      String var10000 = this.getText();
      String var1;
      String var2 = var1 = this.getText_3();
      String var3 = var10000;
      return "const bool " + var3 + " = " + var2 + "; // Shader option " + var1;
   }

   public static ShaderOption computeShaderOption(String var0, String var1) {
      Matcher var2 = PATTERN.matcher(var0);
      if (!var2.matches()) {
         return null;
      } else {
         String var3 = var2.group(1);
         String var4 = var2.group(2);
         String var5 = var2.group(3);
         if (var3 != null && var3.length() > 0) {
            var1 = StringPathUtils.removePrefix(var1, "/shaders/");
            ShaderOptionBoolean var6 = new ShaderOptionBoolean(var3, var5, var4, var1);
            ((ShaderOption)var6).setVisible(false);
            return var6;
         } else {
            return null;
         }
      }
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

   public boolean isSwitchOption() {
      return false;
   }
}
