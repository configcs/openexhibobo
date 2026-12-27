package client.minecraft.optifine;

import client.minecraft.GuiOptionSlider;
import client.minecraft.OptionButton;
import client.minecraft.OptionTooltipProvider;
import client.minecraft.TooltipManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiDetailSettings extends GuiScreen {
   public final GuiScreen screen;
   public String title;
   public final GameSettings gameSettings;
   public static final GameSettings$Options[] optionsArray;
   public final TooltipManager tooltipManager = new TooltipManager(this, new OptionTooltipProvider());
   public static final long TITLE_COLOR = 2911778751991775231L;

   public GuiDetailSettings(GuiScreen var1, GameSettings var2) {
      this.screen = var1;
      this.gameSettings = var2;
   }

   public void initGui() {
      this.title = I18n.format("of.options.detailsTitle", new Object[0]);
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
         if (var1.id < 200 && var1 instanceof GuiOptionButton) {
            this.gameSettings.setOptionValue(((GuiOptionButton)var1).returnEnumOptions(), 1);
            var1.displayString = this.gameSettings.getKeyBinding(GameSettings$Options.getEnumOptions(var1.id));
         }

         if (var1.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.screen);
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
      optionsArray = new GameSettings$Options[]{GameSettings$Options.CLOUDS, GameSettings$Options.CLOUD_HEIGHT, GameSettings$Options.TREES, GameSettings$Options.RAIN, GameSettings$Options.SKY, GameSettings$Options.STARS, GameSettings$Options.SUN_MOON, GameSettings$Options.SHOW_CAPES, GameSettings$Options.FOG_FANCY, GameSettings$Options.FOG_START, GameSettings$Options.TRANSLUCENT_BLOCKS, GameSettings$Options.HELD_ITEM_TOOLTIPS, GameSettings$Options.DROPPED_ITEMS, GameSettings$Options.ENTITY_SHADOWS, GameSettings$Options.VIGNETTE, GameSettings$Options.ALTERNATE_BLOCKS, GameSettings$Options.SWAMP_COLORS, GameSettings$Options.SMOOTH_BIOMES};
   }
}
