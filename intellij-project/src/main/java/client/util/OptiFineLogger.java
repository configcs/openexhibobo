package client.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OptiFineLogger {
   public static final Logger LOGGER = LogManager.getLogger();
   public static boolean LOG_DETAIL = false;

   public static void detail(String var0) {
      if (LOG_DETAIL) {
         LOGGER.info("[OptiFine] " + var0);
      }

   }

   public static void info(String var0) {
      LOGGER.info("[OptiFine] " + var0);
   }

   public static void warn(String var0) {
      LOGGER.warn("[OptiFine] " + var0);
   }

   public static void warnWithThrowable(String var0, Throwable var1) {
      LOGGER.warn("[OptiFine] " + var0, var1);
   }

   public static void error(String var0) {
      LOGGER.error("[OptiFine] " + var0);
   }

   public static void errorWithThrowable(String var0, Throwable var1) {
      LOGGER.error("[OptiFine] " + var0, var1);
   }

   public static void logInfo(String var0) {
      info(var0);
   }

   static {
      LOG_DETAIL = System.getProperty("log.detail", "false").equals("true");
   }
}
