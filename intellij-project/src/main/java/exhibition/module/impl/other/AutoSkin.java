package exhibition.module.impl.other;

import client.event.Event;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;

public class AutoSkin extends Module {
   public Setting url = new Setting("URL", "https://texture.namemc.com/b5/08/b5088f0081a9a966.png", "Must be a direct image URL to the skin png.");
   public Setting slim = new Setting("SLIM", false, "If the skin type is slim or not.");

   public AutoSkin(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.url);
      this.isSetting(this.slim);
   }

   public void onEvent(Event var1) {
   }
}
