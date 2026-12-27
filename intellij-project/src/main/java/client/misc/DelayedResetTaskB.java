package client.misc;

import exhibition.gui.click.ui.Menu;

public class DelayedResetTaskB implements Runnable {
   final Menu menu;
   public static final long RESET_VALUE = 7072552208583098168L;
   public static final long RESET_DELAY_MS = 100L;

   public DelayedResetTaskB(Menu var1) {
      this.menu = var1;
   }

   public void run() {
      try {
         this.menu.settingTargetOffset = (int)RESET_VALUE;
         Thread.sleep(RESET_DELAY_MS);
      } catch (InterruptedException var2) {
      }

      this.menu.settingsOpen = false;
   }
}
