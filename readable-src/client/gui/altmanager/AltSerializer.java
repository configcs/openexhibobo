package client.gui.altmanager;

import client.security.AuthenticationException;
import client.security.MicrosoftOAuthConfig;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AltSerializer {
   public static final AltSerializer INSTANCE = new AltSerializer();

   public AltSerializer() {
   }

   public Map serialize(AbstractAltAccount var1) {
      HashMap var2 = new HashMap();
      var1.serialize(var2);
      var2.put("type", var1 instanceof CrackedAlt ? "Offline" : "Microsoft");
      return var2;
   }

   public AbstractAltAccount getAbstractAltAccountForMap(Map var1) {
      try {
         String var2 = (String)var1.get("type");
         AbstractAltAccount var3 = var2.equalsIgnoreCase("Microsoft") ? (AbstractAltAccount)MicrosoftAccount.class.newInstance() : (AbstractAltAccount)CrackedAlt.class.newInstance();
         var3.deserialize(var1);
         return var3;
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   public AbstractAltAccount computeAbstractAltAccount(String var1, String var2) throws AuthenticationException, IOException {
      Object var3 = null;
      if (var1.startsWith("ms@")) {
         String var4 = var1.substring(3);
         var3 = var2.length() == 0 ? MicrosoftAccount.computeMicrosoftAccount(var4, MicrosoftOAuthConfig.INSTANCE) : MicrosoftAccount.computeMicrosoftAccount(var4, var2, MicrosoftOAuthConfig.INSTANCE_3);
      } else if (var2.length() == 0) {
         CrackedAlt var6;
         CrackedAlt var5 = var6 = new CrackedAlt();
         var5.setUsername(var1);
         var3 = var6;
      }

      return (AbstractAltAccount)var3;
   }
}
