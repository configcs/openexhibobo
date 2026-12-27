package client.management;

import com.google.gson.annotations.SerializedName;

public class OnlineUser {
   @SerializedName("playerName")
   public String playerName;
   @SerializedName("username")
   public String username;
   @SerializedName("rank")
   public String rank;

   public OnlineUser(String var1, String var2, String var3) {
      this.playerName = var1;
      this.username = var2;
      this.rank = var3;
   }
}
