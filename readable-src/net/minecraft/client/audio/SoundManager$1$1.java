package net.minecraft.client.audio;

import paulscode.sound.SoundSystemLogger;

public class SoundManager$1$1 extends SoundSystemLogger {
   public static final String a = "Error in class '";

   SoundManager$1$1(SoundManager$1 var1) {
   }

   public void message(String var1, int var2) {
      if (!var1.isEmpty()) {
         SoundManager.logger.info(var1);
      }

   }

   public void importantMessage(String var1, int var2) {
      if (!var1.isEmpty()) {
         SoundManager.logger.warn(var1);
      }

   }

   public void errorMessage(String var1, String var2, int var3) {
      if (!var2.isEmpty()) {
         SoundManager.logger.error("Error in class '" + var1 + "'");
         SoundManager.logger.error(var2);
      }

   }
}
