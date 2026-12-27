package client.network;

import com.viaversion.viaversion.ViaAPIBase;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import io.netty.buffer.ByteBuf;

public class ViaVersionAPI extends ViaAPIBase {
   public ProtocolVersion getPlayerProtocolVersion(UserConnection var1) {
      return var1.getProtocolInfo().protocolVersion();
   }

   public void sendRawPacket(UserConnection var1, ByteBuf var2) {
      var1.scheduleSendRawPacket(var2);
   }

   public void sendRawPacket(Object var1, ByteBuf var2) {
      this.sendRawPacket((UserConnection)var1, var2);
   }

   public ProtocolVersion getPlayerProtocolVersion(Object var1) {
      return this.getPlayerProtocolVersion((UserConnection)var1);
   }
}
