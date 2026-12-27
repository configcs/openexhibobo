package client.util;

public class VersionCounter {
   public final int initialValue;
   public int currentValue;

   public VersionCounter(int var1) {
      this.initialValue = var1;
      this.currentValue = var1;
   }

   public synchronized int getAndIncrement() {
      int var1 = this.currentValue++;
      return var1;
   }

   public synchronized void reset() {
      this.currentValue = this.initialValue;
   }

   public int getCurrentValue() {
      return this.currentValue;
   }
}
