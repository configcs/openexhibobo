package client.util.security;

public class AuthServer {
   public static AuthServer authServer = new AuthServer("mojang", "Mojang");
   public static AuthServer authServer_2 = new AuthServer("thealtening", "TheAltening");
   public String domain;
   public String displayName;

   AuthServer(String var1, String var2) {
      this.domain = var1;
      this.displayName = var2;
   }

   public String getText_2() {
      return this.displayName;
   }
}
