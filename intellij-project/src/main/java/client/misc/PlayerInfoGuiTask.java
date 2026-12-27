package client.misc;

import exhibition.gui.screen.GuiView;
import net.minecraft.entity.player.EntityPlayer;

public class PlayerInfoGuiTask implements Runnable {
   final InventoryViewThread inventoryViewThread;

   PlayerInfoGuiTask(InventoryViewThread var1) {
      this.inventoryViewThread = var1;
   }

   public void run() {
      this.inventoryViewThread.inspectCommand.mc.displayGuiScreen(new GuiView((EntityPlayer)this.inventoryViewThread.entity));
   }
}
