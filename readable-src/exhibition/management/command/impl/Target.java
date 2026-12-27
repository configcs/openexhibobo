package exhibition.management.command.impl;

import client.command.Command;
import client.management.TargetManager;
import client.util.ChatUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public class Target extends Command {
   public final Minecraft mc = Minecraft.getMinecraft();

   public Target(String[] var1, String var2) {
      super(var1, var2);
   }

   public void execute(String[] var1) {
      if (var1 == null) {
         this.showUsage();
      } else {
         if (var1.length > 0) {
            label66: {
               String var3 = var1[0];
               if (var3.equalsIgnoreCase("clear") || var3.equalsIgnoreCase("c")) {
                  TargetManager.clear();
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 Priority list cleared!");
                  return;
               }

               if (!var3.equalsIgnoreCase("add") && !var3.equalsIgnoreCase("a")) {
                  if (!var3.equalsIgnoreCase("remove") && !var3.equalsIgnoreCase("r")) {
                     if (this.mc.theWorld.getPlayerEntityByName(var3) != null) {
                        EntityPlayer var6 = this.mc.theWorld.getPlayerEntityByName(var3);
                        if (!TargetManager.isEntityPlayer(var6)) {
                           TargetManager.processEntityPlayer(var6);
                           ChatUtil.sendClientMessage("§4[§cE§4]§7 Added §f" + var6.getName() + "§8 to the Priority list.");
                        } else {
                           TargetManager.processEntityPlayer_2(var6);
                           ChatUtil.sendClientMessage("§4[§cE§4]§7 Removed §f" + var6.getName() + "§8 from the Priority list.");
                        }

                        return;
                     }

                     ChatUtil.sendClientMessage("§4[§cE§4]§7 No entity with the name \"" + var1[0] + "\" currently exists.");
                     break label66;
                  }

                  if (var1.length == 2) {
                     String var5 = var1[1];
                     if (!TargetManager.isTargeted(var5)) {
                        TargetManager.addPlayer(var5);
                        ChatUtil.sendClientMessage("§4[§cE§4]§7 Added §f" + var5 + "§8 to the Priority list.");
                     } else {
                        TargetManager.removePlayer(var5);
                        ChatUtil.sendClientMessage("§4[§cE§4]§7 Removed §f" + var5 + "§8 from the Priority list.");
                     }
                  } else {
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 §cPlease enter a valid name.");
                  }

                  return;
               }

               if (var1.length == 2) {
                  String var4 = var1[1];
                  if (!TargetManager.isTargeted(var4)) {
                     TargetManager.addPlayer(var4);
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 Added §f" + var4 + "§8 to the Priority list.");
                  } else {
                     TargetManager.removePlayer(var4);
                     ChatUtil.sendClientMessage("§4[§cE§4]§7 Removed §f" + var4 + "§8 from the Priority list.");
                  }
               } else {
                  ChatUtil.sendClientMessage("§4[§cE§4]§7 §cPlease enter a valid name.");
               }

               return;
            }
         }

         this.showUsage();
      }
   }

   public String getHow() {
      return "Target <(a)dd/(r)emove/(c)lear> <name>";
   }
}
