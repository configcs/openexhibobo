package client.minecraft.optifine;

import client.minecraft.GuiOptionSlider;
import client.minecraft.OptionButton;
import client.util.LanguageFileLoader;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;

public class GuiAnimationSettings extends GuiScreen {
   public final GuiScreen screen;
   public String title;
   public final GameSettings gameSettings;
   public static final GameSettings$Options[] optionsArray;
   public static final long TITLE_COLOR = -5303494203416772609L;

   public GuiAnimationSettings(GuiScreen var1, GameSettings var2) {
      this.screen = var1;
      this.gameSettings = var2;
   }

   public void initGui() {
      this.title = I18n.format("of.options.animationsTitle", new Object[0]);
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

      this.buttonList.add(new GuiButton(210, this.width / 2 - 155, this.height / 6 + 168 + 11, 70, 20, LanguageFileLoader.translate("of.options.animation.allOn")));
      this.buttonList.add(new GuiButton(211, this.width / 2 - 155 + 80, this.height / 6 + 168 + 11, 70, 20, LanguageFileLoader.translate("of.options.animation.allOff")));
      this.buttonList.add(new GuiOptionButton(200, this.width / 2 + 5, this.height / 6 + 168 + 11, I18n.format("gui.done", new Object[0])));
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
            this.mc.gameSettings.setAllAnimations(true);
         }

         if (var1.id == 211) {
            this.mc.gameSettings.setAllAnimations(false);
         }

         ScaledResolution var2 = new ScaledResolution(this.mc);
         this.setWorldAndResolution(this.mc, var2.getScaledWidth(), var2.getScaledHeight());
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.title, this.width / 2, 15, (int)TITLE_COLOR);
      super.drawScreen(var1, var2, var3);
   }

   static {
      optionsArray = new GameSettings$Options[]{GameSettings$Options.ANIMATED_WATER, GameSettings$Options.ANIMATED_LAVA, GameSettings$Options.ANIMATED_FIRE, GameSettings$Options.ANIMATED_PORTAL, GameSettings$Options.ANIMATED_REDSTONE, GameSettings$Options.ANIMATED_EXPLOSION, GameSettings$Options.ANIMATED_FLAME, GameSettings$Options.ANIMATED_SMOKE, GameSettings$Options.VOID_PARTICLES, GameSettings$Options.WATER_PARTICLES, GameSettings$Options.RAIN_SPLASH, GameSettings$Options.PORTAL_PARTICLES, GameSettings$Options.POTION_PARTICLES, GameSettings$Options.DRIPPING_WATER_LAVA, GameSettings$Options.ANIMATED_TERRAIN, GameSettings$Options.ANIMATED_TEXTURES, GameSettings$Options.FIREWORK_PARTICLES, GameSettings$Options.PARTICLES};
   }
}
