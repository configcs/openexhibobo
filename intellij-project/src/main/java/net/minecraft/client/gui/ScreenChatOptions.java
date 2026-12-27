package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;

public class ScreenChatOptions extends GuiScreen {
   public static final GameSettings$Options[] T;
   public final GuiScreen parentScreen;
   public final GameSettings game_settings;
   public String I;
   public static final long c = 1453902431791349759L;

   public ScreenChatOptions(GuiScreen var1, GameSettings var2) {
      this.parentScreen = var1;
      this.game_settings = var2;
   }

   public void initGui() {
      int var2 = 0;
      this.I = I18n.format("options.chat.title", new Object[0]);

      for(GameSettings$Options var6 : T) {
         if (var6.H()) {
            this.buttonList.add(new GuiOptionSlider(var6.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), var6));
         } else {
            this.buttonList.add(new GuiOptionButton(var6.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), var6, this.game_settings.getKeyBinding(var6)));
         }

         ++var2;
      }

      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 120, I18n.format("gui.done", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id < 100 && var1 instanceof GuiOptionButton) {
            this.game_settings.setOptionValue(((GuiOptionButton)var1).returnEnumOptions(), 1);
            var1.displayString = this.game_settings.getKeyBinding(GameSettings$Options.getEnumOptions(var1.id));
         }

         if (var1.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentScreen);
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.I, this.width / 2, 20, (int)c);
      super.drawScreen(var1, var2, var3);
   }

   static {
      T = new GameSettings$Options[]{GameSettings$Options.CHAT_VISIBILITY, GameSettings$Options.CHAT_COLOR, GameSettings$Options.CHAT_LINKS, GameSettings$Options.CHAT_OPACITY, GameSettings$Options.CHAT_LINKS_PROMPT, GameSettings$Options.CHAT_SCALE, GameSettings$Options.CHAT_HEIGHT_FOCUSED, GameSettings$Options.CHAT_HEIGHT_UNFOCUSED, GameSettings$Options.CHAT_WIDTH, GameSettings$Options.REDUCED_DEBUG_INFO};
   }
}
