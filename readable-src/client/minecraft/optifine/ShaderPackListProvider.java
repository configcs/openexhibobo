package client.minecraft.optifine;

import client.gui.component.IconButton;
import client.minecraft.OptionTooltipProvider;
import client.minecraft.TooltipProvider;
import java.awt.Rectangle;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class ShaderPackListProvider implements TooltipProvider {
   public static final String DOWNLOAD_TRANSLATION_KEY = "of.options.shaders.DOWNLOAD";

   public Rectangle computeRectangle(GuiScreen var1, int var2, int var3) {
      int var4 = var1.width - 450;
      int var5 = 35;
      if (var4 < 10) {
         var4 = 10;
      }

      if (var3 <= var5 + 94) {
         var5 += 100;
      }

      int var6 = var4 + 150 + 150;
      int var7 = var5 + 84 + 10;
      return new Rectangle(var4, var5, var6 - var4, var7 - var5);
   }

   public boolean isBorderEnabled() {
      return true;
   }

   public String[] computeTextArray(GuiButton var1, int var2) {
      if (var1 instanceof IconButton) {
         return OptionTooltipProvider.computeTextArray("of.options.shaders.DOWNLOAD");
      } else if (!(var1 instanceof ShaderOptionButton)) {
         return null;
      } else {
         ShaderOptionButton var3 = (ShaderOptionButton)var1;
         ShaderSetting var4 = var3.getShaderSetting();
         String[] var5 = this.getTextArrayForShaderSetting(var4);
         return var5;
      }
   }

   public String[] getTextArrayForShaderSetting(ShaderSetting var1) {
      return OptionTooltipProvider.computeTextArray(var1.getText());
   }
}
