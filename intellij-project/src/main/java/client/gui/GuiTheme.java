package client.gui;

import client.util.StringPredicate;

public enum GuiTheme {
   DEFAULT,
   ETB(GuiTheme::lambda$static$0),
   VAPE(GuiTheme::lambda$static$1),
   MODERN(GuiTheme::lambda$static$2),
   OLD(GuiTheme::lambda$static$3),
   VIRTUE(GuiTheme::lambda$static$4),
   REMIX(GuiTheme::lambda$static$5),
   VIRTUE6(GuiTheme::lambda$static$6),
   NOVOLINE(GuiTheme::lambda$static$7),
   ASTOLFO(GuiTheme::lambda$static$8);

   public final StringPredicate stringPredicate;
   public static final GuiTheme[] guiThemeArray = getGuiThemeArray();

   GuiTheme() {
      this.stringPredicate = null;
   }

   GuiTheme(StringPredicate arg2) {
      this.stringPredicate = arg2;
   }

   public static GuiTheme computeGuiTheme(String var0) {
      if (var0 == null) {
         return DEFAULT;
      }

      GuiTheme[] var2 = values();
      int var3 = var2.length;
      int var4 = 0;
      if (var4 < var3) {
         GuiTheme var5 = var2[var4];
         if (var5 != DEFAULT) {
            if (var5.stringPredicate == null) {
            }

            if (var5.stringPredicate.matches(var0)) {
               return var5;
            }
         }

         var4++;
      }

      return DEFAULT;
   }

   public boolean isCustomTheme() {
      return this != DEFAULT;
   }

   public static boolean matchesAny(String var0, String var1, String var2) {
      return var1.equals(var0) || var2.equals(var0);
   }

   public static boolean matchesAnyIgnoreCase(String var0, String[] var1) {
      String[] var3 = var1;
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         String var6 = var3[var5];
         if (var6.equalsIgnoreCase(var0)) {
            return true;
         }

         var5++;
      }

      return false;
   }

   public static boolean lambda$static$8(String var0) {
      return var0.equalsIgnoreCase("Astolfo");
   }

   public static boolean lambda$static$7(String var0) {
      return var0.equalsIgnoreCase("Novoline");
   }

   public static boolean lambda$static$6(String var0) {
      return var0.equalsIgnoreCase("Virtue 6");
   }

   public static boolean lambda$static$5(String var0) {
      return var0.equalsIgnoreCase("Remix");
   }

   public static boolean lambda$static$4(String var0) {
      return var0.equalsIgnoreCase("DREAMTRAPGAY");
   }

   public static boolean lambda$static$3(String var0) {
      return "old".equalsIgnoreCase(var0);
   }

   public static boolean lambda$static$2(String var0) {
      return "exhibobo".equalsIgnoreCase(var0);
   }

   public static boolean lambda$static$1(String var0) {
      return matchesAnyIgnoreCase(var0, new String[]{"VAPE V4", "VAPEV4", "VAPE"});
   }

   public static boolean lambda$static$0(String var0) {
      return "ETBISTRASH".equals(var0);
   }

   public static GuiTheme[] getGuiThemeArray() {
      return new GuiTheme[]{DEFAULT, ETB, VAPE, MODERN, OLD, VIRTUE, REMIX, VIRTUE6, NOVOLINE, ASTOLFO};
   }
}
