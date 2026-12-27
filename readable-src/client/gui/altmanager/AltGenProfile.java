package client.gui.altmanager;

import exhibition.gui.generators.handlers.AltGenHandler;

public class AltGenProfile {
   public String username;
   public String avatar;
   public String activePlan;
   public boolean premium;

   public AltGenProfile(final AltGenHandler var1, String var2, String var3, String var4) {
      this.username = var2;
      this.avatar = var3;
      this.activePlan = var4;
   }

   public String getText() {
      return this.username;
   }

   public String getText_2() {
      return this.avatar;
   }

   public String getText_3() {
      return this.activePlan;
   }

   public boolean isPremium() {
      return this.premium;
   }

   public void setPremium(boolean var1) {
      this.premium = var1;
   }
}
