package exhibition.management;

import client.gui.click.ClickGuiSettings;
import client.management.Notification;
import client.management.NotificationListRenderer;
import exhibition.Client;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatOutput {
   public static ChatOutput INSTANCE = new ChatOutput();
   public List pendingMessages = new CopyOnWriteArrayList();
   public NotificationListRenderer chatPrinter = new NotificationListRenderer();

   public ChatOutput() {
      INSTANCE = this;
   }

   public static ChatOutput getInstance() {
      return INSTANCE;
   }

   public void print(String var1) {
      try {
         if (Client.INSTANCE != null && Client.getSourceConsoleGUI() != null && Client.getSourceConsoleGUI().consoleLog != null) {
            Client.getSourceConsoleGUI().consoleLog.addLog(var1);
         }
      } catch (Exception var4) {
         System.out.println("Error adding \"" + var1 + "\" to source screen.");
         var4.printStackTrace();
      }

      if ((Boolean)ClickGuiSettings.debug.getValue()) {
         System.out.println(var1);
         this.pendingMessages.add(new Notification(var1));
      }
   }

   public void flush() {
      if (!this.pendingMessages.isEmpty()) {
         this.chatPrinter.onList(this.pendingMessages);
      }
   }
}
