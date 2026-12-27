package exhibition.util.security;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class Connector {
   public static final String DEFAULT_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/67.0.3396.99 Safari/537.36";

   public static HttpURLConnection computeHttpURLConnection(String var0, String var1) throws IOException {
      return computeHttpURLConnection(var0, var1, "", new HashMap(), "Mozilla/5.0 (Windows NT 10.0; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/67.0.3396.99 Safari/537.36");
   }

   public static HttpURLConnection computeHttpURLConnection(String var0, String var1, String var2) throws IOException {
      return computeHttpURLConnection(var0, var1, var2, new HashMap(), "Mozilla/5.0 (Windows NT 10.0; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/67.0.3396.99 Safari/537.36");
   }

   public static HttpURLConnection computeHttpURLConnection(String var0, String var1, String var2, Map var3) throws IOException {
      return computeHttpURLConnection(var0, var1, var2, var3, "Mozilla/5.0 (Windows NT 10.0; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/67.0.3396.99 Safari/537.36");
   }

   public static HttpURLConnection computeHttpURLConnection(String var0, String var1, String var2, Map var3, String var4) throws IOException {
      HttpURLConnection var6 = (HttpURLConnection)(new URL(var0)).openConnection();
      var6.setRequestMethod(var1);
      var6.setConnectTimeout(2000);
      var6.setReadTimeout(10000);
      var6.setRequestProperty("User-Agent", var4);

      for(Map.Entry var8 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var3.entrySet())) {
         var6.setRequestProperty((String)var8.getKey(), (String)var8.getValue());
      }

      var6.setInstanceFollowRedirects(true);
      var6.setDoOutput(true);
      if (!var2.isEmpty()) {
         DataOutputStream var12 = new DataOutputStream(var6.getOutputStream());

         try {
            var12.writeBytes(var2);
            var12.flush();
         } catch (Throwable var11) {
            try {
               var12.close();
            } catch (Throwable var10) {
               var11.addSuppressed(var10);
            }

            throw var11;
         }

         var12.close();
      }

      var6.connect();
      return var6;
   }

   public static String sendRequest(String var0, String var1, String var2, Map var3, String var4) throws IOException {
      HttpURLConnection var6 = computeHttpURLConnection(var0, var1, var2, var3, var4);
      InputStream var7 = var6.getInputStream();

      String var12;
      try {
         InputStreamReader var8 = new InputStreamReader(var7);

         try {
            StringBuilder var9 = new StringBuilder();
            char[] var10 = new char[1024];

            int var11;
            while((var11 = var8.read(var10)) != -1) {
               var9.append(var10, 0, var11);
            }

            var12 = var9.toString();
         } catch (Throwable var15) {
            try {
               var8.close();
            } catch (Throwable var14) {
               var15.addSuppressed(var14);
            }

            throw var15;
         }

         var8.close();
      } catch (Throwable var16) {
         if (var7 != null) {
            try {
               var7.close();
            } catch (Throwable var13) {
               var16.addSuppressed(var13);
            }
         }

         throw var16;
      }

      if (var7 != null) {
         var7.close();
      }

      return var12;
   }

   public static String get(String var0, Map var1) throws IOException {
      return sendRequest(var0, "GET", "", var1, "Mozilla/5.0 (Windows NT 10.0; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/67.0.3396.99 Safari/537.36");
   }

   public static String post(String var0, String var1, Map var2) throws IOException {
      return sendRequest(var0, "POST", var1, var2, "Mozilla/5.0 (Windows NT 10.0; WOW64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/67.0.3396.99 Safari/537.36");
   }
}
