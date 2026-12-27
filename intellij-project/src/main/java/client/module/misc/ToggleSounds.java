package client.module.misc;

import client.event.Event;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.ModeSetting;
import client.util.Setting;

public class ToggleSounds extends Module {
   public ModeSetting modeSetting = new ModeSetting("Toggle Sounds", "None", new String[]{"None", "HL1", "HL2", "Sigma", "Hanabi1", "Hanabi2", "WhiteZhijun", "haa", "hachimi", "Button", "QQ"});
   public Setting sendNoti = new Setting("SEND-NOTI", false, "Send notifications when toggle on/off modules.");

   public ToggleSounds(ModuleInfo var1) {
      super(var1);
      this.isSetting(new Setting("TOGGLESOUNDS", this.modeSetting, "Play specific sounds when toggle on/off modules."));
      this.isSetting(this.sendNoti);
   }

   public Category getCategory() {
      return super.getCategory();
   }

   public void toggle() {
      ChatUtil.sendClientMessage("This module does not turn on.");
   }

   public void onEvent(Event var1) {
   }
}
