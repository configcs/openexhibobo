package client.management;

public class NotificationType {
   public static NotificationType notificationType = new NotificationType("NOTIFY");
   public static NotificationType notificationType_2 = new NotificationType("WARNING");
   public static NotificationType notificationType_3 = new NotificationType("INFO");
   public static NotificationType notificationType_4 = new NotificationType("OKAY");
   public static NotificationType notificationType_5 = new NotificationType("SPOTIFY");
   public String typeName;

   NotificationType(String var1) {
      this.typeName = var1;
   }

   public String getText() {
      return this.typeName;
   }
}
