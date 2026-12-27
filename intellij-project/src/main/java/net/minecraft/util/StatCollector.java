package net.minecraft.util;

public class StatCollector {
   public static StringTranslate localizedName = StringTranslate.getInstance();
   public static StringTranslate R = new StringTranslate();

   public static String translateToLocal(String var0) {
      return localizedName.translateKey(var0);
   }

   public static String translateToLocalFormatted(String var0, Object[] var1) {
      return localizedName.translateKeyFormat(var0, var1);
   }

   public static String J(String var0) {
      return R.translateKey(var0);
   }

   public static boolean canTranslate(String var0) {
      return localizedName.isKeyTranslated(var0);
   }

   public static long getLastTranslationUpdateTimeInMilliseconds() {
      return localizedName.getLastUpdateTimeInMilliseconds();
   }
}
