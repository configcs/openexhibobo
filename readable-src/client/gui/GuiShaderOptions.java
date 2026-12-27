package client.gui;

import client.gui.component.ModuleOptionButton;
import client.gui.component.OptionSlider;
import client.minecraft.ShaderOption;
import client.minecraft.ShaderOptionProfile;
import client.minecraft.ShaderOptionTooltipProvider;
import client.minecraft.Shaders;
import client.minecraft.TooltipGuiScreen;
import client.minecraft.TooltipManager;
import client.minecraft.optifine.TranslatedShaderOption;
import client.util.LanguageFileLoader;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;

public class GuiShaderOptions extends TooltipGuiScreen {
   public GuiScreen screen;
   public String title;
   public GameSettings gameSettings;
   public TooltipManager tooltipManager;
   public String screenName;
   public String screenTitle;
   public boolean hasChanges;
   public static final String PROFILE = "<profile>";
   public static final String EMPTY = "<empty>";
   public static final String ASTERISK = "*";

   public GuiShaderOptions(GuiScreen var1, GameSettings var2) {
      this.tooltipManager = new TooltipManager(this, new ShaderOptionTooltipProvider());
      this.screenName = null;
      this.screenTitle = null;
      this.hasChanges = false;
      this.title = "Shader Options";
      this.screen = var1;
      this.gameSettings = var2;
   }

   public GuiShaderOptions(GuiScreen var1, GameSettings var2, String var3) {
      this(var1, var2);
      this.screenName = var3;
      if (var3 != null) {
         this.screenTitle = Shaders.translate("screen." + var3, var3);
      }

   }

   public void initGui() {
      this.title = I18n.format("of.options.shaderOptionsTitle", new Object[0]);
      byte var2 = 100;
      int var3 = 0;
      byte var4 = 30;
      byte var5 = 20;
      byte var6 = 120;
      byte var7 = 20;
      int var8 = Shaders.getShaderPackColumns(this.screenName, 2);
      ShaderOption[] var9 = Shaders.computeShaderOptionArray(this.screenName);
      if (var9 != null) {
         int var10 = MathHelper.ceilDouble((double)var9.length / (double)9.0F);
         if (var8 < var10) {
            var8 = var10;
         }

         for(int var11 = 0; var11 < var9.length; ++var11) {
            ShaderOption var12 = var9[var11];
            if (var12 != null && var12.isVisible()) {
               int var13 = var11 % var8;
               int var14 = var11 / var8;
               int var15 = Math.min(this.width / var8, 200);
               var3 = (this.width - var15 * var8) / 2;
               int var16 = var13 * var15 + 5 + var3;
               int var17 = var4 + var14 * var5;
               int var18 = var15 - 10;
               String var19 = getOptionDisplayString(var12, var18);
               Object var20;
               if (Shaders.isShaderPackOptionSlider(var12.getText())) {
                  var20 = new OptionSlider(var2 + var11, var16, var17, var18, var7, var12, var19);
               } else {
                  var20 = new ModuleOptionButton(var2 + var11, var16, var17, var18, var7, var12, var19);
               }

               ((ModuleOptionButton)var20).enabled = var12.isEnabled();
               this.buttonList.add(var20);
            }
         }
      }

      this.buttonList.add(new GuiButton(201, this.width / 2 - var6 - 20, this.height / 6 + 168 + 11, var6, var7, I18n.format("controls.reset", new Object[0])));
      this.buttonList.add(new GuiButton(200, this.width / 2 + 20, this.height / 6 + 168 + 11, var6, var7, I18n.format("gui.done", new Object[0])));
   }

   public static String getOptionDisplayString(ShaderOption var0, int var1) {
      String var3 = var0.getDisplayName();
      if (var0 instanceof TranslatedShaderOption var9) {
         return var3 + "...";
      } else {
         FontRenderer var4 = Config.getMinecraft().fontRendererObj;

         for(int var5 = var4.getStringWidthCached(": " + LanguageFileLoader.getOffText()) + 5; var4.getStringWidthCached(var3) + var5 >= var1 && var3.length() > 0; var3 = var3.substring(0, var3.length() - 1)) {
         }

         String var10 = var0.isValueChanged() ? var0.getValueColor(var0.getText_3()) : "";
         String var6 = var0.getValueText(var0.getText_3());
         return var3 + ": " + var10 + var6;
      }
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.enabled) {
         if (var1.id < 200 && var1 instanceof ModuleOptionButton) {
            ModuleOptionButton var3 = (ModuleOptionButton)var1;
            ShaderOption var4 = var3.getShaderOption();
            if (var4 instanceof TranslatedShaderOption) {
               String var9 = var4.getText();
               GuiShaderOptions var6 = new GuiShaderOptions(this, this.gameSettings, var9);
               this.mc.displayGuiScreen(var6);
               return;
            }

            if (isShiftKeyDown()) {
               var4.resetValue();
            } else if (var3.isClickable()) {
               var4.nextValue();
            }

            this.updateOptionButtons();
            this.hasChanges = true;
         }

         if (var1.id == 201) {
            ShaderOption[] var7 = Shaders.computeShaderOptionArray_2(Shaders.getShaderOptionArray());

            for(int var8 = 0; var8 < var7.length; ++var8) {
               ShaderOption var5 = var7[var8];
               var5.resetValue();
               this.hasChanges = true;
            }

            this.updateOptionButtons();
         }

         if (var1.id == 200) {
            if (this.hasChanges) {
               Shaders.saveShaderPackOptions();
               this.hasChanges = false;
               Shaders.uninit();
            }

            this.mc.displayGuiScreen(this.screen);
         }
      }

   }

   public void actionPerformedRightClick(GuiButton var1) {
      if (var1 instanceof ModuleOptionButton var3) {
         ShaderOption var4 = var3.getShaderOption();
         if (isShiftKeyDown()) {
            var4.resetValue();
         } else if (var3.isClickable()) {
            var4.prevValue();
         }

         this.updateOptionButtons();
         this.hasChanges = true;
      }

   }

   public void onGuiClosed() {
      super.onGuiClosed();
      if (this.hasChanges) {
         Shaders.saveShaderPackOptions();
         this.hasChanges = false;
         Shaders.uninit();
      }

   }

   public void updateOptionButtons() {
      for(GuiButton var3 : client.util.DecompilerRuntime.<GuiButton>asIterable(this.buttonList)) {
         if (var3 instanceof ModuleOptionButton var4) {
            ShaderOption var5 = var4.getShaderOption();
            if (var5 instanceof ShaderOptionProfile var6) {
               var6.prevValue();
            }

            var4.displayString = getOptionDisplayString(var5, var4.getButtonWidth());
            var4.refresh();
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      if (this.screenTitle != null) {
         this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 15, 16777215);
      } else {
         this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 15, 16777215);
      }

      super.drawScreen(var1, var2, var3);
      this.tooltipManager.drawTooltip(var1, var2, this.buttonList);
   }
}
