package client.util;

import java.awt.Font;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

public final class FontLoader {
   public static final Map fontCache = new HashMap();
   public static UnaryOperator unaryOperator = UnaryOperator.identity();

   public static String transformText(String var0) {
      return var0 == null ? "" : (String)unaryOperator.apply(var0);
   }

   public FontLoader() {
   }

   public static void reloadFonts() {
      fontCache.clear();

      for(Fonts var4 : Fonts.values()) {
         var4.loadFonts();
         HashMap var5 = new HashMap();
         if (var4.hasBoldFont()) {
            for(int var14 : var4.getValueArray()) {
               TTFFontRenderer var10 = new TTFFontRenderer(var4.computeFont(var14));
               var10.setTTFFontRenderer(new TTFFontRenderer(var4.computeFont_2(var14)));
               var5.put(var14, var10);
            }
         } else {
            for(int var9 : var4.getValueArray()) {
               var5.put(var9, new TTFFontRenderer(var4.computeFont(var9)));
            }
         }

         fontCache.put(var4, var5);
      }

   }

   public static Font computeFont(String var0, int var1) {
      return computeFont(new ResourceLocation("exhi/font/" + var0), var1);
   }

   public static Font computeFont(ResourceLocation var0, int var1) {
      try {
         InputStream var2 = Minecraft.getMinecraft().getResourceManager().getResource(var0).getInputStream();
         Font var3 = Font.createFont(0, var2);
         return var3.deriveFont(0, (float)var1);
      } catch (Exception var4) {
         var4.printStackTrace();
         System.err.println("TenacityFonts: missing or invalid font resource " + String.valueOf(var0) + " — using fallback.");
         return new Font("SansSerif", 0, var1);
      }
   }
}
