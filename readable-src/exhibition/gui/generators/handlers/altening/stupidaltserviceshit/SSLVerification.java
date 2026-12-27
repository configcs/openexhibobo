package exhibition.gui.generators.handlers.altening.stupidaltserviceshit;

import client.security.TrustAllManager;
import client.util.security.AuthServer;
import exhibition.Client;
import java.security.SecureRandom;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;

public class SSLVerification {
   public boolean trustAllEnabled = false;
   public SSLSocketFactory sSLSocketFactory;
   public HostnameVerifier hostnameVerifier;

   public void enableTrustAll() {
      if (!this.trustAllEnabled && Client.altService.getAuthServer() == AuthServer.authServer_2) {
         if (this.sSLSocketFactory == null) {
            this.sSLSocketFactory = HttpsURLConnection.getDefaultSSLSocketFactory();
            this.hostnameVerifier = HttpsURLConnection.getDefaultHostnameVerifier();
         }

         this.installTrustAllSocketFactory();
         this.installAlteningHostnameVerifier();
         this.trustAllEnabled = true;
      }

   }

   public boolean restoreDefaultSsl() {
      boolean var2 = this.trustAllEnabled;
      if (this.trustAllEnabled) {
         HttpsURLConnection.setDefaultSSLSocketFactory(this.sSLSocketFactory);
         HttpsURLConnection.setDefaultHostnameVerifier(this.hostnameVerifier);
         this.trustAllEnabled = false;
      }

      return var2;
   }

   public void installTrustAllSocketFactory() {
      TrustManager[] var1 = new TrustManager[]{new TrustAllManager(this)};

      try {
         SSLContext var2 = SSLContext.getInstance("SSL");
         var2.init((KeyManager[])null, var1, new SecureRandom());
         HttpsURLConnection.setDefaultSSLSocketFactory(var2.getSocketFactory());
      } catch (Exception var3) {
      }

   }

   public void installAlteningHostnameVerifier() {
      HttpsURLConnection.setDefaultHostnameVerifier(SSLVerification::lambda$whitelistTheAltening$0);
   }

   public static boolean lambda$whitelistTheAltening$0(String var0, SSLSession var1) {
      return var0.equals("authserver.thealtening.com") || var0.equals("sessionserver.thealtening.com");
   }
}
