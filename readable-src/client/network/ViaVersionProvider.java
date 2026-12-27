package client.network;

import client.minecraft.ViaLoadingBase;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.protocol.version.BaseVersionProvider;

public class ViaVersionProvider extends BaseVersionProvider {
   public ProtocolVersion getClosestServerProtocol(UserConnection var1) throws Exception {
      return var1.isClientSide() ? ViaLoadingBase.getINSTANCE().getProtocolVersion() : super.getClosestServerProtocol(var1);
   }
}
