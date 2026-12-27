package net.minecraft.server.network;

import net.minecraft.network.NetworkManager;
import net.minecraft.network.status.INetHandlerStatusServer;
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.network.status.server.S01PacketPong;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public class NetHandlerStatusServer implements INetHandlerStatusServer {
   public static final IChatComponent EXIT_MESSAGE;
   public final MinecraftServer server;
   public final NetworkManager networkManager;
   public boolean handled;

   public NetHandlerStatusServer(MinecraftServer var1, NetworkManager var2) {
      this.server = var1;
      this.networkManager = var2;
   }

   public void onDisconnect(IChatComponent var1) {
   }

   public void processServerQuery(C00PacketServerQuery var1) {
      if (this.handled) {
         this.networkManager.closeChannel(EXIT_MESSAGE);
      } else {
         this.handled = true;
         this.networkManager.P(new S00PacketServerInfo(this.server.getServerStatusResponse()));
      }

   }

   public void processPing(C01PacketPing var1) {
      this.networkManager.P(new S01PacketPong(var1.getClientTime()));
      this.networkManager.closeChannel(EXIT_MESSAGE);
   }

   static {
      String var0 = "Status request has been handled.";
      EXIT_MESSAGE = new ChatComponentText(var0);
   }
}
