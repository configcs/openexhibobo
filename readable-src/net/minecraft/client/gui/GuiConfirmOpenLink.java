package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;

public class GuiConfirmOpenLink extends GuiYesNo {
   public final String openLinkWarning;
   public final String copyLinkButtonText;
   public final String linkText;
   public boolean showSecurityWarning = true;
   public static final long n = 2038033385800060108L;

   public GuiConfirmOpenLink(GuiYesNoCallback var1, String var2, int var3, boolean var4) {
      super(var1, I18n.format(var4 ? "chat.link.confirmTrusted" : "chat.link.confirm", new Object[0]), var2, var3);
      this.confirmButtonText = I18n.format(var4 ? "chat.link.open" : "gui.yes", new Object[0]);
      this.cancelButtonText = I18n.format(var4 ? "gui.cancel" : "gui.no", new Object[0]);
      this.copyLinkButtonText = I18n.format("chat.copy", new Object[0]);
      this.openLinkWarning = I18n.format("chat.link.warning", new Object[0]);
      this.linkText = var2;
   }

   public void initGui() {
      super.initGui();
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 50 - 105, this.height / 6 + 96, 100, 20, this.confirmButtonText));
      this.buttonList.add(new GuiButton(2, this.width / 2 - 50, this.height / 6 + 96, 100, 20, this.copyLinkButtonText));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 50 + 105, this.height / 6 + 96, 100, 20, this.cancelButtonText));
   }

   public void actionPerformed(GuiButton var1) throws IOException {
      if (var1.id == 2) {
         this.copyLinkToClipboard();
      }

      this.parentScreen.confirmClicked(var1.id == 0, this.parentButtonClickedId);
   }

   public void copyLinkToClipboard() {
      setClipboardString(this.linkText);
   }

   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      if (this.showSecurityWarning) {
         this.drawCenteredString(this.fontRendererObj, this.openLinkWarning, this.width / 2, 110, (int)n);
      }

   }

   public void disableSecurityWarning() {
      this.showSecurityWarning = false;
   }
}
