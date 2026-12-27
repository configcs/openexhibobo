package client.gui.altmanager;

import exhibition.Client;

public final class AltAccount {
   public String displayName;
   public final String username;
   public String password;
   public AltStatus altStatus;
   public long unbanTime;
   public boolean favorite;
   public AccountType accountType;

   public AltAccount(String var1, String var2) {
      this(var1, var2, AltStatus.Unchecked);
   }

   public AltAccount(String var1, String var2, AltStatus var3) {
      this(var1, var2, "", var3, -1L);
   }

   public AltAccount(String var1, String var2, String var3, AltStatus var4) {
      this(var1, var2, var3, var4, -1L);
   }

   public AltAccount(String var1, String var2, String var3, AltStatus var4, long var5) {
      this.unbanTime = -1L;
      this.favorite = false;
      this.accountType = AccountType.MOJANG;
      this.username = var1;
      this.password = var2;
      this.displayName = var3;
      this.altStatus = var4;
      this.unbanTime = var5;
      this.accountType = AccountType.MOJANG;
   }

   public AltAccount(String var1, String var2, String var3, AltStatus var4, long var5, AccountType var7) {
      this.unbanTime = -1L;
      this.favorite = false;
      this.accountType = AccountType.MOJANG;
      this.username = var1;
      this.password = var2;
      this.displayName = var3;
      this.altStatus = var4;
      this.unbanTime = var5;
      this.accountType = var7;
   }

   public String getDisplayName() {
      return this.displayName == null ? "" : this.displayName;
   }

   public AltStatus getAltStatus() {
      return this.altStatus;
   }

   public String getText_3() {
      return this.password;
   }

   public String getText_2() {
      return this.username;
   }

   public long getTime() {
      return this.unbanTime;
   }

   public void setText(String var1) {
      this.displayName = var1;
   }

   public void setAltStatus(AltStatus var1) {
      this.altStatus = var1;
   }

   public void setText_3(String var1) {
      this.password = var1;
   }

   public void setTime(long var1) {
      this.unbanTime = var1;
   }

   public boolean isTempBanExpired() {
      return this.unbanTime != -1L && this.unbanTime <= System.currentTimeMillis();
   }

   public boolean isNotBanned() {
      return this.altStatus != AltStatus.Banned && this.altStatus != AltStatus.TempBan && this.altStatus != AltStatus.NotWorking;
   }

   public boolean isCustomEmail() {
      return !this.username.contains("@alt.com");
   }

   public boolean isAltComEmail() {
      return this.username.contains("@alt.com");
   }

   public boolean isValidForAltService() {
      return !Client.altService.isMojangServer() ? this.isAltComEmail() : this.isCustomEmail();
   }

   public void setFavorite(boolean var1) {
      this.favorite = var1;
   }

   public boolean isFavorite() {
      return this.favorite;
   }

   public AccountType getAccountType() {
      return this.accountType;
   }

   public void setAccountType(AccountType var1) {
      this.accountType = var1;
   }
}
