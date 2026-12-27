package client.minecraft;

import client.gui.component.ModuleOptionButton;
import client.util.LanguageFileLoader;
import client.util.StringPathUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;

public class ShaderOptionTooltipProvider extends OptionTooltipProvider {
   public String[] computeTextArray(GuiButton var1, int var2) {
      if (!(var1 instanceof ModuleOptionButton var3)) {
         return null;
      } else {
         ShaderOption var4 = var3.getShaderOption();
         String[] var5 = this.computeTextArray(var4, var2);
         return var5;
      }
   }

   public String[] computeTextArray(ShaderOption var1, int var2) {
      String var3 = var1.getDisplayName();
      String var4 = Config.nullToEmpty(var1.getDescriptionText()).trim();
      String[] var5 = this.computeTextArray(var4);
      GameSettings var6 = Config.getGameSettings();
      String var7 = null;
      if (!var3.equals(var1.getText()) && var6.advancedItemTooltips) {
         var7 = "§8" + LanguageFileLoader.translate("of.general.id") + ": " + var1.getText();
      }

      String var8 = null;
      if (var1.getTextArray_2() != null && var6.advancedItemTooltips) {
         var8 = "§8" + LanguageFileLoader.translate("of.general.from") + ": " + Config.join((Object[])var1.getTextArray_2());
      }

      String var9 = null;
      if (var1.getText_4() != null && var6.advancedItemTooltips) {
         String var10 = var1.isEnabled() ? var1.getValueText(var1.getText_4()) : LanguageFileLoader.translate("of.general.ambiguous");
         var9 = "§8" + LanguageFileLoader.getDefaultText() + ": " + var10;
      }

      ArrayList var12 = new ArrayList();
      var12.add(var3);
      var12.addAll(Arrays.asList(var5));
      if (var7 != null) {
         var12.add(var7);
      }

      if (var8 != null) {
         var12.add(var8);
      }

      if (var9 != null) {
         var12.add(var9);
      }

      String[] var11 = this.computeTextArray(var2, var12);
      return var11;
   }

   public String[] computeTextArrayForLine(String var1) {
      if (var1.length() <= 0) {
         return new String[0];
      } else {
         var1 = StringPathUtils.removePrefix(var1, "//");
         String[] var3 = var1.split("\\. ");

         for(int var4 = 0; var4 < var3.length; ++var4) {
            var3[var4] = "- " + var3[var4].trim();
            var3[var4] = StringPathUtils.removeSuffix(var3[var4], ".");
         }

         return var3;
      }
   }

   public String[] computeTextArray(int var1, List var2) {
      FontRenderer var4 = Config.getMinecraft().fontRendererObj;
      ArrayList var5 = new ArrayList();

      for(int var6 = 0; var6 < var2.size(); ++var6) {
         String var7 = (String)var2.get(var6);
         if (var7 != null && var7.length() > 0) {
            for(String var9 : client.util.DecompilerRuntime.<String>asIterable(var4.listFormattedStringToWidth(var7, var1))) {
               var5.add(var9);
            }
         }
      }

      String[] var10 = (String[])var5.toArray(new String[var5.size()]);
      return var10;
   }
}
