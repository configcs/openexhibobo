package client.gui;

import client.minecraft.GuiOptionSlider;
import client.minecraft.OptionButton;
import client.minecraft.OptionTooltipProvider;
import client.minecraft.TooltipManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiQualitySettings extends GuiScreen {
   public final GuiScreen screen;
   public String title;
   public final GameSettings gameSettings;
   public static final GameSettings$Options[] optionsArray;
   public final TooltipManager tooltipManager = new TooltipManager(this, new OptionTooltipProvider());
   public static final long TITLE_COLOR = 6317265815708106751L;

   public GuiQualitySettings(GuiScreen var1, GameSettings var2) {
      this.screen = var1;
      this.gameSettings = var2;
   }

   public void initGui() {
      this.title = I18n.format("of.options.qualityTitle", new Object[0]);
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

      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168 + 11, I18n.format("gui.done", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.enabled) {
         if (var1.id < 200 && var1 instanceof net.minecraft.client.gui.GuiOptionButton) {
            this.gameSettings.setOptionValue(((net.minecraft.client.gui.GuiOptionButton)var1).returnEnumOptions(), 1);
            var1.displayString = this.gameSettings.getKeyBinding(GameSettings$Options.getEnumOptions(var1.id));
         }

         if (var1.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.screen);
         }

         if (var1.id != GameSettings$Options.AA_LEVEL.ordinal()) {
            ScaledResolution var2 = new ScaledResolution(this.mc);
            this.setWorldAndResolution(this.mc, var2.getScaledWidth(), var2.getScaledHeight());
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 15, (int)TITLE_COLOR);
      super.drawScreen(var1, var2, var3);
      this.tooltipManager.drawTooltip(var1, var2, this.buttonList);
   }

   static {
      optionsArray = new GameSettings$Options[]{GameSettings$Options.MIPMAP_LEVELS, GameSettings$Options.MIPMAP_TYPE, GameSettings$Options.AF_LEVEL, GameSettings$Options.AA_LEVEL, GameSettings$Options.CLEAR_WATER, GameSettings$Options.RANDOM_ENTITIES, GameSettings$Options.BETTER_GRASS, GameSettings$Options.BETTER_SNOW, GameSettings$Options.CUSTOM_FONTS, GameSettings$Options.CUSTOM_COLORS, GameSettings$Options.CONNECTED_TEXTURES, GameSettings$Options.NATURAL_TEXTURES, GameSettings$Options.CUSTOM_SKY, GameSettings$Options.CUSTOM_ITEMS, GameSettings$Options.CUSTOM_ENTITY_MODELS, GameSettings$Options.CUSTOM_GUIS, GameSettings$Options.EMISSIVE_TEXTURES};
   }
}
