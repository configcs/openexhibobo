package client.command;

import client.misc.InventoryViewThread;
import client.util.ChatUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class InspectCommand extends Command {
   public InspectCommand(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "";
   }

   public void execute(String[] var1) {
      if (var1.length == 1) {
         String var3 = var1[0];

         for(Entity var5 : client.util.DecompilerRuntime.<Entity>asIterable(this.mc.theWorld.getLoadedEntityList())) {
            if (var5 instanceof EntityPlayer && var5.canBeCollidedWith() && var5.getName().equalsIgnoreCase(var3)) {
               (new InventoryViewThread(this, "View Thread", var5)).start();
               return;
            }
         }

         ChatUtil.sendClientMessage("§4[§cE§4]§7 §f" + var1[0] + "§c does not exist.");
      }

   }
}
