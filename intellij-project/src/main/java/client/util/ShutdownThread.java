package client.util;

import net.minecraft.client.Minecraft;

public class ShutdownThread extends Thread {
   public static final long SHUTDOWN_DELAY_MS = 5100L;

   public void run() {
      try {
         Thread.sleep(SHUTDOWN_DELAY_MS);
      } catch (Exception var2) {
      }

      Minecraft.getMinecraft().shutdown();
   }
}
