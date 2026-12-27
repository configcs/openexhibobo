package client.util;

public class ValueParser {
   public static Object parseValue(String var0, Object var1) {
      if (var0.contains(".")) {
         return var0.toLowerCase().contains("f") ? Float.parseFloat(var0) : Double.parseDouble(var0);
      } else {
         return isInteger(var0) ? Integer.parseInt(var0) : var0;
      }
   }

   public static boolean isInteger(String var0) {
      try {
         Integer.parseInt(var0);
         return true;
      } catch (NumberFormatException var2) {
         return false;
      }
   }
}
