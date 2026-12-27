package net.minecraft.server.network;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import io.netty.util.concurrent.GenericFutureListener;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.login.INetHandlerLoginServer;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.login.client.C01PacketEncryptionResponse;
import net.minecraft.network.login.server.S00PacketDisconnect;
import net.minecraft.network.login.server.S01PacketEncryptionRequest;
import net.minecraft.network.login.server.S02PacketLoginSuccess;
import net.minecraft.network.login.server.S03PacketEnableCompression;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerLoginServer implements INetHandlerLoginServer, ITickable {
   public static final AtomicInteger AUTHENTICATOR_THREAD_ID = new AtomicInteger(0);
   public static final Logger logger = LogManager.getLogger();
   public static final Random RANDOM = new Random();
   public final byte[] verifyToken = new byte[4];
   public final MinecraftServer server;
   public final NetworkManager networkManager;
   public NetHandlerLoginServer$LoginState currentLoginState;
   public int connectionTimer;
   public GameProfile loginGameProfile;
   public String serverId;
   public SecretKey secretKey;
   public EntityPlayerMP player;

   public NetHandlerLoginServer(MinecraftServer var1, NetworkManager var2) {
      this.currentLoginState = NetHandlerLoginServer$LoginState.HELLO;
      this.serverId = "";
      this.server = var1;
      this.networkManager = var2;
      RANDOM.nextBytes(this.verifyToken);
   }

   public void update() {
      if (this.currentLoginState == NetHandlerLoginServer$LoginState.READY_TO_ACCEPT) {
         this.tryAcceptPlayer();
      } else if (this.currentLoginState == NetHandlerLoginServer$LoginState.DELAY_ACCEPT) {
         EntityPlayerMP var2 = this.server.getConfigurationManager().getPlayerByUUID(this.loginGameProfile.getId());
         if (var2 == null) {
            this.currentLoginState = NetHandlerLoginServer$LoginState.READY_TO_ACCEPT;
            this.server.getConfigurationManager().d(this.networkManager, this.player);
            this.player = null;
         }
      }

      if (this.connectionTimer++ == 600) {
         this.closeConnection("Took too long to log in");
      }

   }

   public void closeConnection(String var1) {
      try {
         logger.info("Disconnecting " + this.getConnectionInfo() + ": " + var1);
         ChatComponentText var2 = new ChatComponentText(var1);
         this.networkManager.P(new S00PacketDisconnect(var2));
         this.networkManager.closeChannel(var2);
      } catch (Exception var3) {
         logger.error("Error whilst disconnecting player", var3);
      }

   }

   public void tryAcceptPlayer() {
      if (!this.loginGameProfile.isComplete()) {
         this.loginGameProfile = this.getOfflineProfile(this.loginGameProfile);
      }

      String var2 = this.server.getConfigurationManager().allowUserToConnect(this.networkManager.getRemoteAddress(), this.loginGameProfile);
      if (var2 != null) {
         this.closeConnection(var2);
      } else {
         this.currentLoginState = NetHandlerLoginServer$LoginState.ACCEPTED;
         if (this.server.getNetworkCompressionTreshold() >= 0 && !this.networkManager.isLocalChannel()) {
            this.networkManager.sendPacket(new S03PacketEnableCompression(this.server.getNetworkCompressionTreshold()), new NetHandlerLoginServer$1(this), new GenericFutureListener[0]);
         }

         this.networkManager.P(new S02PacketLoginSuccess(this.loginGameProfile));
         EntityPlayerMP var3 = this.server.getConfigurationManager().getPlayerByUUID(this.loginGameProfile.getId());
         if (var3 != null) {
            this.currentLoginState = NetHandlerLoginServer$LoginState.DELAY_ACCEPT;
            this.player = this.server.getConfigurationManager().createPlayerForUser(this.loginGameProfile);
         } else {
            this.server.getConfigurationManager().d(this.networkManager, this.server.getConfigurationManager().createPlayerForUser(this.loginGameProfile));
         }
      }

   }

   public void onDisconnect(IChatComponent var1) {
      Logger var10000 = logger;
      String var10001 = this.getConnectionInfo();
      var10000.info(var10001 + " lost connection: " + var1.getUnformattedText());
   }

   public String getConnectionInfo() {
      return this.loginGameProfile != null ? this.loginGameProfile.toString() + " (" + this.networkManager.getRemoteAddress().toString() + ")" : String.valueOf(this.networkManager.getRemoteAddress());
   }

   public void processLoginStart(C00PacketLoginStart var1) {
      Validate.validState(this.currentLoginState == NetHandlerLoginServer$LoginState.HELLO, "Unexpected hello packet", new Object[0]);
      this.loginGameProfile = var1.getProfile();
      if (this.server.isServerInOnlineMode() && !this.networkManager.isLocalChannel()) {
         this.currentLoginState = NetHandlerLoginServer$LoginState.KEY;
         this.networkManager.P(new S01PacketEncryptionRequest(this.serverId, this.server.getKeyPair().getPublic(), this.verifyToken));
      } else {
         this.currentLoginState = NetHandlerLoginServer$LoginState.READY_TO_ACCEPT;
      }

   }

   public void processEncryptionResponse(C01PacketEncryptionResponse var1) {
      Validate.validState(this.currentLoginState == NetHandlerLoginServer$LoginState.KEY, "Unexpected key packet", new Object[0]);
      PrivateKey var3 = this.server.getKeyPair().getPrivate();
      if (!Arrays.equals(this.verifyToken, var1.getVerifyToken(var3))) {
         throw new IllegalStateException("Invalid nonce!");
      } else {
         this.secretKey = var1.getSecretKey(var3);
         this.currentLoginState = NetHandlerLoginServer$LoginState.AUTHENTICATING;
         this.networkManager.enableEncryption(this.secretKey);
         (new NetHandlerLoginServer$2(this, "User Authenticator #" + AUTHENTICATOR_THREAD_ID.incrementAndGet())).start();
      }
   }

   public GameProfile getOfflineProfile(GameProfile var1) {
      UUID var2 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + var1.getName()).getBytes(Charsets.UTF_8));
      return new GameProfile(var2, var1.getName());
   }
}
