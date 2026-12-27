package client.security;

import exhibition.gui.generators.handlers.altening.stupidaltserviceshit.SSLVerification;
import java.security.cert.X509Certificate;
import javax.net.ssl.X509TrustManager;

public class TrustAllManager implements X509TrustManager {
   public TrustAllManager(SSLVerification var1) {
   }

   public X509Certificate[] getAcceptedIssuers() {
      return null;
   }

   public void checkClientTrusted(X509Certificate[] var1, String var2) {
   }

   public void checkServerTrusted(X509Certificate[] var1, String var2) {
   }
}
