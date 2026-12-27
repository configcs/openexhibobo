package client.management;

import client.util.SmoothTransition;
import client.util.SmoothValue;

public class Notification implements client.management.notifications.INotification {
   public String message;
   public long startTime;
   public long duration;
   public int targetAlpha;
   public SmoothValue smoothValue;
   public SmoothTransition smoothTransition;
   public static final long DEFAULT_ALPHA = 296046383406776575L;
   public static final long DEFAULT_DURATION = 500L;

   public Notification(String var1) {
      this.duration = DEFAULT_DURATION;
      this.message = var1;
      this.startTime = System.currentTimeMillis();
      this.smoothValue = new SmoothValue((double)2.0F, (double)0.0F);
      this.smoothTransition = new SmoothTransition(255.0F);
      this.targetAlpha = (int)DEFAULT_ALPHA;
   }

   public long getCurrentTimeMillis() {
      return System.currentTimeMillis() - this.getTime_2();
   }

   public String getText() {
      return this.message;
   }

   public long getTime() {
      return this.startTime;
   }

   public long getTime_2() {
      return this.duration;
   }
}
