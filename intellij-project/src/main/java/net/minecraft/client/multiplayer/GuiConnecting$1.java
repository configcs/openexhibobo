package net.minecraft.client.multiplayer;

import client.management.DiscordRpcManager;
import client.management.NickDetectorManager;
import client.module.misc.BanStatsAlert;
import exhibition.Client;
import exhibition.util.HypixelUtil;
import java.net.InetAddress;
import java.net.UnknownHostException;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.util.ChatComponentTranslation;

public class GuiConnecting$1 extends Thread {
   final String val$ip;
   final int val$port;
   final GuiConnecting this$0;

   GuiConnecting$1(GuiConnecting var1, String var2, String var3, int var4) {
      super(var2);
      this.this$0 = var1;
      this.val$ip = var3;
      this.val$port = var4;
   }

   public void run() {
      InetAddress var1 = null;

      try {
         if (this.this$0.cancel) {
            return;
         }

         var1 = InetAddress.getByName(this.val$ip);
         this.this$0.networkManager = NetworkManager.createNetworkManagerAndConnect(var1, this.val$port, GuiConnecting.h(this.this$0).gameSettings.isUsingNativeTransport());
         this.this$0.networkManager.setNetHandler(new NetHandlerLoginClient(this.this$0.networkManager, GuiConnecting.v(this.this$0), this.this$0.previousGuiScreen));
         this.this$0.networkManager.P(new C00Handshake(47, this.val$ip, this.val$port, EnumConnectionState.LOGIN));
         this.this$0.networkManager.P(new C00PacketLoginStart(GuiConnecting.a(this.this$0).getSession().getProfile()));
         HypixelUtil.onHypixel = false;
         Client.INSTANCE.hypixelApiKey = null;
         NickDetectorManager.INSTANCE.isResolving = false;
         BanStatsAlert var2 = (BanStatsAlert)Client.getModuleManager().getObjectForClass(BanStatsAlert.class);
         var2.cumulativeBanDelta = 0L;
         DiscordRpcManager.updatePresence("Joining Server", "");
         DiscordRpcManager.updatePresence("Joining Server", "");
      } catch (UnknownHostException var5) {
         if (this.this$0.cancel) {
            return;
         }

         GuiConnecting.logger.error("Couldn't connect to server", var5);
         GuiConnecting.e(this.this$0).displayGuiScreen(new GuiDisconnected(this.this$0.previousGuiScreen, "connect.failed", new ChatComponentTranslation("disconnect.genericReason", new Object[]{"Unknown host"})));
      } catch (Exception var6) {
         if (this.this$0.cancel) {
            return;
         }

         GuiConnecting.logger.error("Couldn't connect to server", var6);
         String var3 = var6.toString();
         if (var1 != null) {
            String var10000 = var1.toString();
            String var4 = var10000 + ":" + this.val$port;
            var3 = var3.replaceAll(var4, "");
         }

         GuiConnecting.p(this.this$0).displayGuiScreen(new GuiDisconnected(this.this$0.previousGuiScreen, "connect.failed", new ChatComponentTranslation("disconnect.genericReason", new Object[]{var3})));
      }

      Client.sessionTicks = -1L;
      Client.sessionStartTime = -1L;
   }
}
