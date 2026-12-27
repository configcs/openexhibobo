package exhibition.management.notifications;

import client.management.INotification;
import client.management.NotificationType;
import client.management.notifications.Notification;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.management.notifications.usernotification.NotificationRenderer;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public final class NotificationManager {
   public static NotificationManager INSTANCE = new NotificationManager();
   public List notifications = new CopyOnWriteArrayList();
   public NotificationRenderer renderer = new NotificationRenderer();

   public List getNotifications() {
      return this.notifications;
   }

   public NotificationManager() {
      INSTANCE = this;
   }

   public static NotificationManager getInstance() {
      return INSTANCE;
   }

   public void post(String var1, String var2) {
      this.postTimed(var1, var2, 2500L);
   }

   public void postTyped(String var1, String var2, NotificationType var3) {
      this.postNotification(var1, var2, 2500L, var3);
   }

   public void postTimed(String var1, String var2, long var3) {
      this.postNotification(var1, var2, var3, NotificationType.notificationType_3);
   }

   public void postNotification(String var1, String var2, long var3, NotificationType var5) {
      ChatOutput var10000 = ChatOutput.getInstance();
      String var14 = var5.getText();
      var10000.print("[" + var14 + "]: " + var1 + " §r| " + var2);
      if (!this.notifications.isEmpty()) {
         Iterator var7 = this.notifications.iterator();
         if (var7.hasNext()) {
            INotification var8 = (INotification)var7.next();
            if (var5 != NotificationType.notificationType_2 && var5 != NotificationType.notificationType_4 && var8.getText().startsWith(var1) && var8.getNotificationType().equals(var5)) {
               if (!var8.getText_2().equals(var2)) {
                  var8.setTime(System.currentTimeMillis());
                  var8.setTime_2(var3);
               }

               try {
                  if (var8.getText().length() > var1.length() && var8.getText().substring(var1.length()).startsWith(" (") && var8.getText().substring(var1.length()).endsWith(")")) {
                     String[] var9 = var8.getText().split(" \\(");
                     int var10 = Integer.parseInt(var9[1].replace(")", "")) + 1;
                     var8.setText(var9[0] + " (" + var10 + ")");
                  }

                  var8.setText(var1 + " (2)");
                  var8.setText_2(var2);
                  float var16 = Client.fontManager_4.getStringWidth(var2);
                  float var17 = Client.fontManager_3.getStringWidth(var1);
                  ScaledResolution var11 = new ScaledResolution(Minecraft.getMinecraft());
                  var8.setTargetX((int)((float)(var11.getScaledWidth() - 25) - Math.max(var17, var16)));
                  return;
               } catch (Exception var15) {
               }
            }
         }
      }

      this.notifications.add(new Notification(var1, var2, var3, var5));
   }

   public void flush() {
      if (!this.notifications.isEmpty()) {
         this.renderer.renderNotifications(this.notifications);
      }
   }
}
