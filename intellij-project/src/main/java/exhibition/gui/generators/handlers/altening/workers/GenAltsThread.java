package exhibition.gui.generators.handlers.altening.workers;

import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltManager;
import client.gui.altmanager.AltStatus;
import client.management.NotificationType;
import client.misc.StringPair;
import exhibition.Client;
import exhibition.gui.altmanager.Alts;
import exhibition.gui.generators.gui.AlteningGeneratorGUI;
import exhibition.gui.generators.handlers.altening.AlteningGenHandler;
import exhibition.management.notifications.NotificationManager;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class GenAltsThread extends Thread implements Runnable {
   public boolean running;
   public AlteningGenHandler alteningGenHandler;
   public AlteningGeneratorGUI alteningGeneratorGUI;
   public int generatedCount;

   public GenAltsThread(AlteningGenHandler var1, AlteningGeneratorGUI var2) {
      this.alteningGeneratorGUI = var2;
      this.alteningGenHandler = var1;
   }

   public void run() {
      this.running = true;

      while(this.isRunning()) {
         if (this.alteningGenHandler.getAlteningAlt().isLimitReached()) {
            this.stopGenerating();
            NotificationManager.getInstance().postNotification("Alt Limit Reached!", "You have reached your daily generating limit!", 5000L, NotificationType.notificationType_2);
         }

         StringPair var2 = this.alteningGenHandler.getStringPair();
         if (var2 == null) {
            NotificationManager.getInstance().post("Generating Error", "Could not generate alt!");
         } else {
            ++this.generatedCount;
            this.alteningGeneratorGUI.setText("§7Generated §b" + this.generatedCount + " §7alts!");
            AltManager.alts.add(new AltAccount(var2.getText_2(), "password", var2.getText(), AltStatus.Unchecked, System.currentTimeMillis() + TimeUnit.HOURS.toMillis(24L)));
            NotificationManager.getInstance().post("Added Alt", "Added " + var2.getText() + " to alt manager!");

            try {
               Client.getFileManager().getAltFileForClass(Alts.class).save();
            } catch (IOException var4) {
               var4.printStackTrace();
            }
         }
      }

      this.alteningGeneratorGUI.setText("§cStopped after §b" + this.generatedCount + " §calts.");
      NotificationManager.getInstance().postNotification("Generating Stopped!", "Generating thread has stopped!", 5000L, NotificationType.notificationType);
   }

   public synchronized boolean isRunning() {
      return this.running;
   }

   public void stopGenerating() {
      this.running = false;
   }
}
