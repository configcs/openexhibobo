package client.management;

public final class AccountData {
   public final String accessToken;
   public final String refreshToken;
   public final String uuid;
   public final String name;

   public AccountData(String var1, String var2, String var3, String var4) {
      this.accessToken = var1;
      this.refreshToken = var2;
      this.uuid = var3;
      this.name = var4;
   }

   public String getText() {
      return this.accessToken;
   }

   public String getText_2() {
      return this.refreshToken;
   }

   public String getText_3() {
      return this.uuid;
   }

   public String getText_4() {
      return this.name;
   }
}
