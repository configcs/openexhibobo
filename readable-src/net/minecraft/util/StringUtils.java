package net.minecraft.util;

import java.util.regex.Pattern;

public class StringUtils {
   public static final Pattern g = Pattern.compile("(?i)\\u00A7[0-9A-F]");
   public static final Pattern patternControlCode = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");
   public static final Pattern h = Pattern.compile("(?i)\\u00A7[0-9A-Za-z]");
   public static final Pattern G = Pattern.compile("(?i)\\u00A7[G-JP-QS-Zg-jp-qs-z]");

   public static String ticksToElapsedTime(int var0) {
      int var1 = var0 / 20;
      int var2 = var1 / 60;
      var1 %= 60;
      return var1 < 10 ? var2 + ":0" + var1 : var2 + ":" + var1;
   }

   public static String stripControlCodes(String var0) {
      return patternControlCode.matcher(var0).replaceAll("");
   }

   public static String u(String var0) {
      return g.matcher(var0).replaceAll("§r");
   }

   public static String j(String var0) {
      return h.matcher(var0).replaceAll("");
   }

   public static String Z(String var0) {
      return G.matcher(var0).replaceAll("");
   }

   public static boolean isNullOrEmpty(String var0) {
      return org.apache.commons.lang3.StringUtils.isEmpty(var0);
   }
}
