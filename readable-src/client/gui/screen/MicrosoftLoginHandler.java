package client.gui.screen;

import client.gui.altmanager.MicrosoftAccount;
import client.management.NotificationType;
import exhibition.gui.altmanager.GuiAltLogin;
import exhibition.management.notifications.NotificationManager;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Session;

public class MicrosoftLoginHandler implements MicrosoftLoginCallback {
   final GuiAltLogin guiAltLogin;

   public MicrosoftLoginHandler(GuiAltLogin var1) {
      this.guiAltLogin = var1;
   }

   public void openLoginUrl(String var1) throws IOException, URISyntaxException {
      Toolkit var2 = Toolkit.getDefaultToolkit();
      Clipboard var3 = var2.getSystemClipboard();
      StringSelection var4 = new StringSelection(var1);

      try {
         URI var5 = new URI(var1);
         Desktop.getDesktop().browse(var5);
         NotificationManager.getInstance().postNotification("Microsoft", "Open a browser , Waiting to logging...", 10000L, NotificationType.notificationType_3);
      } catch (Exception var6) {
         var6.printStackTrace();
         var3.setContents(var4, (ClipboardOwner)null);
         NotificationManager.getInstance().postNotification("Microsoft", "Open Failed , Login URL copy to your clipboard!", 10000L, NotificationType.notificationType_3);
      }

      GuiAltLogin var10000 = this.guiAltLogin;
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      var10000.statusText = var10001 + "Waiting to login...";
   }

   public void processMicrosoftAccount(MicrosoftAccount var1) {
      NotificationManager.getInstance().postNotification("Success", "Logged in to " + var1.getSessionData().getText(), 10000L, NotificationType.notificationType_3);
      GuiAltLogin.getMinecraftForGuiAltLogin(this.guiAltLogin).session = new Session(var1.getSessionData().getText(), var1.getSessionData().getText_2(), var1.getSessionData().getText_3(), var1.getSessionData().getText_4());
      this.guiAltLogin.microsoftOAuthServer.stop(false);
      GuiAltLogin var10000 = this.guiAltLogin;
      String var10001 = String.valueOf(EnumChatFormatting.GREEN);
      var10000.statusText = var10001 + "Logged in to " + var1.getSessionData().getText() + "!";
   }

   public void onLoginError(String var1) {
      if (!Objects.equals(var1, "java.io.IOException: stream is closed")) {
         NotificationManager.getInstance().postNotification("Microsoft", "Error adding Microsoft account: " + var1, 10000L, NotificationType.notificationType_2);
      }

      this.guiAltLogin.microsoftOAuthServer.stop(false);
   }
}
