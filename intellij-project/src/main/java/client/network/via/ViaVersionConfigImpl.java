package client.network.via;

import com.viaversion.viaversion.configuration.AbstractViaConfig;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ViaVersionConfigImpl extends AbstractViaConfig {
   public static final List UNSUPPORTED_OPTIONS = Arrays.asList("anti-xray-patch", "quick-move-action-fix", "nms-player-ticking", "velocity-ping-interval", "velocity-ping-save", "velocity-servers", "blockconnection-method", "change-1_9-hitbox", "change-1_14-hitbox", "show-shield-when-sword-in-hand", "left-handed-handling");

   public ViaVersionConfigImpl(File var1, Logger var2) {
      super(var1, var2);
      this.reload();
   }

   public void handleConfig(Map var1) {
   }

   public List getUnsupportedOptions() {
      return UNSUPPORTED_OPTIONS;
   }
}
