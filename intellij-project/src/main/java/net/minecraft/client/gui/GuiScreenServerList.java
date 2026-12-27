package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

public class GuiScreenServerList extends GuiScreen {
   public final GuiScreen C;
   public final ServerData T;
   public GuiTextField K;

   public GuiScreenServerList(GuiScreen var1, ServerData var2) {
      this.C = var1;
      this.T = var2;
   }

   public void updateScreen() {
      this.K.updateCursorCounter();
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 96 + 12, I18n.format("selectServer.select", new Object[0])));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.format("gui.cancel", new Object[0])));
      this.K = new GuiTextField(2, this.fontRendererObj, this.width / 2 - 100, 116, 200, 20);
      this.K.setMaxStringLength(128);
      this.K.setFocused(true);
      this.K.setText(this.mc.gameSettings.lastServer);
      ((GuiButton)this.buttonList.get(0)).enabled = this.K.getText().length() > 0 && this.K.getText().split(":").length > 0;
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
      this.mc.gameSettings.lastServer = this.K.getText();
      this.mc.gameSettings.saveOptions();
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.enabled) {
         if (var1.id == 1) {
            this.C.confirmClicked(false, 0);
         } else if (var1.id == 0) {
            this.T.serverIP = this.K.getText();
            this.C.confirmClicked(true, 0);
         }
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (this.K.textboxKeyTyped(var1, var2)) {
         ((GuiButton)this.buttonList.get(0)).enabled = this.K.getText().length() > 0 && this.K.getText().split(":").length > 0;
      } else if (var2 == 28 || var2 == 156) {
         this.actionPerformed((GuiButton)this.buttonList.get(0));
      }

   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      this.K.mouseClicked(var1, var2, var3);
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("selectServer.direct", new Object[0]), this.width / 2, 20, 16777215);
      this.Q(this.fontRendererObj, I18n.format("addServer.enterIp", new Object[0]), this.width / 2 - 100, 100, 10526880);
      this.K.drawTextBox();
      super.drawScreen(var1, var2, var3);
   }
}
