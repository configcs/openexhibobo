package client.util;

import client.minecraft.IReflector;
import client.minecraft.Reflector;

public class OptiFineLogTask implements IReflector {
   final String message;
   public static final String PREFIX = "[OptiFine] ";

   public OptiFineLogTask(String var1) {
      this.message = var1;
   }

   public void initialize() {
      Reflector.LOGGER.info("[OptiFine] " + this.message);
   }
}
