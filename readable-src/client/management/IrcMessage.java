package client.management;

public class IrcMessage {
   public final String message;
   public final String playerName;
   public final long timestamp;

   public IrcMessage(String var1, String var2) {
      this.message = var1;
      this.playerName = var2;
      this.timestamp = System.currentTimeMillis();
   }
}
