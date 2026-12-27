package client.util;

import client.network.IPacketCondition;

public final class TimeoutCondition extends IPacketCondition {
   public final long timeoutMs;
   public final long startTimeMs;

   public TimeoutCondition(long var1) {
      this.timeoutMs = var1;
      this.startTimeMs = System.currentTimeMillis();
   }

   public boolean testCondition() {
      return System.currentTimeMillis() - this.startTimeMs >= this.timeoutMs;
   }
}
