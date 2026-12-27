package exhibition.module.impl.other;

import client.event.Event;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.ModeSetting;
import client.util.Setting;

public class Animations extends Module {
   public ModeSetting modeSetting = new ModeSetting("Block Swing", "Swing", new String[]{"Swing", "Swung", "Swong", "Swonk", "Swang", "Swank", "Swack", "E", "Slide", "1.7", "1.8 (Loser)"});
   public static Setting x = new Setting("X", -0.1, "Sword blocking X.", 0.01, (double)-2.0F, (double)2.0F);
   public static Setting y = new Setting("Y", 0.15, "Sword blocking Y.", 0.01, (double)-2.0F, (double)2.0F);
   public static Setting z = new Setting("Z", 0, "Sword blocking Z.", 0.01, (double)-2.0F, (double)2.0F);
   public static Setting swingspeed = new Setting("SWINGSPEED", 1, "Sword swing speed.", 0.1, (double)0.5F, (double)3.0F);

   public Animations(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("COLOR", new Setting("COLOR", this.modeSetting, "Animation for swinging."));
      this.registerSettings(new Setting[]{x, y, z, swingspeed});
   }

   public void toggle() {
      ChatUtil.sendClientMessage("This module does not turn on.");
   }

   public void onEvent(Event var1) {
   }

   public String getModeName() {
      return this.modeSetting.getText_2();
   }
}
