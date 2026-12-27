package exhibition.module.impl.other;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.Setting;
import exhibition.Client;

public class Timer extends Module {
   public String gameSpeedKey = "GAMESPEED";

   public Timer(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.gameSpeedKey, new Setting(this.gameSpeedKey, (double)1.0F, "The value the mc timer will be set to.", 0.1, (double)0.0F, (double)2.0F));
   }

   public void onEnable() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         float var1 = this.getGameSpeed();
         this.setText(String.valueOf(var1));
         mc.timer.timerSpeed = var1 > 0.0F ? var1 : 1.0F;
      } else {
         this.toggle();
      }
   }

   public void onDisable() {
      mc.timer.timerSpeed = 1.0F;
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      float var3 = this.getGameSpeed();
      this.setText(String.valueOf(var3));
      if (var3 > 0.0F) {
         mc.timer.timerSpeed = var3;
      } else {
         mc.timer.timerSpeed = 1.0F;
      }

   }

   public float getGameSpeed() {
      return ((Number)((Setting)this.settingMap.get(this.gameSpeedKey)).getValue()).floatValue();
   }

   public static boolean isTimerFrozen() {
      if (Client.getModuleManager() == null) {
         return false;
      } else {
         Timer var0 = (Timer)((Timer)Client.getModuleManager().getObjectForClass(Timer.class)).getModule();
         return var0 != null && var0.isEnabled() && mc.thePlayer != null && mc.theWorld != null && var0.getGameSpeed() <= 0.0F;
      }
   }
}
