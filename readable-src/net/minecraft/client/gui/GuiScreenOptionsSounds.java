package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

public class GuiScreenOptionsSounds extends GuiScreen {
   public final GuiScreen b;
   public final GameSettings game_settings_4;
   public String I = "Options";
   public String Y;
   public static final long f = -8080114895841918977L;

   public GuiScreenOptionsSounds(GuiScreen var1, GameSettings var2) {
      this.b = var1;
      this.game_settings_4 = var2;
   }

   public void initGui() {
      int var2 = 0;
      this.I = I18n.format("options.sounds.title", new Object[0]);
      this.Y = I18n.format("options.off", new Object[0]);
      this.buttonList.add(new GuiScreenOptionsSounds$Button(this, SoundCategory.MASTER.getCategoryId(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), SoundCategory.MASTER, true));
      var2 += 2;

      for(SoundCategory var6 : SoundCategory.values()) {
         if (var6 != SoundCategory.MASTER) {
            this.buttonList.add(new GuiScreenOptionsSounds$Button(this, var6.getCategoryId(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), var6, false));
            ++var2;
         }
      }

      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168, I18n.format("gui.done", new Object[0])));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled && var1.id == 200) {
         this.mc.gameSettings.saveOptions();
         this.mc.displayGuiScreen(this.b);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.I, this.width / 2, 15, (int)f);
      super.drawScreen(var1, var2, var3);
   }

   public String getSoundVolume(SoundCategory var1) {
      float var2 = this.game_settings_4.getSoundLevel(var1);
      return var2 == 0.0F ? this.Y : (int)(var2 * 100.0F) + "%";
   }
}
