package client.util;

import java.awt.Font;
import java.util.Map;

public enum Fonts {
   TENACITY("tenacity.ttf", "tenacity-bold.ttf", new int[]{12, 14, 16, 18, 20, 22, 24, 26, 28, 32, 36, 40, 80}),
   ARIAL("arial.ttf", new int[]{12, 14, 16, 18, 20, 24, 26, 30, 32, 35, 40, 45, 50, 55, 60}),
   TAHOMA("Tahoma.ttf", "tahoma-bold.ttf", new int[]{10, 12, 14, 16, 18, 20, 27}),
   RUBIK("rubik.ttf", "rubik-bold.ttf", new int[]{13, 18}),
   NEVERLOSE("neverlose.ttf", new int[]{12, 16, 17, 18, 22}),
   CSGO("csgo.ttf", new int[]{12, 14, 16, 17, 18, 20, 22, 24, 26, 30, 32, 35, 40, 45, 50, 55, 60}),
   EXHI("exhi.ttf", new int[]{12, 14, 16, 17, 18, 20, 22, 24, 26, 30, 32, 35, 40, 45, 50, 55, 60}),
   WATER("water.ttf", new int[]{16, 18, 20, 26, 30, 32, 35, 40, 45, 50, 55, 60, 100}),
   BIG("big.ttf", new int[]{16, 17, 18, 19, 20, 22, 24, 26, 30, 32, 35, 40, 45, 50, 55, 60}),
   MICON("micon.ttf", new int[]{16, 20, 26, 35, 40}),
   OXIDE("oxide.ttf", new int[]{12, 14, 16, 17, 18, 20, 22, 24, 26, 30, 32, 35, 40, 45, 50, 55, 60}),
   ICON("Icon.ttf", new int[]{16, 20, 26, 35, 40}),
   ICON2("Icon2.ttf", new int[]{16, 20, 26, 35, 40}),
   CALIBRI("calibri.ttf", "calibrib.ttf", new int[]{12, 16, 20, 26, 30, 40}),
   ROBOTO("roboto.ttf", "roboto-bold.ttf", new int[]{12, 13, 14, 16, 17, 18, 19, 20, 24, 30, 40}),
   MONTSERRAT("Montserrat-Medium.ttf", new int[]{12, 14, 18, 16, 20}),
   INSTANCE("SF.ttf", "SF-UI-Display-Bold.ttf", new int[]{12, 14, 15, 16, 18, 20, 22, 24, 26, 21});

   public final String regularFontFile;
   public final String boldFontFile;
   public final int[] valueArray;
   public Font font;
   public Font font_2;
   public static final Fonts[] fontsArray = getFontsArray();

   Fonts(String arg2, String arg3, int[] arg4) {
      this.regularFontFile = arg2;
      this.boldFontFile = arg3;
      this.valueArray = arg4;
   }

   Fonts(String arg2, int[] arg3) {
      this.regularFontFile = arg2;
      this.boldFontFile = null;
      this.valueArray = arg3;
   }

   public boolean hasBoldFont() {
      return this.boldFontFile != null;
   }

   void loadFonts() {
      this.font = FontLoader.computeFont(this.regularFontFile, 10);
      if (this.boldFontFile != null) {
         this.font_2 = FontLoader.computeFont(this.boldFontFile, 10);
      } else {
         this.font_2 = null;
      }
   }

   public Font computeFont(int var1) {
      return this.font.deriveFont(0, var1);
   }

   public Font computeFont_2(int var1) {
      return this.font_2 != null ? this.font_2.deriveFont(0, var1) : this.font.deriveFont(0, var1);
   }

   public int[] getValueArray() {
      return this.valueArray;
   }

   public TTFFontRenderer computeTTFFontRenderer(int var1) {
      return (TTFFontRenderer)((Map)FontLoader.fontCache.get(this)).get(var1);
   }

   public static Fonts[] getFontsArray() {
      return new Fonts[]{TENACITY, ARIAL, TAHOMA, RUBIK, NEVERLOSE, CSGO, EXHI, WATER, BIG, MICON, OXIDE, ICON, ICON2, CALIBRI, ROBOTO, MONTSERRAT, INSTANCE};
   }
}
