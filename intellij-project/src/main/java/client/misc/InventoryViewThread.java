package client.misc;

import client.command.InspectCommand;
import net.minecraft.entity.Entity;

public class InventoryViewThread extends Thread {
   final Entity entity;
   final InspectCommand inspectCommand;
   public static final long DELAY_MS = 5L;

   public InventoryViewThread(InspectCommand var1, String var2, Entity var3) {
      super(var2);
      this.inspectCommand = var1;
      this.entity = var3;
   }

   public void run() {
      try {
         Thread.sleep(DELAY_MS);
      } catch (InterruptedException var2) {
         var2.printStackTrace();
      }

      this.inspectCommand.mc.addScheduledTask((Runnable)(new PlayerInfoGuiTask(this)));
   }
}
