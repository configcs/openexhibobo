package client.management.notifications;

public class NotificationEntry {
   public String name;
   public String description;
   public int color;
   public long startTime;
   static final long FADE_IN_MS = 200L;
   static final long DISPLAY_MS = 5000L;
   static final long FADE_OUT_MS = 400L;
   static final long LIFETIME_MS = 5600L;

   public NotificationEntry(String var1, String var2, int var3) {
      this.name = var1;
      this.description = var2;
      this.color = var3;
      this.startTime = System.currentTimeMillis();
   }

   public float getAlpha() {
      long var1 = System.currentTimeMillis() - this.startTime;
      if (var1 >= 5600L) {
         return -1.0F;
      } else if (var1 < 200L) {
         return (float)var1 / 200.0F;
      } else {
         return var1 < 5200L ? 1.0F : 1.0F - (float)(var1 - 200L - 5000L) / 400.0F;
      }
   }

   public boolean isExpired() {
      return System.currentTimeMillis() - this.startTime >= 5600L;
   }
}
