package client.security;

import java.security.cert.X509Certificate;
import javax.net.ssl.X509TrustManager;

public class MutualTlsTrustAllManager implements X509TrustManager {
   public X509Certificate[] getAcceptedIssuers() {
      return new X509Certificate[0];
   }

   public void checkClientTrusted(X509Certificate[] var1, String var2) {
   }

   public void checkServerTrusted(X509Certificate[] var1, String var2) {
   }
}
