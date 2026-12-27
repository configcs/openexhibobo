package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import java.math.BigInteger;
import java.util.UUID;
import net.minecraft.util.CryptManager;

public class NetHandlerLoginServer$2 extends Thread {
   final NetHandlerLoginServer this$0;

   NetHandlerLoginServer$2(NetHandlerLoginServer var1, String var2) {
      super(var2);
      this.this$0 = var1;
   }

   public void run() {
      GameProfile var2 = this.this$0.loginGameProfile;

      try {
         String var3 = (new BigInteger(CryptManager.getServerIdHash(this.this$0.serverId, this.this$0.server.getKeyPair().getPublic(), this.this$0.secretKey))).toString(16);
         this.this$0.loginGameProfile = this.this$0.server.getMinecraftSessionService().hasJoinedServer(new GameProfile((UUID)null, var2.getName()), var3);
         if (this.this$0.loginGameProfile != null) {
            NetHandlerLoginServer.logger.info("UUID of player " + this.this$0.loginGameProfile.getName() + " is " + String.valueOf(this.this$0.loginGameProfile.getId()));
            this.this$0.currentLoginState = NetHandlerLoginServer$LoginState.READY_TO_ACCEPT;
         } else if (this.this$0.server.isSinglePlayer()) {
            NetHandlerLoginServer.logger.warn("Failed to verify username but will let them in anyway!");
            this.this$0.loginGameProfile = this.this$0.getOfflineProfile(var2);
            this.this$0.currentLoginState = NetHandlerLoginServer$LoginState.READY_TO_ACCEPT;
         } else {
            this.this$0.closeConnection("Failed to verify username!");
            NetHandlerLoginServer.logger.error("Username '" + this.this$0.loginGameProfile.getName() + "' tried to join with an invalid session");
         }
      } catch (AuthenticationUnavailableException var4) {
         if (this.this$0.server.isSinglePlayer()) {
            NetHandlerLoginServer.logger.warn("Authentication servers are down but will let them in anyway!");
            this.this$0.loginGameProfile = this.this$0.getOfflineProfile(var2);
            this.this$0.currentLoginState = NetHandlerLoginServer$LoginState.READY_TO_ACCEPT;
         } else {
            this.this$0.closeConnection("Authentication servers are down. Please try again later, sorry!");
            NetHandlerLoginServer.logger.error("Couldn't verify username because servers are unavailable");
         }
      }

   }
}
