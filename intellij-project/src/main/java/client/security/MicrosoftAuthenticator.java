package client.security;

import client.management.AccountData;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

public final class MicrosoftAuthenticator {
   public static final Gson GSON = new Gson();
   public static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/112.0.0.0 Safari/537.36";

   public MicrosoftAuthenticator() {
   }

   public static AccountData getAccountDataForFile(File var0) {
      try {
         return computeAccountData(FileUtils.readFileToString(var0));
      } catch (Exception var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public static AccountData computeAccountData(String var0) {
      try {
         String[] var2 = var0.split("\n");
         StringBuilder var3 = new StringBuilder();
         int var5 = var2.length;
         int var6 = 0;
         if (var6 < var5) {
            String var7 = var2[var6];
            if (!var7.trim().isEmpty()) {
               if (var7.startsWith("#")) {
               }

               String[] var8 = var7.split("\t");
               if (var8.length < 7) {
               }

               String var9 = var8[5].trim();
               String var10 = var8[6].trim();
               var3.append(var9).append("=").append(var10).append("; ");
            }

            ++var6;
         }

         String var4 = var3.toString();
         if (var4.isEmpty()) {
            return null;
         } else {
            String var22 = getRedirectLocation((new URI("https://sisu.xboxlive.com/connect/XboxLive/?state=login&cobrandId=8058f65d-ce06-4c30-9559-473c9275a65d&tid=896928775&ru=https%3A%2F%2Fwww.minecraft.net%2Fen-us%2Flogin&aid=1142970254")).toURL(), "PHPSESSID=0");
            String var24 = getRedirectLocation((new URI(var22.replaceAll(" ", "%20"))).toURL(), var4);
            String var25 = getRedirectLocation((new URI(var24.replaceAll(" ", "%20"))).toURL(), var4);
            String var26 = var25.split("accessToken=")[1];
            int var27 = var26.indexOf(38);
            String var28 = var27 >= 0 ? var26.substring(0, var27) : var26;
            String var11 = new String(Base64.getDecoder().decode(var28), StandardCharsets.UTF_8);
            int var12 = var11.indexOf("\"rp://api.minecraftservices.com/\",");
            if (var12 < 0) {
               return null;
            } else {
               String var13 = var11.substring(var12);
               String var14 = var13.split("\"Token\":\"")[1].split("\"")[0];
               String var15 = var13.split(Pattern.quote("{\"DisplayClaims\":{\"xui\":[{\"uhs\":\""))[1].split("\"")[0];
               String var16 = "XBL3.0 x=" + var15 + ";" + var14;
               String var17 = postRequest("https://api.minecraftservices.com/authentication/login_with_xbox", "{\"identityToken\":\"" + var16 + "\",\"ensureLegacyEnabled\":true}", true);
               if (var17 == null) {
                  return null;
               } else {
                  String var18 = ((JsonObject)GSON.fromJson(var17, JsonObject.class)).get("access_token").getAsString();
                  HttpsURLConnection var19 = (HttpsURLConnection)(new URI("https://api.minecraftservices.com/minecraft/profile")).toURL().openConnection();
                  var19.setRequestMethod("GET");
                  var19.setRequestProperty("Authorization", "Bearer " + var18);
                  JsonObject var20 = (JsonObject)GSON.fromJson(IOUtils.toString(var19.getInputStream(), StandardCharsets.UTF_8), JsonObject.class);
                  return new AccountData(var18, "", var20.get("id").getAsString(), var20.get("name").getAsString());
               }
            }
         }
      } catch (Exception var21) {
         var21.printStackTrace();
         return null;
      }
   }

   public static String getRedirectLocation(URL var0, String var1) throws IOException {
      HttpsURLConnection var3 = (HttpsURLConnection)var0.openConnection();
      var3.setRequestMethod("GET");
      var3.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
      var3.setRequestProperty("Accept-Encoding", "identity");
      var3.setRequestProperty("Accept-Language", "fr-FR,fr;q=0.9,en-US;q=0.8,en;q=0.7");
      var3.setRequestProperty("Cookie", var1);
      var3.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/112.0.0.0 Safari/537.36");
      var3.setInstanceFollowRedirects(false);
      var3.connect();
      return var3.getHeaderField("Location");
   }

   public static String postRequest(String var0, String var1, boolean var2) {
      try {
         HttpsURLConnection var4 = computeHttpsURLConnection(var0, var1, var2);
         int var5 = var4.getResponseCode();
         InputStream var6 = var5 / 100 != 2 && var5 / 100 != 3 ? var4.getErrorStream() : var4.getInputStream();
         if (var6 == null) {
            System.err.println(var5 + ": " + var0);
            return null;
         } else {
            BufferedReader var7 = new BufferedReader(new InputStreamReader(var6, StandardCharsets.UTF_8));
            StringBuilder var9 = new StringBuilder();
            String var8;
            if ((var8 = var7.readLine()) != null) {
               var9.append(var8);
            }

            var7.close();
            return var9.toString();
         }
      } catch (Exception var10) {
         var10.printStackTrace(System.err);
         return null;
      }
   }

   public static HttpsURLConnection computeHttpsURLConnection(String var0, String var1, boolean var2) throws IOException, URISyntaxException {
      HttpsURLConnection var3 = (HttpsURLConnection)(new URI(var0)).toURL().openConnection();
      var3.addRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/112.0.0.0 Safari/537.36");
      var3.setRequestMethod("POST");
      var3.setDoOutput(true);
      byte[] var4 = var1.getBytes(StandardCharsets.UTF_8);
      var3.setFixedLengthStreamingMode(var4.length);
      var3.addRequestProperty("Content-Type", var2 ? "application/json" : "application/x-www-form-urlencoded; charset=UTF-8");
      var3.addRequestProperty("Accept", "application/json");
      var3.connect();
      OutputStream var5 = var3.getOutputStream();

      try {
         var5.write(var4);
      } catch (Throwable var9) {
         if (var5 != null) {
            try {
               var5.close();
            } catch (Throwable var8) {
               var9.addSuppressed(var8);
            }
         }

         throw var9;
      }

      if (var5 != null) {
         var5.close();
      }

      return var3;
   }
}
