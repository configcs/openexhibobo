package client.minecraft.optifine;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Config;

public class PlayerModelHttpClient {
   public static String baseUrl = null;
   public static final String DEFAULT_PLAYER_MODELS_URL = "http://s.optifine.net";
   public static final String OPTIFINE_URL = "http://optifine.net";

   public static byte[] computeByteValArray(String var0) throws IOException {
      HttpURLConnection var2 = null;

      byte[] var3;
      try {
         URL var4 = new URL(var0);
         var2 = (HttpURLConnection)var4.openConnection(Minecraft.getMinecraft().getProxy());
         var2.setDoInput(true);
         var2.setDoOutput(false);
         var2.connect();
         if (var2.getResponseCode() / 100 != 2) {
            if (var2.getErrorStream() != null) {
               Config.readAllBytes(var2.getErrorStream());
            }

            throw new IOException("HTTP response: " + var2.getResponseCode());
         }

         InputStream var5 = var2.getInputStream();
         byte[] var6 = new byte[var2.getContentLength()];
         int var7 = 0;

         do {
            int var8 = var5.read(var6, var7, var6.length - var7);
            if (var8 < 0) {
               throw new IOException("Input stream closed: " + var0);
            }

            var7 += var8;
         } while(var7 < var6.length);

         var3 = var6;
      } finally {
         if (var2 != null) {
            var2.disconnect();
         }

      }

      return var3;
   }

   public static String postRequest(String var0, Map var1, byte[] var2) throws IOException {
      HttpURLConnection var4 = null;

      String var5;
      try {
         URL var6 = new URL(var0);
         var4 = (HttpURLConnection)var6.openConnection(Minecraft.getMinecraft().getProxy());
         var4.setRequestMethod("POST");
         if (var1 != null) {
            for(Object var8 : var1.keySet()) {
               Object var10000 = var1.get(var8);
               String var9 = "" + String.valueOf(var10000);
               var4.setRequestProperty((String)var8, var9);
            }
         }

         var4.setRequestProperty("Content-Type", "text/plain");
         var4.setRequestProperty("Content-Length", "" + var2.length);
         var4.setRequestProperty("Content-Language", "en-US");
         var4.setUseCaches(false);
         var4.setDoInput(true);
         var4.setDoOutput(true);
         OutputStream var16 = var4.getOutputStream();
         var16.write(var2);
         var16.flush();
         var16.close();
         InputStream var17 = var4.getInputStream();
         InputStreamReader var18 = new InputStreamReader(var17, StandardCharsets.US_ASCII);
         BufferedReader var10 = new BufferedReader(var18);
         StringBuffer var11 = new StringBuffer();

         String var12;
         while((var12 = var10.readLine()) != null) {
            var11.append(var12);
            var11.append('\r');
         }

         var10.close();
         var5 = var11.toString();
      } finally {
         if (var4 != null) {
            var4.disconnect();
         }

      }

      return var5;
   }

   public static synchronized String getBaseUrl() {
      if (baseUrl == null) {
         try {
            boolean var0 = Config.parseBoolean(System.getProperty("player.models.local"), false);
            if (var0) {
               File var1 = Minecraft.getMinecraft().mcDataDir;
               File var2 = new File(var1, "playermodels");
               baseUrl = var2.toURI().toURL().toExternalForm();
            }
         } catch (Exception var3) {
            String var10000 = var3.getClass().getName();
            Config.warn(var10000 + ": " + var3.getMessage());
         }

         if (baseUrl == null) {
            baseUrl = "http://s.optifine.net";
         }
      }

      return baseUrl;
   }
}
