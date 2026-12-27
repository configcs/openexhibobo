package client.minecraft;

import client.util.LanguageFileLoader;
import client.util.StringPathUtils;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.src.Config;

public class ShaderOptionSwitch extends ShaderOption {
   public static final Pattern PATTERN = Pattern.compile("^\\s*(//)?\\s*#define\\s+([A-Za-z0-9_]+)\\s*(//.*)?$");
   public static final Pattern PATTERN_2 = Pattern.compile("^\\s*#if(n)?def\\s+([A-Za-z0-9_]+)(\\s*)?$");

   public ShaderOptionSwitch(String var1, String var2, String var3, String var4) {
      super(var1, var2, var3, new String[]{"false", "true"}, var3, var4);
   }

   public String getSourceLine() {
      return parseBoolean(this.getText_3()) ? "#define " + this.getText() + " // Shader option ON" : "//#define " + this.getText() + " // Shader option OFF";
   }

   public String getValueText(String var1) {
      String var2 = super.getValueText(var1);
      return var2 != var1 ? var2 : (parseBoolean(var1) ? LanguageFileLoader.getOnText() : LanguageFileLoader.getOffText());
   }

   public String getValueColor(String var1) {
      return parseBoolean(var1) ? "§a" : "§c";
   }

   public static ShaderOption computeShaderOption(String var0, String var1) {
      Matcher var2 = PATTERN.matcher(var0);
      if (!var2.matches()) {
         return null;
      } else {
         String var3 = var2.group(1);
         String var4 = var2.group(2);
         String var5 = var2.group(3);
         if (var4 != null && var4.length() > 0) {
            boolean var6 = Config.equals(var3, "//");
            boolean var7 = !var6;
            var1 = StringPathUtils.removePrefix(var1, "/shaders/");
            ShaderOptionSwitch var8 = new ShaderOptionSwitch(var4, var5, String.valueOf(var7), var1);
            return var8;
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
         String var3 = var2.group(2);
         return var3.matches(this.getText());
      }
   }

   public boolean isSwitchOption() {
      return true;
   }

   public boolean matchesConditionLine(String var1) {
      Matcher var2 = PATTERN_2.matcher(var1);
      if (var2.matches()) {
         String var3 = var2.group(2);
         if (var3.equals(this.getText())) {
            return true;
         }
      }

      return false;
   }

   public static boolean parseBoolean(String var0) {
      return Boolean.valueOf(var0);
   }
}
