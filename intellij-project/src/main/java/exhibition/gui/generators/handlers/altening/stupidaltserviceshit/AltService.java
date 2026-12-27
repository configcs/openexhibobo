package exhibition.gui.generators.handlers.altening.stupidaltserviceshit;

import client.util.FieldAccessUtil;
import client.util.security.AuthServer;
import exhibition.management.notifications.NotificationManager;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;

public class AltService {
   public final FieldAccessUtil fieldAccessUtil = new FieldAccessUtil("com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication");
   public final FieldAccessUtil fieldAccessUtil_2 = new FieldAccessUtil("com.mojang.authlib.yggdrasil.YggdrasilMinecraftSessionService");
   public AuthServer authServer;
   public static int[] valueArray = new int[]{0, 0, 0};
   public static final long NOTIFICATION_DURATION_MS = 2000L;

   public void processAuthServer(AuthServer var1) throws NoSuchFieldException, IllegalAccessException {
      if (this.authServer != var1) {
         this.applyServer(var1.domain, var1.displayName);
         this.authServer = var1;
      }
   }

   public boolean toggleServer() {
      try {
         if (this.authServer == AuthServer.authServer) {
            this.processAuthServer(AuthServer.authServer_2);
         } else {
            this.processAuthServer(AuthServer.authServer);
         }

         return true;
      } catch (Exception var3) {
         return false;
      }
   }

   public void applyServer(String var1, String var2) throws NoSuchFieldException, IllegalAccessException {
      HashMap var3 = new HashMap();
      var3.put("ROUTE_AUTHENTICATE", this.computeURL("https://authserver." + var1 + ".com/authenticate"));
      var3.put("ROUTE_INVALIDATE", this.computeURL("https://authserver" + var1 + "com/invalidate"));
      var3.put("ROUTE_REFRESH", this.computeURL("https://authserver." + var1 + ".com/refresh"));
      var3.put("ROUTE_VALIDATE", this.computeURL("https://authserver." + var1 + ".com/validate"));
      var3.put("ROUTE_SIGNOUT", this.computeURL("https://authserver." + var1 + ".com/signout"));
      var3.forEach((java.lang.Object p0, java.lang.Object p1) -> this.lambda$reflectionFields$0(((java.lang.String) p0), ((java.net.URL) p1)));
      this.fieldAccessUtil.setStaticField("BASE_URL", "https://authserver." + var1 + ".com/");
      this.fieldAccessUtil_2.setStaticField("BASE_URL", "https://sessionserver." + var1 + ".com/session/minecraft/");
      this.fieldAccessUtil_2.setStaticField("JOIN_URL", this.computeURL("https://sessionserver." + var1 + ".com/session/minecraft/join"));
      this.fieldAccessUtil_2.setStaticField("CHECK_URL", this.computeURL("https://sessionserver." + var1 + ".com/session/minecraft/hasJoined"));
      this.fieldAccessUtil_2.setStaticField("WHITELISTED_DOMAINS", new String[]{".minecraft.net", ".mojang.com", ".thealtening.com"});
      NotificationManager.getInstance().postTimed("Alt Service Switched", "You are now using the " + var2 + " auth servers!", NOTIFICATION_DURATION_MS);
   }

   public URL computeURL(String var1) {
      try {
         return new URL(var1);
      } catch (MalformedURLException var3) {
         throw new Error("Couldn't create constant for " + var1, var3);
      }
   }

   public AuthServer getAuthServer() {
      if (this.authServer == null) {
         this.authServer = AuthServer.authServer;
      }

      return this.authServer;
   }

   public boolean isMojangServer() {
      return this.getAuthServer() == AuthServer.authServer;
   }

   public void lambda$reflectionFields$0(String var1, URL var2) {
      try {
         this.fieldAccessUtil.setStaticField(var1, var2);
      } catch (Exception var4) {
         var4.printStackTrace();
      }

   }

   public static void setValueArray(int[] var0) {
      valueArray = var0;
   }

   public static int[] getValueArray() {
      return valueArray;
   }
}
