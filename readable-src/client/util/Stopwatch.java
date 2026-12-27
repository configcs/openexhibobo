package client.util;

public class Stopwatch {
   public long lastTimeNanos;
   public static final long UNSTARTED_TIME = -1L;

   public Stopwatch() {
      this.lastTimeNanos = UNSTARTED_TIME;
   }

   public boolean matches(double var1) {
      return this.getElapsedMillis() >= (double)((long)((double)1000000.0F * var1));
   }

   public double getElapsedMillis() {
      return (double)(this.getNanoTime() - this.lastTimeNanos) / (double)1000000.0F;
   }

   public void reset() {
      this.lastTimeNanos = this.getNanoTime();
   }

   public double getCurrentMillis() {
      return (double)this.getNanoTime() / (double)1000000.0F;
   }

   public long getNanoTime() {
      return System.nanoTime();
   }
}
