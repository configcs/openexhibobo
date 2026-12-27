package client.network;

import exhibition.util.security.AuthLogger;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;

public class ForumContentFetcher {
   public static final int TIMEOUT_MS = 10000;
   public static final String USER_AGENT = "ArthimoWare-Exhibition/1.8.9 MineSense-Auth-Client U:verified";
   public static final String CHANGELOG_URL = "https://mcsense.org/nig/C";
   public static final String ANNOUNCEMENTS_URL = "https://mcsense.org/nig/A";

   public static String fetchContent(String var0) {
      try {
         URL var2 = new URL(var0);
         HttpsURLConnection var3 = (HttpsURLConnection)var2.openConnection();
         var3.setRequestMethod("GET");
         var3.setConnectTimeout(10000);
         var3.setReadTimeout(10000);
         var3.setRequestProperty("User-Agent", "ArthimoWare-Exhibition/1.8.9 MineSense-Auth-Client U:verified");
         int var4 = var3.getResponseCode();
         if (var4 != 200) {
            AuthLogger.debugAuth("ForumContentFetcher: HTTP " + var4 + " for " + var0);
            return null;
         } else {
            InputStream var5 = var3.getInputStream();
            if (var5 == null) {
               return null;
            } else {
               StringBuilder var6 = new StringBuilder();
               BufferedReader var7 = new BufferedReader(new InputStreamReader(var5, "UTF-8"));

               try {
                  String var8;
                  if ((var8 = var7.readLine()) != null) {
                     if (var6.length() > 0) {
                        var6.append("\n");
                     }

                     var6.append(var8);
                  }
               } catch (Throwable var11) {
                  try {
                     var7.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }

                  throw var11;
               }

               var7.close();
               return var6.toString();
            }
         }
      } catch (Exception var12) {
         AuthLogger.errorAuth("ForumContentFetcher error for " + var0 + ": " + var12.getMessage());
         return null;
      }
   }

   public static String[] computeTextArray(String var0, String[] var1) {
      String var2 = fetchContent(var0);
      return var2 != null && !var2.isEmpty() ? var2.split("\n") : var1;
   }

   public static String[] getTextArray() {
      return computeTextArray("https://mcsense.org/nig/C", new String[]{"Failed to load changelog"});
   }

   public static String[] getTextArray_2() {
      return computeTextArray("https://mcsense.org/nig/A", new String[]{"Failed to load announcements"});
   }
}
