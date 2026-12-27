package client.gui.altmanager;

public enum AccountType {
   MOJANG("Mojang"),
   MICROSOFT("Microsoft"),
   ACCESS_TOKEN("AccessToken"),
   REFRESH_TOKEN("RefreshToken"),
   CRACKED("Cracked");

   public final String displayName;
   public static final AccountType[] accountTypeArray = getAccountTypeArray();

   AccountType(String arg2) {
      this.displayName = arg2;
   }

   public String getText() {
      return this.displayName;
   }

   public static AccountType[] getAccountTypeArray() {
      return new AccountType[]{MOJANG, MICROSOFT, ACCESS_TOKEN, REFRESH_TOKEN, CRACKED};
   }
}
