package exhibition.management.command.impl;

import client.command.Command;
import client.util.ChatUtil;
import net.minecraft.client.Minecraft;

public class Swap extends Command {
   public final Minecraft mc = Minecraft.getMinecraft();

   public Swap(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         if (var1.length > 0) {
            if (var1[0].equalsIgnoreCase("m") && var1.length > 1) {
               if (Integer.valueOf(var1[1]) > 0 && Integer.valueOf(var1[1]) < 10) {
                  int var5 = Integer.valueOf(var1[1]) - 1;

                  for(int var4 = 0; var4 <= var5; ++var4) {
                     this.clickSlot(var4 + 27, var4);
                  }

                  return;
               }
            } else {
               if (var1[0].toString().contains("m") && var1.length == 1) {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 That is not a valid hotbar number. (Slot 1 to set arg)");
                  return;
               }

               if (!var1[0].toString().contains("m") && Integer.valueOf(var1[0]) > 0 && Integer.valueOf(var1[0]) < 10) {
                  int var3 = Integer.valueOf(var1[0]) - 1;
                  this.clickSlot(var3 + 27, var3);
                  return;
               }
            }
         }

         this.showUsage();
      }
   }

   public String getHow() {
      return "swap <m [Multi] | hotbarslot> [Multi Only] <hotbars>";
   }

   public void clickSlot(int var1, int var2) {
      this.mc.playerController.windowClick(this.mc.thePlayer.inventoryContainer.windowId, var1, var2, 2, this.mc.thePlayer);
   }
}
