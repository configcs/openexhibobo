package client.security;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;

public class MineSenseHostnameVerifier implements HostnameVerifier {
   public static final String ALLOWED_HOST = "api1.minesense.pub";

   public boolean verify(String var1, SSLSession var2) {
      return var1.equals("api1.minesense.pub");
   }
}
