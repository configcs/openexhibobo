package exhibition.util;

public class Timer {
   public long lastResetTime = 0L;
   public static final long TOLERANCE_MS = 5L;

   public boolean matches(long var1) {
      return this.getCurrentTime() - this.lastResetTime >= var1;
   }

   public boolean matches_2(long var1) {
      return var1 - (this.getCurrentTime() - this.lastResetTime) <= TOLERANCE_MS;
   }

   public void reset() {
      this.lastResetTime = this.getCurrentTime();
   }

   public long getCurrentTime() {
      return System.currentTimeMillis();
   }

   public long getElapsedTime() {
      return this.getCurrentTime() - this.lastResetTime;
   }

   public void resetWithDelay(long var1) {
      this.lastResetTime = this.getCurrentTime() + var1;
   }

   public long getTimeSinceReset() {
      return System.currentTimeMillis() - this.lastResetTime;
   }

   public boolean matches_3(long var1) {
      return this.getTimeSinceReset() >= var1;
   }
}
