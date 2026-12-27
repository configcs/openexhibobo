package client.management;

public interface INotification {
   String getText();

   String getText_2();

   long getTime();

   long getTime_2();

   NotificationType getNotificationType();

   float getAmount();

   float getAmount_2();

   void setText(String var1);

   void setText_2(String var1);

   void setTime(long var1);

   void setTime_2(long var1);

   void setCurrentX(int var1);

   void setTargetX(int var1);

   void setTargetY(int var1);

   long getCurrentTimeMillis();

   float getAmount_3();
}
