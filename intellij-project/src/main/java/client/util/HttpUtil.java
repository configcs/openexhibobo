package client.util;

import exhibition.util.security.Connection;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.Iterator;
import java.util.Map;

public class HttpUtil {
   public static void performRequest(HttpURLConnection var0, StringBuilder var1) {
      try {
         InputStream var3 = var0.getResponseCode() == 200 ? var0.getInputStream() : var0.getErrorStream();
         if (var3 == null) {
            throw new IOException();
         }

         BufferedReader var4 = new BufferedReader(new InputStreamReader(var3));
         String var5;
         if ((var5 = var4.readLine()) != null) {
            var1.append(var5).append("\n");
         }

         var4.close();
      } catch (IOException var6) {
         var6.printStackTrace();
      }

   }

   public static void processConnection(Connection var0) {
      performRequest(var0, HttpMethod.httpMethod);
   }

   public static void processConnection_2(Connection var0) {
      performRequest(var0, HttpMethod.httpMethod_2);
   }

   public static void performRequest(Connection var0, HttpMethod var1) {
      try {
         String var3 = var0.getPayload();
         String var10002 = var0.getText();
         URL var4 = new URL(var10002 + (var1 == HttpMethod.httpMethod ? (var3.isEmpty() ? "" : String.format("?%s", var3)) : ""));
         HttpURLConnection var5 = (HttpURLConnection)var4.openConnection();
         var5.setRequestMethod(var1.getText());
         Iterator var6 = var0.getHeaders().entrySet().iterator();
         if (var6.hasNext()) {
            Map.Entry var7 = (Map.Entry)var6.next();
            var5.setRequestProperty((String)var7.getKey(), (String)var7.getValue());
         }

         if (var1 == HttpMethod.httpMethod_2) {
            var5.setUseCaches(false);
            var5.setDoInput(true);
            var5.setDoOutput(true);

            try {
               DataOutputStream var10 = new DataOutputStream(var5.getOutputStream());
               var10.writeBytes(var3);
               var10.flush();
               var10.close();
            } catch (Exception var8) {
               return;
            }
         }

         StringBuilder var11 = new StringBuilder();
         if (var5.getResponseCode() == 204) {
            var0.computeConnection((Object)var11.toString());
            return;
         }

         performRequest(var5, var11);
         var0.computeConnection((Object)var11.toString());
      } catch (IOException var9) {
         var9.printStackTrace();
      }

   }

   public static void openUrl(String var0) {
      try {
         Class var1 = Class.forName("java.awt.Desktop");
         Object var2 = var1.getMethod("getDesktop").invoke((Object)null);
         var1.getMethod("browse", URI.class).invoke(var2, new URI(var0));
      } catch (Throwable var3) {
      }

   }
}
