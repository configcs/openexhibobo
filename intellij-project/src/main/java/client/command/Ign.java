package client.command;

import exhibition.management.notifications.NotificationManager;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;

public class Ign extends Command {
   public Ign(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "how";
   }

   public void execute(String[] var1) {
      if (this.mc.thePlayer != null) {
         Toolkit var2 = Toolkit.getDefaultToolkit();
         Clipboard var3 = var2.getSystemClipboard();
         StringSelection var4 = new StringSelection(this.mc.session.N());
         var3.setContents(var4, (ClipboardOwner)null);
         NotificationManager.getInstance().post("IGN", "in-game-name has been copy to your clipboard!");
      }

   }
}
