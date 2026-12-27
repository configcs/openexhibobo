package client.minecraft;

import client.network.ViaVersionProvider;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.platform.ViaPlatformLoader;
import com.viaversion.viaversion.api.platform.providers.ViaProviders;
import com.viaversion.viaversion.api.protocol.version.VersionProvider;

public class ViaMCPPlatformLoader implements ViaPlatformLoader {
   public void load() {
      ViaProviders var2 = Via.getManager().getProviders();
      var2.use(VersionProvider.class, new ViaVersionProvider());
      if (ViaLoadingBase.getINSTANCE().getConsumer() != null) {
         ViaLoadingBase.getINSTANCE().getConsumer().accept(var2);
      }

   }

   public void unload() {
   }
}
