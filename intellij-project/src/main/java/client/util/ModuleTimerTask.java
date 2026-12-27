package client.util;

import client.module.combat.Bypass;
import java.util.TimerTask;

public class ModuleTimerTask extends TimerTask {
   final Bypass bypass;

   public ModuleTimerTask(Bypass var1) {
      this.bypass = var1;
   }

   public void run() {
      this.bypass.flushSentinelQueue();
   }
}
