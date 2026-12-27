package net.minecraft.client.gui.stream;

import java.io.IOException;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

public class GuiIngestServers extends GuiScreen {
   public final GuiScreen t;
   public String T;
   public GuiIngestServers$ServerList Q;
   public static final long c = -7379396238539489281L;

   public GuiIngestServers(GuiScreen var1) {
      this.t = var1;
   }

   public void initGui() {
      this.T = I18n.format("options.stream.ingest.title", new Object[0]);
      this.Q = new GuiIngestServers$ServerList(this, this.mc);
      if (!this.mc.getTwitchStream().isIngestTestRunning()) {
         this.mc.getTwitchStream().startIngestTest();
      }

      this.buttonList.add(new GuiButton(1, this.width / 2 - 155, this.height - 24 - 6, 150, 20, I18n.format("gui.done", new Object[0])));
      this.buttonList.add(new GuiButton(2, this.width / 2 + 5, this.height - 24 - 6, 150, 20, I18n.format("options.stream.ingest.reset", new Object[0])));
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.Q.handleMouseInput();
   }

   public void onGuiClosed() {
      if (this.mc.getTwitchStream().isIngestTestRunning()) {
         this.mc.getTwitchStream().getIngestServerTester().cancel();
      }

   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 1) {
            this.mc.displayGuiScreen(this.t);
         } else {
            this.mc.gameSettings.streamPreferredServer = "";
            this.mc.gameSettings.saveOptions();
         }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.Q.drawScreen(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, this.T, this.width / 2, 20, (int)c);
      super.drawScreen(var1, var2, var3);
   }

   static FontRenderer r(GuiIngestServers var0) {
      return var0.fontRendererObj;
   }

   static FontRenderer m(GuiIngestServers var0) {
      return var0.fontRendererObj;
   }

   static FontRenderer C(GuiIngestServers var0) {
      return var0.fontRendererObj;
   }

   static FontRenderer T(GuiIngestServers var0) {
      return var0.fontRendererObj;
   }

   static FontRenderer X(GuiIngestServers var0) {
      return var0.fontRendererObj;
   }

   static FontRenderer F(GuiIngestServers var0) {
      return var0.fontRendererObj;
   }

   static FontRenderer N(GuiIngestServers var0) {
      return var0.fontRendererObj;
   }

   static FontRenderer D(GuiIngestServers var0) {
      return var0.fontRendererObj;
   }
}
