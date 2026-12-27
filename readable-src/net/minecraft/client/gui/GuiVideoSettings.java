package net.minecraft.client.gui;

import client.gui.GuiQualitySettings;
import client.gui.GuiShaders;
import client.minecraft.GuiOtherSettingsOF;
import client.minecraft.OptionButton;
import client.minecraft.OptionTooltipProvider;
import client.minecraft.TooltipGuiScreen;
import client.minecraft.TooltipManager;
import client.minecraft.optifine.GuiAnimationSettings;
import client.minecraft.optifine.GuiDetailSettings;
import client.minecraft.optifine.GuiPerformanceSettings;
import client.util.LanguageFileLoader;
import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;
import net.minecraft.src.Config;

public class GuiVideoSettings extends TooltipGuiScreen {
   public GuiScreen parentGuiScreen;
   public String screenTitle = "Video Settings";
   public GameSettings guiGameSettings;
   public static GameSettings$Options[] videoOptions;
   public TooltipManager tooltipManager = new TooltipManager(this, new OptionTooltipProvider());

   public GuiVideoSettings(GuiScreen var1, GameSettings var2) {
      this.parentGuiScreen = var1;
      this.guiGameSettings = var2;
   }

   public void initGui() {
      this.screenTitle = I18n.format("options.videoTitle", new Object[0]);
      this.buttonList.clear();

      for(int var2 = 0; var2 < videoOptions.length; ++var2) {
         GameSettings$Options var3 = videoOptions[var2];
         if (var3 != null) {
            int var4 = this.width / 2 - 155 + var2 % 2 * 160;
            int var5 = this.height / 6 + 21 * (var2 / 2) - 12;
            if (var3.H()) {
               this.buttonList.add(new OptionButton(var3.returnEnumOrdinal(), var4, var5, var3));
            } else {
               this.buttonList.add(new client.minecraft.GuiOptionSlider(var3.returnEnumOrdinal(), var4, var5, var3, this.guiGameSettings.getKeyBinding(var3)));
            }
         }
      }

      int var6 = this.height / 6 + 21 * (videoOptions.length / 2) - 12;
      int var10 = 0;
      var10 = this.width / 2 - 155 + 0;
      this.buttonList.add(new GuiOptionButton(231, var10, var6, LanguageFileLoader.translate("of.options.shaders")));
      var10 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(202, var10, var6, LanguageFileLoader.translate("of.options.quality")));
      var6 += 21;
      var10 = this.width / 2 - 155 + 0;
      this.buttonList.add(new GuiOptionButton(201, var10, var6, LanguageFileLoader.translate("of.options.details")));
      var10 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(212, var10, var6, LanguageFileLoader.translate("of.options.performance")));
      var6 += 21;
      var10 = this.width / 2 - 155 + 0;
      this.buttonList.add(new GuiOptionButton(211, var10, var6, LanguageFileLoader.translate("of.options.animations")));
      var10 = this.width / 2 - 155 + 160;
      this.buttonList.add(new GuiOptionButton(222, var10, var6, LanguageFileLoader.translate("of.options.other")));
      var6 += 21;
      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168 + 11, I18n.format("gui.done", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      this.applyOptionChange(var1, 1);
   }

   public void actionPerformedRightClick(GuiButton var1) {
      if (var1.id == GameSettings$Options.GUI_SCALE.ordinal()) {
         this.applyOptionChange(var1, -1);
      }

   }

   public void applyOptionChange(GuiButton var1, int var2) {
      if (var1.enabled) {
         int var3 = this.guiGameSettings.guiScale;
         if (var1.id < 200 && var1 instanceof GuiOptionButton) {
            this.guiGameSettings.setOptionValue(((GuiOptionButton)var1).returnEnumOptions(), var2);
            var1.displayString = this.guiGameSettings.getKeyBinding(GameSettings$Options.getEnumOptions(var1.id));
         }

         if (var1.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentGuiScreen);
         }

         if (this.guiGameSettings.guiScale != var3) {
            ScaledResolution var4 = new ScaledResolution(this.mc);
            int var5 = var4.getScaledWidth();
            int var6 = var4.getScaledHeight();
            this.setWorldAndResolution(this.mc, var5, var6);
         }

         if (var1.id == 201) {
            this.mc.gameSettings.saveOptions();
            GuiDetailSettings var7 = new GuiDetailSettings(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var7);
         }

         if (var1.id == 202) {
            this.mc.gameSettings.saveOptions();
            GuiQualitySettings var8 = new GuiQualitySettings(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var8);
         }

         if (var1.id == 211) {
            this.mc.gameSettings.saveOptions();
            GuiAnimationSettings var9 = new GuiAnimationSettings(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var9);
         }

         if (var1.id == 212) {
            this.mc.gameSettings.saveOptions();
            GuiPerformanceSettings var10 = new GuiPerformanceSettings(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var10);
         }

         if (var1.id == 222) {
            this.mc.gameSettings.saveOptions();
            GuiOtherSettingsOF var11 = new GuiOtherSettingsOF(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var11);
         }

         if (var1.id == 231) {
            if (Config.hasFsaa() || Config.hasAntialiasing()) {
               Config.showMessageScreen(LanguageFileLoader.translate("of.message.shaders.aa1"), LanguageFileLoader.translate("of.message.shaders.aa2"));
               return;
            }

            if (Config.isAnisotropicFiltering()) {
               Config.showMessageScreen(LanguageFileLoader.translate("of.message.shaders.af1"), LanguageFileLoader.translate("of.message.shaders.af2"));
               return;
            }

            if (Config.isFastRender()) {
               Config.showMessageScreen(LanguageFileLoader.translate("of.message.shaders.fr1"), LanguageFileLoader.translate("of.message.shaders.fr2"));
               return;
            }

            if (Config.getGameSettings().anaglyph) {
               Config.showMessageScreen(LanguageFileLoader.translate("of.message.shaders.an1"), LanguageFileLoader.translate("of.message.shaders.an2"));
               return;
            }

            this.mc.gameSettings.saveOptions();
            GuiShaders var12 = new GuiShaders(this, this.guiGameSettings);
            this.mc.displayGuiScreen(var12);
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 15, 16777215);
      String var4 = Config.getVersion();
      String var5 = "HD_U";
      if (var5.equals("HD")) {
         var4 = "OptiFine HD M6_pre2";
      }

      if (var5.equals("HD_U")) {
         var4 = "OptiFine HD M6_pre2 Ultra";
      }

      if (var5.equals("L")) {
         var4 = "OptiFine M6_pre2 Light";
      }

      this.Q(this.fontRendererObj, var4, 2, this.height - 10, 8421504);
      String var6 = "Minecraft 1.8.9";
      int var7 = this.fontRendererObj.getStringWidthCached(var6);
      this.Q(this.fontRendererObj, var6, this.width - var7 - 2, this.height - 10, 8421504);
      super.drawScreen(var1, var2, var3);
      this.tooltipManager.drawTooltip(var1, var2, this.buttonList);
   }

   public static int getButtonWidth(GuiButton var0) {
      return var0.width;
   }

   public static int getButtonHeight(GuiButton var0) {
      return var0.height;
   }

   public static void drawGradientRect(GuiScreen var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.drawGradientRect(var1, var2, var3, var4, var5, var6);
   }

   public static String getChatInputText(GuiChat var0) {
      return var0.inputField.getText();
   }

   static {
      videoOptions = new GameSettings$Options[]{GameSettings$Options.GRAPHICS, GameSettings$Options.RENDER_DISTANCE, GameSettings$Options.AMBIENT_OCCLUSION, GameSettings$Options.FRAMERATE_LIMIT, GameSettings$Options.AO_LEVEL, GameSettings$Options.VIEW_BOBBING, GameSettings$Options.GUI_SCALE, GameSettings$Options.USE_VBO, GameSettings$Options.GAMMA, GameSettings$Options.BLOCK_ALTERNATIVES, GameSettings$Options.DYNAMIC_LIGHTS, GameSettings$Options.DYNAMIC_FOV};
   }
}
