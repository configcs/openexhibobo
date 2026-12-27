package client.minecraft;

import net.minecraft.src.Config;

public class OpenGlErrorSuppressor {
   public static boolean isEnabled = false;
   public static long windowStartTime = -1L;
   public static int errorCount = 0;
   public static int suppressedCount = 0;
   public static boolean isSuppressing = false;
   public static boolean allowNextError = false;
   public static final long WINDOW_MS = 3000L;
   public static final int MAX_ERRORS = 10;
   public static final Long[] longValArray = new Long[]{null, 3000L, -1L};

   public static void updateSuppressionWindow() {
      isEnabled = true;
      if (windowStartTime < 0L) {
         windowStartTime = System.currentTimeMillis();
      }

      if (System.currentTimeMillis() > windowStartTime + 3000L) {
         if (suppressedCount > 0) {
            Config.error("Suppressed " + errorCount + " OpenGL errors");
         }

         isSuppressing = errorCount > 10;
         windowStartTime = System.currentTimeMillis();
         errorCount = 0;
         suppressedCount = 0;
         allowNextError = true;
      }

   }

   public static boolean matches(int var0) {
      if (!isEnabled) {
         return true;
      } else {
         ++errorCount;
         if (allowNextError) {
            allowNextError = false;
            return true;
         } else {
            if (isSuppressing) {
               ++suppressedCount;
            }

            return !isSuppressing;
         }
      }
   }
}
