package exhibition.util.security.mtls;

import client.security.CloudflareCertificate;
import client.security.MineSenseHostnameVerifier;
import client.security.MutualTlsTrustAllManager;
import client.security.PublicKeyProvider;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Collection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;

public class CFKeyManagerFactory {
   public static KeyManagerFactory keyManagerFactory;

   public static KeyManagerFactory getKeyManagerFactory() {
      if (keyManagerFactory == null) {
         try {
            String var0 = CloudflareCertificate.getCertificatePem();
            String var1 = PublicKeyProvider.getPrivateKeyPem();
            var1 = var1.replace("-----BEGIN PRIVATE KEY-----", "").replaceAll("\n", "").replace("-----END PRIVATE KEY-----", "");
            byte[] var2 = Base64.getDecoder().decode(var1);
            CertificateFactory var3 = CertificateFactory.getInstance("X.509");
            Collection var4 = var3.generateCertificates(new ByteArrayInputStream(var0.getBytes()));
            PrivateKey var5 = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(var2));
            KeyStore var6 = KeyStore.getInstance("jks");
            char[] var7 = "Cloudflare".toCharArray();
            var6.load((InputStream)null, (char[])null);
            var6.setKeyEntry("Cloudflare", var5, var7, (Certificate[])var4.toArray(new Certificate[0]));
            keyManagerFactory = KeyManagerFactory.getInstance("SunX509");
            keyManagerFactory.init(var6, var7);
         } catch (Exception var8) {
         }
      }

      return keyManagerFactory;
   }

   public static SSLContext computeSSLContext(KeyManagerFactory var0) {
      SSLContext var1 = null;

      try {
         TrustManager[] var2 = new TrustManager[]{new MutualTlsTrustAllManager()};
         var1 = SSLContext.getInstance("TLS");
         var1.init(var0.getKeyManagers(), var2, new SecureRandom());
      } catch (Exception var3) {
      }

      return var1;
   }

   public static Object createHostnameVerifier() {
      return new MineSenseHostnameVerifier();
   }
}
