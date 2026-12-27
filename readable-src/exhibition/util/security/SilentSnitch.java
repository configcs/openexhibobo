package exhibition.util.security;

import client.module.combat.Bypass;
import exhibition.Client;

public class SilentSnitch extends Thread {
   public final String paramA;
   public final String paramB;
   public final String paramC;
   public final String paramD;

   public SilentSnitch(String var1, String var2, String var3, String var4) {
      this.paramA = var1;
      this.paramB = var2;
      this.paramC = var3;
      this.paramD = var4;
   }

   public void run() {
      String var1 = "";
      Connection var2 = (new Connection("https://api2.minesense.pub/isuck")).computeConnection("bruh " + Client.getAuthenticatedUser().getForumUsername()).computeConnection_2(new String[]{"a", this.paramA}).computeConnection_2(new String[]{"b", this.paramB}).computeConnection_2(new String[]{"c", this.paramC}).computeConnection_2(new String[]{"d", this.paramD});
      Bypass var3 = (Bypass)Client.getModuleManager().getObjectForClass(Bypass.class);
      if (var3.isEnabled()) {
         String var4 = Bypass.modeSetting.getText_2();
         var1 = var1 + "BP: " + var4;
         if (!var4.equals("Watchdog Off")) {
            var1 = var1 + " 0";
         }
      }

      if (!var1.equals("")) {
         var2.computeConnection_2(new String[]{"e", var1});
      }

      SSLConnector.getStringForConnection_2(var2);
   }
}
