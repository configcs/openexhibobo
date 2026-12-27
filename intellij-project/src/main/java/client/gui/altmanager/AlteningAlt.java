package client.gui.altmanager;

import exhibition.gui.generators.handlers.altening.AlteningGenHandler;

public class AlteningAlt {
   public String username;
   public boolean hasLicense;
   public String licenseType;
   public String expires;
   public boolean limitReached;
   public static final String NONE = "None";

   public AlteningAlt(final AlteningGenHandler var1, String var2, boolean var3, String var4, String var5) {
      this.username = var2;
      this.hasLicense = var3;
      this.licenseType = var4;
      this.expires = var5;
   }

   public boolean hasValidLicense() {
      return this.hasLicense && !this.licenseType.equals("None") && !this.limitReached;
   }

   public void markLimitReached() {
      this.limitReached = true;
   }

   public boolean isLimitReached() {
      return this.limitReached;
   }
}
