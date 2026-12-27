package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.util.ChatComponentText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RealmsServerStatusPinger {
   public static final Logger LOGGER = LogManager.getLogger();
   public final List connections = Collections.synchronizedList(Lists.newArrayList());

   public void pingServer(String var1, RealmsServerPing var2) throws UnknownHostException {
      if (var1 != null && !var1.startsWith("0.0.0.0") && !var1.isEmpty()) {
         RealmsServerAddress var3 = RealmsServerAddress.parseString(var1);
         NetworkManager var4 = NetworkManager.createNetworkManagerAndConnect(InetAddress.getByName(var3.getHost()), var3.getPort(), false);
         this.connections.add(var4);
         var4.setNetHandler(new RealmsServerStatusPinger$1(this, var2, var4, var1));

         try {
            var4.P(new C00Handshake(RealmsSharedConstants.NETWORK_PROTOCOL_VERSION, var3.getHost(), var3.getPort(), EnumConnectionState.STATUS));
            var4.P(new C00PacketServerQuery());
         } catch (Throwable var6) {
            LOGGER.error(var6);
         }
      }

   }

   public void tick() {
      synchronized(this.connections) {
         Iterator var3 = this.connections.iterator();

         while(var3.hasNext()) {
            NetworkManager var4 = (NetworkManager)var3.next();
            if (var4.isChannelOpen()) {
               var4.processReceivedPackets();
            } else {
               var3.remove();
               var4.checkDisconnected();
            }
         }

      }
   }

   public void removeAll() {
      synchronized(this.connections) {
         Iterator var3 = this.connections.iterator();

         while(var3.hasNext()) {
            NetworkManager var4 = (NetworkManager)var3.next();
            if (var4.isChannelOpen()) {
               var3.remove();
               var4.closeChannel(new ChatComponentText("Cancelled"));
            }
         }

      }
   }
}
