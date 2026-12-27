package net.minecraft.client.audio;

import java.util.Objects;
import paulscode.sound.SoundSystemConfig;

public class SoundManager$1 implements Runnable {
   final SoundManager this$0;
   public static final String a = "Sound engine started";

   SoundManager$1(SoundManager var1) {
      this.this$0 = var1;
   }

   public void run() {
      SoundSystemConfig.setLogger(new SoundManager$1$1(this));
      SoundManager var10000 = this.this$0;
      SoundManager var10003 = this.this$0;
      Objects.requireNonNull(var10003);
      var10000.sndSystem = new SoundManager$SoundSystemStarterThread(var10003);
      this.this$0.loaded = true;
      this.this$0.sndSystem.setMasterVolume(this.this$0.options.getSoundLevel(SoundCategory.MASTER));
      SoundManager.logger.info(SoundManager.LOG_MARKER, "Sound engine started");
   }
}
