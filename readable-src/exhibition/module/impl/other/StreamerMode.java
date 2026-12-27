package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;

public class StreamerMode extends Module {
   public String protectKey = "PROTECT";
   public String hideScoreKey = "HIDESCORE";
   public String hideTabKey = "HIDETAB";
   public String spoofSkinsKey = "SPOOFSKINS";
   public static boolean spoofSkins = false;
   public static boolean hideScoreboard = false;
   public static boolean hideTabList = false;

   public StreamerMode(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.protectKey, new Setting(this.protectKey, true, "Protects you and your friend names."));
      this.settingMap.put(this.spoofSkinsKey, new Setting(this.spoofSkinsKey, false, "Spoofs player skins to default skins."));
      this.settingMap.put(this.hideScoreKey, new Setting(this.hideScoreKey, false, "Hides the scoreboard."));
      this.settingMap.put(this.hideTabKey, new Setting(this.hideTabKey, false, "Hides tab list."));
   }

   public void onToggle() {
      hideScoreboard = false;
      hideTabList = false;
      spoofSkins = false;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var2 = (PlayerMotionEvent)var1;
            if (var2.isPre()) {
               spoofSkins = (Boolean)((Setting)this.settingMap.get(this.spoofSkinsKey)).getValue();
               hideScoreboard = (Boolean)((Setting)this.settingMap.get(this.hideScoreKey)).getValue();
               hideTabList = (Boolean)((Setting)this.settingMap.get(this.hideTabKey)).getValue();
            }
         }

      }
   }
}
