package client.gui.altmanager;

import client.gui.screen.MicrosoftLoginCallback;
import client.management.NotificationType;
import exhibition.Client;
import exhibition.gui.altmanager.Alts;
import exhibition.gui.altmanager.GuiAddAlt;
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

public class MicrosoftAddAltHandler implements MicrosoftLoginCallback {
   final GuiAddAlt guiAddAlt;

   public MicrosoftAddAltHandler(GuiAddAlt var1) {
      this.guiAddAlt = var1;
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

      GuiAddAlt var10000 = this.guiAddAlt;
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      var10000.statusText = var10001 + "Waiting to login...";
   }

   public void processMicrosoftAccount(MicrosoftAccount var1) {
      String var2 = var1.getSessionData().getText();
      String var3 = var1.getSessionData().getText_2();
      String var4 = var1.getSessionData().getText_3();
      String var5 = var1.getText_4();
      AltAccount var6 = new AltAccount(var2, var5, var2, AltStatus.Working, -1L, AccountType.MICROSOFT);
      AltManager.alts.add(var6);
      GuiAddAlt.getMinecraftForGuiAddAlt(this.guiAddAlt).session = new Session(var2, var3, var4, var1.getSessionData().getText_4());
      AltManager.altAccount = var6;

      try {
         Client.getFileManager().getAltFileForClass(Alts.class).save();
      } catch (Exception var8) {
      }

      NotificationManager.getInstance().postNotification("Success", "Added and logged in to " + var2, 10000L, NotificationType.notificationType_3);
      this.guiAddAlt.microsoftOAuthServer.stop(false);
      GuiAddAlt var10000 = this.guiAddAlt;
      String var10001 = String.valueOf(EnumChatFormatting.GREEN);
      var10000.statusText = var10001 + "Added Microsoft account: " + var2;
   }

   public void onLoginError(String var1) {
      if (!Objects.equals(var1, "java.io.IOException: stream is closed")) {
         NotificationManager.getInstance().postNotification("Microsoft", "Error adding Microsoft account: " + var1, 10000L, NotificationType.notificationType_2);
         GuiAddAlt var10000 = this.guiAddAlt;
         String var10001 = String.valueOf(EnumChatFormatting.RED);
         var10000.statusText = var10001 + "Failed to add Microsoft account!";
      }

      this.guiAddAlt.microsoftOAuthServer.stop(false);
   }
}
