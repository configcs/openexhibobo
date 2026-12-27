package client.util;

public class MemoryMonitor {
   public static long lastGcTime = System.currentTimeMillis();
   public static long lastGcMemory = getUsedMemory();
   public static long prevTime;
   public static long prevMemory;
   public static boolean gcDetected;
   public static int bytesPerSecond;
   public static final long BYTES_PER_MB = 1048576L;

   public static void updateStats() {
      long var0 = System.currentTimeMillis();
      long var2 = getUsedMemory();
      gcDetected = var2 < prevMemory;
      if (gcDetected) {
         long var4 = prevTime - lastGcTime;
         long var6 = prevMemory - lastGcMemory;
         double var8 = (double)var4 / (double)1000.0F;
         int var10 = (int)((double)var6 / var8);
         if (var10 > 0) {
            bytesPerSecond = var10;
         }

         lastGcTime = var0;
         lastGcMemory = var2;
      }

      prevTime = var0;
      prevMemory = var2;
   }

   public static long getUsedMemory() {
      Runtime var0 = Runtime.getRuntime();
      return var0.totalMemory() - var0.freeMemory();
   }

   public static long getTime() {
      return lastGcTime;
   }

   public static long getLastGcMemoryMb() {
      return lastGcMemory / 1048576L;
   }

   public static boolean isGcDetected() {
      return gcDetected;
   }

   public static long getMemoryRateMb() {
      return (long)bytesPerSecond / 1048576L;
   }

   static {
      prevTime = lastGcTime;
      prevMemory = lastGcMemory;
      gcDetected = false;
      bytesPerSecond = 0;
   }
}
