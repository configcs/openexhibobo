package net.minecraft.client.gui.stream;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings$Options;
import net.minecraft.util.EnumChatFormatting;

public class GuiStreamOptions extends GuiScreen {
   public static final GameSettings$Options[] z;
   public static final GameSettings$Options[] g;
   public final GuiScreen parentScreen;
   public final GameSettings r;
   public String L;
   public String R;
   public int T;
   public boolean c = false;

   public GuiStreamOptions(GuiScreen var1, GameSettings var2) {
      this.parentScreen = var1;
      this.r = var2;
   }

   public void initGui() {
      int var2 = 0;
      this.L = I18n.format("options.stream.title", new Object[0]);
      this.R = I18n.format("options.stream.chat.title", new Object[0]);

      for(GameSettings$Options var6 : z) {
         if (var6.H()) {
            this.buttonList.add(new GuiOptionSlider(var6.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), var6));
         } else {
            this.buttonList.add(new GuiOptionButton(var6.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), var6, this.r.getKeyBinding(var6)));
         }

         ++var2;
      }

      if (var2 % 2 == 1) {
         ++var2;
      }

      this.T = this.height / 6 + 24 * (var2 >> 1) + 6;
      var2 += 2;

      for(GameSettings$Options var12 : g) {
         if (var12.H()) {
            this.buttonList.add(new GuiOptionSlider(var12.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), var12));
         } else {
            this.buttonList.add(new GuiOptionButton(var12.returnEnumOrdinal(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 + 24 * (var2 >> 1), var12, this.r.getKeyBinding(var12)));
         }

         ++var2;
      }

      this.buttonList.add(new GuiButton(200, this.width / 2 - 155, this.height / 6 + 168, 150, 20, I18n.format("gui.done", new Object[0])));
      GuiButton var9 = new GuiButton(201, this.width / 2 + 5, this.height / 6 + 168, 150, 20, I18n.format("options.stream.ingestSelection", new Object[0]));
      var9.enabled = this.mc.getTwitchStream().isReadyToBroadcast() && this.mc.getTwitchStream().getIngestServers().length > 0 || this.mc.getTwitchStream().isIngestTestRunning();
      this.buttonList.add(var9);
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id < 100 && var1 instanceof GuiOptionButton) {
            GameSettings$Options var3 = ((GuiOptionButton)var1).returnEnumOptions();
            this.r.setOptionValue(var3, 1);
            var1.displayString = this.r.getKeyBinding(GameSettings$Options.getEnumOptions(var1.id));
            if (this.mc.getTwitchStream().isBroadcasting() && var3 != GameSettings$Options.STREAM_CHAT_ENABLED && var3 != GameSettings$Options.STREAM_CHAT_USER_FILTER) {
               this.c = true;
            }
         } else if (var1 instanceof GuiOptionSlider) {
            if (var1.id == GameSettings$Options.STREAM_VOLUME_MIC.returnEnumOrdinal()) {
               this.mc.getTwitchStream().updateStreamVolume();
            } else if (var1.id == GameSettings$Options.STREAM_VOLUME_SYSTEM.returnEnumOrdinal()) {
               this.mc.getTwitchStream().updateStreamVolume();
            } else if (this.mc.getTwitchStream().isBroadcasting()) {
               this.c = true;
            }
         }

         if (var1.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (var1.id == 201) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(new GuiIngestServers(this));
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.L, this.width / 2, 20, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.R, this.width / 2, this.T, 16777215);
      if (this.c) {
         this.drawCenteredString(this.fontRendererObj, String.valueOf(EnumChatFormatting.RED) + I18n.format("options.stream.changes", new Object[0]), this.width / 2, 20 + this.fontRendererObj.FONT_HEIGHT, 16777215);
      }

      super.drawScreen(var1, var2, var3);
   }

   static {
      z = new GameSettings$Options[]{GameSettings$Options.STREAM_BYTES_PER_PIXEL, GameSettings$Options.STREAM_FPS, GameSettings$Options.STREAM_KBPS, GameSettings$Options.STREAM_SEND_METADATA, GameSettings$Options.STREAM_VOLUME_MIC, GameSettings$Options.STREAM_VOLUME_SYSTEM, GameSettings$Options.STREAM_MIC_TOGGLE_BEHAVIOR, GameSettings$Options.STREAM_COMPRESSION};
      g = new GameSettings$Options[]{GameSettings$Options.STREAM_CHAT_ENABLED, GameSettings$Options.STREAM_CHAT_USER_FILTER};
   }
}
