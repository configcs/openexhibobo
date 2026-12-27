package client.network.via;

import com.viaversion.viaversion.api.command.ViaCommandSender;
import com.viaversion.viaversion.api.connection.UserConnection;
import java.util.UUID;

public class MinecraftCommandSender implements ViaCommandSender {
   public final UserConnection userConnection;

   public MinecraftCommandSender(UserConnection var1) {
      this.userConnection = var1;
   }

   public boolean hasPermission(String var1) {
      return false;
   }

   public void sendMessage(String var1) {
   }

   public UUID getUUID() {
      return this.userConnection.getProtocolInfo().getUuid();
   }

   public String getName() {
      return this.userConnection.getProtocolInfo().getUsername();
   }
}
