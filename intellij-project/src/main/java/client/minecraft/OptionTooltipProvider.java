package client.minecraft;

import client.gui.component.OptionButtonAccessor;
import client.util.LanguageFileLoader;
import java.awt.Rectangle;
import java.util.ArrayList;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings$Options;

public class OptionTooltipProvider implements TooltipProvider {
   public static final String TOOLTIP_SUFFIX = ".tooltip.";

   public Rectangle computeRectangle(GuiScreen var1, int var2, int var3) {
      int var4 = var1.width / 2 - 150;
      int var5 = var1.height / 6 - 7;
      if (var3 <= var5 + 98) {
         var5 += 105;
      }

      int var6 = var4 + 150 + 150;
      int var7 = var5 + 84 + 10;
      return new Rectangle(var4, var5, var6 - var4, var7 - var5);
   }

   public boolean isBorderEnabled() {
      return false;
   }

   public String[] computeTextArray(GuiButton var1, int var2) {
      if (!(var1 instanceof OptionButtonAccessor var3)) {
         return null;
      } else {
         GameSettings$Options var4 = var3.getOptions();
         String[] var5 = computeTextArray(var4.getEnumString());
         return var5;
      }
   }

   public static String[] computeTextArray(String var0) {
      ArrayList var2 = new ArrayList();

      for(int var3 = 0; var3 < 10; ++var3) {
         String var4 = var0 + ".tooltip." + (var3 + 1);
         String var5 = LanguageFileLoader.translateOrFallback(var4, (String)null);
         if (var5 == null) {
            break;
         }

         var2.add(var5);
      }

      if (var2.size() <= 0) {
         return null;
      } else {
         String[] var6 = (String[])var2.toArray(new String[var2.size()]);
         return var6;
      }
   }
}
