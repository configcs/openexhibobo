package client.network.via;

import client.minecraft.ViaLoadingBase;
import com.viaversion.viabackwards.api.ViaBackwardsPlatform;
import java.io.File;
import java.util.logging.Logger;

public class ViaBackwardsPlatformImpl implements ViaBackwardsPlatform {
   public final File file;
   public static final String CONFIG_FILE_NAME = "viabackwards.yml";

   public ViaBackwardsPlatformImpl(File var1) {
      this.init(new File(this.file = var1, "viabackwards.yml"));
   }

   public Logger getLogger() {
      return ViaLoadingBase.LOGGER;
   }

   public boolean isOutdated() {
      return false;
   }

   public void disable() {
   }

   public File getDataFolder() {
      return this.file;
   }
}
