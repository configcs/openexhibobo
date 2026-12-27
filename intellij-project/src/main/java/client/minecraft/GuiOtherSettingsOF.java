package client.minecraft;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiOtherSettingsOF extends GuiScreen implements GuiYesNoCallback {
   public final GuiScreen screen;
   public String title;
   public final GameSettings gameSettings;
   public static final GameSettings$Options[] optionsArray;
   public final TooltipManager tooltipManager = new TooltipManager(this, new OptionTooltipProvider());
   public static final long TITLE_COLOR = 4486767315546800127L;

   public GuiOtherSettingsOF(GuiScreen var1, GameSettings var2) {
      this.screen = var1;
      this.gameSettings = var2;
   }

   public void initGui() {
      this.title = I18n.format("of.options.otherTitle", new Object[0]);
      this.buttonList.clear();

      for(int var2 = 0; var2 < optionsArray.length; ++var2) {
         GameSettings$Options var3 = optionsArray[var2];
         int var4 = this.width / 2 - 155 + var2 % 2 * 160;
         int var5 = this.height / 6 + 21 * (var2 / 2) - 12;
         if (!var3.H()) {
            this.buttonList.add(new GuiOptionSlider(var3.returnEnumOrdinal(), var4, var5, var3, this.gameSettings.getKeyBinding(var3)));
         } else {
            this.buttonList.add(new OptionButton(var3.returnEnumOrdinal(), var4, var5, var3));
         }
      }

      this.buttonList.add(new GuiButton(210, this.width / 2 - 100, this.height / 6 + 168 + 11 - 44, I18n.format("of.options.other.reset", new Object[0])));
      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168 + 11, I18n.format("gui.done", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.enabled) {
         if (var1.id < 200 && var1 instanceof GuiOptionButton) {
            this.gameSettings.setOptionValue(((GuiOptionButton)var1).returnEnumOptions(), 1);
            var1.displayString = this.gameSettings.getKeyBinding(GameSettings$Options.getEnumOptions(var1.id));
         }

         if (var1.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.screen);
         }

         if (var1.id == 210) {
            this.mc.gameSettings.saveOptions();
            GuiYesNo var2 = new GuiYesNo(this, I18n.format("of.message.other.reset", new Object[0]), "", 9999);
            this.mc.displayGuiScreen(var2);
         }
      }

   }

   public void confirmClicked(boolean var1, int var2) {
      if (var1) {
         this.mc.gameSettings.resetSettings();
      }

      this.mc.displayGuiScreen(this);
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 15, (int)TITLE_COLOR);
      super.drawScreen(var1, var2, var3);
      this.tooltipManager.drawTooltip(var1, var2, this.buttonList);
   }

   static {
      optionsArray = new GameSettings$Options[]{GameSettings$Options.LAGOMETER, GameSettings$Options.PROFILER, GameSettings$Options.SHOW_FPS, GameSettings$Options.ADVANCED_TOOLTIPS, GameSettings$Options.WEATHER, GameSettings$Options.TIME, GameSettings$Options.USE_FULLSCREEN, GameSettings$Options.FULLSCREEN_MODE, GameSettings$Options.ANAGLYPH, GameSettings$Options.AUTOSAVE_TICKS, GameSettings$Options.SCREENSHOT_SIZE, GameSettings$Options.SHOW_GL_ERRORS};
   }
}
