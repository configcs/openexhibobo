package client.security;

import client.gui.altmanager.MicrosoftAccount;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

public class OAuthCallbackHandler implements HttpHandler {
   public MicrosoftOAuthServer microsoftOAuthServer;
   public MicrosoftOAuthConfig microsoftOAuthConfig;

   OAuthCallbackHandler(MicrosoftOAuthServer var1, MicrosoftOAuthConfig var2) {
      this.microsoftOAuthServer = var1;
      this.microsoftOAuthConfig = var2;
   }

   public void handle(HttpExchange var1) throws IOException {
      Map var3 = this.parseQueryParams(var1.getRequestURI().getQuery());
      if (var3.containsKey("code")) {
         try {
            this.microsoftOAuthServer.microsoftLoginCallback.processMicrosoftAccount(MicrosoftAccount.computeMicrosoftAccount((String)var3.get("code"), this.microsoftOAuthConfig));
            this.sendResponse(var1, "Login Success", 200);
         } catch (Exception var5) {
            var5.printStackTrace();
            this.microsoftOAuthServer.microsoftLoginCallback.onLoginError(var5.toString());
            this.sendResponse(var1, "Error: " + String.valueOf(var5), 500);
         }
      } else {
         this.microsoftOAuthServer.microsoftLoginCallback.onLoginError("No code in the query");
         this.sendResponse(var1, "No code in the query", 500);
      }

      this.microsoftOAuthServer.stop(false);
   }

   public Map parseQueryParams(String var1) {
      HashMap var3 = new HashMap();
      if (var1 != null) {
         String[] var4 = var1.split("&");

         for(String var8 : var4) {
            int var9 = var8.indexOf("=");
            var3.put(var8.substring(0, var9), var8.substring(var9 + 1));
         }
      }

      return var3;
   }

   public void sendResponse(HttpExchange var1, String var2, int var3) throws IOException {
      byte[] var4 = var2.getBytes();
      var1.sendResponseHeaders(var3, (long)var4.length);
      OutputStream var5 = var1.getResponseBody();
      var5.write(var4);
      var5.close();
   }
}
