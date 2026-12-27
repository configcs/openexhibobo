package client.util;

public class LockCounter {
   public int lockCount;
   public static final String LOCK_COUNT_PREFIX = "lockCount: ";

   public boolean acquire() {
      ++this.lockCount;
      return this.lockCount == 1;
   }

   public boolean release() {
      if (this.lockCount <= 0) {
         return false;
      } else {
         --this.lockCount;
         return this.lockCount == 0;
      }
   }

   public boolean isLocked() {
      return this.lockCount > 0;
   }

   public int getLockCount() {
      return this.lockCount;
   }

   public String toString() {
      return "lockCount: " + this.lockCount;
   }
}
