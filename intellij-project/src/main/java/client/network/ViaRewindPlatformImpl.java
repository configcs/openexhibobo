package client.network;

import client.minecraft.ViaLoadingBase;
import com.viaversion.viarewind.api.ViaRewindPlatform;
import java.io.File;
import java.util.logging.Logger;

public class ViaRewindPlatformImpl implements ViaRewindPlatform {
   public final File file;
   public static final String CONFIG_FILE_NAME = "viarewind.yml";

   public ViaRewindPlatformImpl(File var1) {
      this.init(new File(this.file = var1, "viarewind.yml"));
   }

   public Logger getLogger() {
      return ViaLoadingBase.LOGGER;
   }

   public File getDataFolder() {
      return this.file;
   }
}
