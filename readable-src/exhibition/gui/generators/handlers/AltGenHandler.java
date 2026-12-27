package exhibition.gui.generators.handlers;

import client.gui.altmanager.AltGenProfile;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import exhibition.util.security.Connection;
import exhibition.util.security.SSLConnector;

public class AltGenHandler {
   public static String apiBaseUrl = "https://api.alt-gen.com/";
   public AltGenProfile altGenProfile;
   public String apiKey = null;

   public static String getText() {
      return apiBaseUrl;
   }

   public void setText_2(String var1) {
      this.apiKey = var1;
   }

   public String getText_2() {
      return this.apiKey;
   }

   public Connection computeConnection(String var1) {
      Connection var3 = new Connection(apiBaseUrl + var1);
      var3.computeConnection(new String[]{"X-Authorization", this.apiKey});
      return var3;
   }

   public boolean fetchProfile() {
      Connection var1 = this.computeConnection("user");
      SSLConnector.getStringForConnection(var1);
      if (var1.getText_3().contains("error")) {
         return false;
      } else {
         JsonObject var2 = JsonParser.parseString(var1.getText_3()).getAsJsonObject();
         this.altGenProfile = new AltGenProfile(this, var2.get("username").getAsString(), var2.get("avatar").getAsString(), var2.get("active_plan").getAsString());
         return true;
      }
   }

   public String generateAlt() {
      Connection var2 = this.computeConnection("generate");
      SSLConnector.getStringForConnection(var2);
      if (var2.getText_3().contains("error")) {
         return "Error while generating alt!";
      } else if (var2.getText_3().contains("email")) {
         JsonObject var3 = JsonParser.parseString(var2.getText_3()).getAsJsonObject();
         String var10000 = var3.get("email").getAsString();
         return var10000 + ":" + var3.get("password").getAsString();
      } else {
         return "Could not generate alt!";
      }
   }

   public AltGenProfile getAltGenProfile() {
      return this.altGenProfile;
   }
}
