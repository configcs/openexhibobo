package net.minecraft.realms;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.status.INetHandlerStatusClient;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.network.status.server.S01PacketPong;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.ArrayUtils;

public class RealmsServerStatusPinger$1 implements INetHandlerStatusClient {
   public boolean r;
   final RealmsServerPing z;
   final NetworkManager N;
   final String j;

   RealmsServerStatusPinger$1(RealmsServerStatusPinger var1, RealmsServerPing var2, NetworkManager var3, String var4) {
      this.z = var2;
      this.N = var3;
      this.j = var4;
      this.r = false;
   }

   public void handleServerInfo(S00PacketServerInfo var1) {
      ServerStatusResponse var3 = var1.getResponse();
      if (var3.getPlayerCountData() != null) {
         this.z.nrOfPlayers = String.valueOf(var3.getPlayerCountData().J());
         if (ArrayUtils.isNotEmpty(var3.getPlayerCountData().getPlayers())) {
            StringBuilder var4 = new StringBuilder();

            for(GameProfile var8 : var3.getPlayerCountData().getPlayers()) {
               if (var4.length() > 0) {
                  var4.append("\n");
               }

               var4.append(var8.getName());
            }

            if (var3.getPlayerCountData().getPlayers().length < var3.getPlayerCountData().J()) {
               if (var4.length() > 0) {
                  var4.append("\n");
               }

               var4.append("... and ").append(var3.getPlayerCountData().J() - var3.getPlayerCountData().getPlayers().length).append(" more ...");
            }

            this.z.playerList = var4.toString();
         }
      } else {
         this.z.playerList = "";
      }

      this.N.P(new C01PacketPing(Realms.currentTimeMillis()));
      this.r = true;
   }

   public void handlePong(S01PacketPong var1) {
      this.N.closeChannel(new ChatComponentText("Finished"));
   }

   public void onDisconnect(IChatComponent var1) {
      if (!this.r) {
         RealmsServerStatusPinger.LOGGER.error("Can't ping " + this.j + ": " + var1.getUnformattedText());
      }

   }
}
