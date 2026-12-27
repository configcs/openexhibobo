package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import client.util.Setting;
import org.apache.commons.lang3.RandomStringUtils;

public class AutoSay extends Module {
   exhibition.util.Timer timer = new exhibition.util.Timer();
   public String messageKey = "SAY";
   public String delayKey = "DELAY";

   public AutoSay(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.messageKey, new Setting(this.messageKey, "/warp", "Message to send."));
      this.settingMap.put(this.delayKey, new Setting(this.delayKey, 500, "MS delay between messages.", (double)100.0F, (double)100.0F, (double)20000.0F));
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      String var2 = (String)((Setting)this.settingMap.get(this.messageKey)).getValue();
      if (this.timer.matches(((Number)((Setting)this.settingMap.get(this.delayKey)).getValue()).longValue())) {
         ChatUtil.sendChatPacket(var2 + (var2.startsWith("/") ? "" : " " + RandomStringUtils.randomAlphabetic(5)));
         this.timer.reset();
      }

   }
}
