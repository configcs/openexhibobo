package exhibition.management.command.impl;

import client.command.Command;
import client.management.NickDetectorManager;
import client.util.ChatUtil;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ChatComponentText;

public class Nicks extends Command {
   public Nicks(String[] var1, String var2) {
      super(var1, var2);
   }

   public String getHow() {
      return "nicks [list] (shows resolved nicks)";
   }

   public void execute(String[] var1) {
      if (var1 != null && var1.length > 0 && var1[0].equalsIgnoreCase("list")) {
         this.sendMessage("§aResolved Nicks §7[§e" + NickDetectorManager.INSTANCE.hashMap_2.size() + "§7]");

         for(Map.Entry var11 : client.util.DecompilerRuntime.<Map.Entry>asIterable(NickDetectorManager.INSTANCE.hashMap_2.entrySet())) {
            String var13 = (String)var11.getKey();
            ChatUtil.sendClientMessage("§7- §e" + var13 + " §7=> §d" + (String)var11.getValue());
         }

      } else {
         NetHandlerPlayClient var3 = this.mc.thePlayer.sendQueue;
         ArrayList var4 = new ArrayList();

         for(NetworkPlayerInfo var6 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(GuiPlayerTabOverlay.C.sortedCopy(var3.getPlayerInfoMap()))) {
            if (var6.getGameProfile() != null && !var6.getGameProfile().equals(this.mc.thePlayer.getGameProfile())) {
               ChatComponentText var7 = new ChatComponentText(ScorePlayerTeam.formatPlayerName(var6.getPlayerTeam(), var6.getGameProfile().getName()));
               String var8 = var7.getFormattedText();
               String var9 = var6.getGameProfile().getName();
               if (!var8.equals("§r" + var9) && !var8.equals(var9) && !var8.equals("§r" + var9 + "§r") && !var8.equals(var9 + "§r") && NickDetectorManager.INSTANCE.isNickname(var9)) {
                  var4.add(var6);
               }
            }
         }

         if (var4.size() < 1) {
            this.sendMessage("No nicked players in your lobby.");
         } else {
            this.sendMessage("§aNicked Players in Lobby §7[§e" + var4.size() + "§7]");

            for(NetworkPlayerInfo var14 : client.util.DecompilerRuntime.<NetworkPlayerInfo>asIterable(var4)) {
               String var15 = var14.getGameProfile().getName();
               if (NickDetectorManager.INSTANCE.hashMap_2.containsKey(var15)) {
                  ChatUtil.sendClientMessage("§7- §e" + var15 + " §7=> §d" + (String)NickDetectorManager.INSTANCE.hashMap_2.get(var15));
               } else {
                  ChatUtil.sendClientMessage("§7- §e" + var15);
               }
            }

         }
      }
   }
}
