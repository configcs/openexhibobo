package net.minecraft.realms;

import java.net.InetAddress;
import java.net.UnknownHostException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.util.ChatComponentTranslation;

public class RealmsConnect$1 extends Thread {
   final String val$p_connect_1_;
   final int val$p_connect_2_;
   final RealmsConnect this$0;

   RealmsConnect$1(RealmsConnect var1, String var2, String var3, int var4) {
      super(var2);
      this.this$0 = var1;
      this.val$p_connect_1_ = var3;
      this.val$p_connect_2_ = var4;
   }

   public void run() {
      InetAddress var1 = null;

      try {
         var1 = InetAddress.getByName(this.val$p_connect_1_);
         if (this.this$0.aborted) {
            return;
         }

         this.this$0.connection = NetworkManager.createNetworkManagerAndConnect(var1, this.val$p_connect_2_, Minecraft.getMinecraft().gameSettings.isUsingNativeTransport());
         if (this.this$0.aborted) {
            return;
         }

         this.this$0.connection.setNetHandler(new NetHandlerLoginClient(this.this$0.connection, Minecraft.getMinecraft(), this.this$0.onlineScreen.getProxy()));
         if (this.this$0.aborted) {
            return;
         }

         this.this$0.connection.P(new C00Handshake(47, this.val$p_connect_1_, this.val$p_connect_2_, EnumConnectionState.LOGIN));
         if (this.this$0.aborted) {
            return;
         }

         this.this$0.connection.P(new C00PacketLoginStart(Minecraft.getMinecraft().getSession().getProfile()));
      } catch (UnknownHostException var5) {
         Realms.clearResourcePack();
         if (this.this$0.aborted) {
            return;
         }

         RealmsConnect.LOGGER.error("Couldn't connect to world", var5);
         Minecraft.getMinecraft().getResourcePackRepository().clearResourcePack();
         Realms.setScreen(new DisconnectedRealmsScreen(this.this$0.onlineScreen, "connect.failed", new ChatComponentTranslation("disconnect.genericReason", new Object[]{"Unknown host '" + this.val$p_connect_1_ + "'"})));
      } catch (Exception var6) {
         Realms.clearResourcePack();
         if (this.this$0.aborted) {
            return;
         }

         RealmsConnect.LOGGER.error("Couldn't connect to world", var6);
         String var3 = var6.toString();
         if (var1 != null) {
            String var10000 = var1.toString();
            String var4 = var10000 + ":" + this.val$p_connect_2_;
            var3 = var3.replaceAll(var4, "");
         }

         Realms.setScreen(new DisconnectedRealmsScreen(this.this$0.onlineScreen, "connect.failed", new ChatComponentTranslation("disconnect.genericReason", new Object[]{var3})));
      }

   }
}
