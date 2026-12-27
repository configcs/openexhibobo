package client.misc;

import exhibition.gui.click.ui.Menu;

public class DelayedResetTaskA implements Runnable {
   final Menu menu;
   public static final long RESET_VALUE = 3357014157302955862L;
   public static final long RESET_DELAY_MS = 150L;

   public DelayedResetTaskA(Menu var1) {
      this.menu = var1;
   }

   public void run() {
      try {
         this.menu.moduleTargetOffset = (int)RESET_VALUE;
         Thread.sleep(RESET_DELAY_MS);
      } catch (InterruptedException var2) {
      }

      this.menu.moduleListOpen = false;
   }
}
