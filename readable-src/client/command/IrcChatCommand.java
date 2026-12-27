package client.command;

import client.management.OnlineUser;
import exhibition.management.IrcManager;
import exhibition.management.OnlineUsersManager;
import java.util.Objects;

public class IrcChatCommand extends Command {
   public IrcChatCommand() {
      super(new String[]{"chat", "irc"}, "Send IRC message to all online users");
   }

   public String getHow() {
      return ".chat <message> | #<message> in chat";
   }

   public void execute(String[] var1) {
      IrcManager var3 = IrcManager.getIrcManager();
      if (var1 != null && var1.length != 0) {
         if (Objects.equals(var1[0], "!status")) {
            this.sendMessage(var3.getStatus());
            if (var3.getQueuedCount() > 0) {
               this.sendMessage("§e[IRC] Pending messages: " + var3.getQueuedCount());
            }

         } else if (Objects.equals(var1[0], "!disconnect")) {
            var3.disconnect();
         } else if (Objects.equals(var1[0], "!reconnect")) {
            var3.reconnect();
         } else if (Objects.equals(var1[0], "!sync")) {
            OnlineUsersManager.getInstance().sync();
         } else if (Objects.equals(var1[0], "!list")) {
            OnlineUser[] var11;
            try {
               OnlineUsersManager.getInstance().sync();
               var11 = OnlineUsersManager.getInstance().getOnlineUsers();
            } catch (Exception var10) {
               var10.printStackTrace();
               this.sendMessage("§e[IRC] Error found, please retry");
               return;
            }

            if (var11 != null && var11.length != 0) {
               this.sendMessage("§a[IRC] Online Users (" + var11.length + "):");

               for(int var13 = 0; var13 < var11.length; ++var13) {
                  OnlineUser var6 = var11[var13];
                  if (var6 != null) {
                     String var7;
                     switch (var6.rank.toLowerCase()) {
                        case "admin":
                           var7 = "§c";
                           break;
                        case "beta":
                           var7 = "§9";
                           break;
                        case "user":
                        default:
                           var7 = "§7";
                     }

                     this.sendMessage(String.format("§f[%d] §f%s §7(%s%s§7) §8[%s%s§8]", var13 + 1, var6.playerName != null ? var6.playerName : "Unknown", var7, var6.username != null ? var6.username : "Unknown", var7, var6.rank != null ? var6.rank : "user"));
                  }
               }

            } else {
               this.sendMessage("§e[IRC] No online users found");
            }
         } else if (var3 == null) {
            this.sendMessage("§c[IRC] IRC Manager not initialized");
         } else if (!var3.isConnected()) {
            this.sendMessage("§c[IRC] Not connected. IRC will be available after login.");
         } else {
            StringBuilder var4 = new StringBuilder();

            for(int var5 = 0; var5 < var1.length; ++var5) {
               if (var1[var5] != null) {
                  var4.append(var1[var5]);
                  if (var5 < var1.length - 1) {
                     var4.append(" ");
                  }
               }
            }

            String var12 = var4.toString();
            if (var12 != null && !var12.trim().isEmpty()) {
               if (!var3.sendMessage(var12)) {
                  this.sendMessage("§c[IRC] Failed to send message");
               }

            } else {
               this.sendMessage("§cMessage cannot be empty");
            }
         }
      } else {
         this.sendMessage("§cUsage: .chat <message> §7(or type §f#message §7in chat)");
      }
   }
}
