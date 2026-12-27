package exhibition.util.security;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.net.ssl.HttpsURLConnection;

public class MineSenseAuthClient {
   public static final String AUTH_URL = "https://mcsense.org/nig/bruh.php";
   public static final String AES_KEY = "Jkg5NZ4tVxs8CD0n";
   public static final int TIMEOUT_MS = 15000;
   public static final String USER_AGENT = "ArthimoWare-Exhibition/1.8.9 MineSense-Auth-Client U:verified";
   public static final String EMPTY_HEADER_VALUE = "";
   public static final String EMPTY_HEADER_VALUE_2 = "";
   public static final String PUBLIC_KEY_BASE64 = "MIICIjANBgkqhkiG9w0BAQEFAAOCAg8AMIICCgKCAgEA2jx+myveAjeKdyLFNW77ladZ/0OYTMDNPOQ3SXHGMwSjaIeJT/w1moJGzBdhqxayCNthyDwnhJB3kBb8PjGS8tv9C+Ij3R7KYNmFLxzupVID1t0IjDNGel6jV8bCP0Ipp7MgXgdf0SbPVFUVHAbZWWHt5yBjQHzoDfxeDZuxCXfyL+ELzb9iu6cN0MOspzSuyRU7ysFjXYEphE4ywFMqu3rIQOLZoLYA6MGn5OWtdlV4uW8GljkL+5lU7af/2CR4mM0+fs0N+ogutTpce/U4RtGQXTYbsll1qFBtdX7ztL+Xpv4brWWAp5YVLW8b8MuRZ4Q3ssjFGkmbp43y12yTBhoFyQu2eiOdAhkE7ID9SmzGVlju317LjXlt5/ufH1F4TCPX+O44ZC5eKUNuBHv4udODSw6txsGFx1qB9cTTIwHNNLndVhNSxlPxK9BXo7r1xrMTCgQ4viH6sBbQoobx9pIcT92fvm77LZUDbbMrcaeORTLoTEJJF94OC5pmU2dzjE12Lk1eOnt/9+VtK2D94IZy9cMDxXod2uuCVD8ocT9dKjjw8AB4ga0dghdljTktKkn3584cPb/QokzdKSK52+IhUm20UC3mOpDj40RvsLTTUq1KIfCuxp51aiQplAy0T1iG3lvd3dOCOpQkSBKYnmzBToLTAtGr0oYeDuniYLMCAwEAAQ==";
   public PublicKey publicKey;
   public int lastStatusCode = 0;

   public PublicKey getPublicKey() throws Exception {
      if (this.publicKey == null) {
         byte[] var1 = Base64.getDecoder().decode("MIICIjANBgkqhkiG9w0BAQEFAAOCAg8AMIICCgKCAgEA2jx+myveAjeKdyLFNW77ladZ/0OYTMDNPOQ3SXHGMwSjaIeJT/w1moJGzBdhqxayCNthyDwnhJB3kBb8PjGS8tv9C+Ij3R7KYNmFLxzupVID1t0IjDNGel6jV8bCP0Ipp7MgXgdf0SbPVFUVHAbZWWHt5yBjQHzoDfxeDZuxCXfyL+ELzb9iu6cN0MOspzSuyRU7ysFjXYEphE4ywFMqu3rIQOLZoLYA6MGn5OWtdlV4uW8GljkL+5lU7af/2CR4mM0+fs0N+ogutTpce/U4RtGQXTYbsll1qFBtdX7ztL+Xpv4brWWAp5YVLW8b8MuRZ4Q3ssjFGkmbp43y12yTBhoFyQu2eiOdAhkE7ID9SmzGVlju317LjXlt5/ufH1F4TCPX+O44ZC5eKUNuBHv4udODSw6txsGFx1qB9cTTIwHNNLndVhNSxlPxK9BXo7r1xrMTCgQ4viH6sBbQoobx9pIcT92fvm77LZUDbbMrcaeORTLoTEJJF94OC5pmU2dzjE12Lk1eOnt/9+VtK2D94IZy9cMDxXod2uuCVD8ocT9dKjjw8AB4ga0dghdljTktKkn3584cPb/QokzdKSK52+IhUm20UC3mOpDj40RvsLTTUq1KIfCuxp51aiQplAy0T1iG3lvd3dOCOpQkSBKYnmzBToLTAtGr0oYeDuniYLMCAwEAAQ==");
         X509EncodedKeySpec var2 = new X509EncodedKeySpec(var1);
         KeyFactory var3 = KeyFactory.getInstance("RSA");
         this.publicKey = var3.generatePublic(var2);
      }

      return this.publicKey;
   }

   public String rsaEncrypt(String var1) throws Exception {
      Cipher var2 = Cipher.getInstance("RSA/ECB/PKCS1Padding");
      var2.init(1, this.getPublicKey());
      byte[] var3 = var2.doFinal(var1.getBytes("UTF-8"));
      return Base64.getEncoder().encodeToString(var3);
   }

   public String rsaDecrypt(String var1) throws Exception {
      Cipher var2 = Cipher.getInstance("RSA/ECB/PKCS1Padding");
      var2.init(2, this.getPublicKey());
      byte[] var3 = var2.doFinal(Base64.getDecoder().decode(var1));
      return new String(var3, "UTF-8");
   }

   public AuthResult authenticate(String var1, String var2) {
      AuthResult var10000 = new AuthResult();
      var10000.success = true;
      var10000.uid = 1337;
      return var10000;
   }

   public String postEncrypted(String var1, String var2, String var3) throws Exception {
      URL var5 = new URL(var1);
      HttpsURLConnection var6 = (HttpsURLConnection)var5.openConnection();
      var6.setRequestMethod("POST");
      var6.setDoOutput(true);
      var6.setDoInput(true);
      var6.setConnectTimeout(15000);
      var6.setReadTimeout(15000);
      var6.setRequestProperty("User-Agent", var3);
      var6.setRequestProperty("Content-Type", "text/plain");
      if (!"".isEmpty()) {
         var6.setRequestProperty("CF-Access-Client-Id", "");
         var6.setRequestProperty("CF-Access-Client-Secret", "");
      }

      OutputStream var7 = var6.getOutputStream();

      try {
         var7.write(var2.getBytes("UTF-8"));
         var7.flush();
      } catch (Throwable var16) {
         if (var7 != null) {
            try {
               var7.close();
            } catch (Throwable var14) {
               var16.addSuppressed(var14);
            }
         }

         throw var16;
      }

      if (var7 != null) {
         var7.close();
      }

      int var17 = var6.getResponseCode();
      this.lastStatusCode = var17;
      AuthLogger.debugAuth("Forum auth: HTTP " + var17 + " (UA: " + var3 + ")");
      if (var17 == 200) {
         InputStream var8 = var6.getInputStream();
      }

      InputStream var18 = var6.getErrorStream();
      if (var18 == null) {
         return null;
      } else {
         StringBuilder var9 = new StringBuilder();
         BufferedReader var10 = new BufferedReader(new InputStreamReader(var18, "UTF-8"));

         try {
            String var11;
            if ((var11 = var10.readLine()) != null) {
               if (var9.length() > 0) {
                  var9.append("\n");
               }

               var9.append(var11);
            }
         } catch (Throwable var15) {
            try {
               var10.close();
            } catch (Throwable var13) {
               var15.addSuppressed(var13);
            }

            throw var15;
         }

         var10.close();
         String var19 = var9.toString().trim();
         if (var19.length() > 0 && (var19.charAt(0) == '<' || var19.contains("<html"))) {
            String var20 = var19.length() > 500 ? var19.substring(0, 500) : var19;
            AuthLogger.errorAuth("Forum auth: Server returned HTML (not encrypted). HTTP " + var17);
            System.err.println("[ForumAuth] HTTP " + var17 + " — HTML response preview:");
            System.err.println(var20);
         }

         return var19;
      }
   }

   public static AuthResult authenticateStatic(String var0, String var1) {
      MineSenseAuthClient var2 = new MineSenseAuthClient();
      return var2.authenticate(var0, var1);
   }
}
