package net.minecraft.util;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HttpUtil {
   public static final ListeningExecutorService h = MoreExecutors.listeningDecorator(
      Executors.newCachedThreadPool(new ThreadFactoryBuilder().setDaemon(true).setNameFormat("Downloader %d").build())
   );
   public static final AtomicInteger downloadThreadsStarted = new AtomicInteger(0);
   public static final Logger logger = LogManager.getLogger();

   public static String buildPostString(Map var0) {
      StringBuilder var2 = new StringBuilder();

      for (Entry var4 : client.util.DecompilerRuntime.<Entry>asIterable(var0.entrySet())) {
         if (var2.length() > 0) {
            var2.append('&');
         }

         try {
            var2.append(URLEncoder.encode((String)var4.getKey(), "UTF-8"));
         } catch (UnsupportedEncodingException var7) {
            var7.printStackTrace();
         }

         if (var4.getValue() != null) {
            var2.append('=');

            try {
               var2.append(URLEncoder.encode(var4.getValue().toString(), "UTF-8"));
            } catch (UnsupportedEncodingException var6) {
               var6.printStackTrace();
            }
         }
      }

      return var2.toString();
   }

   public static String postMap(URL var0, Map var1, boolean var2) {
      return post(var0, buildPostString(var1), var2);
   }

   public static String post(URL var0, String var1, boolean var2) {
      try {
         Proxy var4 = MinecraftServer.getServer() == null ? null : MinecraftServer.getServer().getServerProxy();
         if (var4 == null) {
            var4 = Proxy.NO_PROXY;
         }

         HttpURLConnection var5 = (HttpURLConnection)var0.openConnection(var4);
         var5.setRequestMethod("POST");
         var5.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
         var5.setRequestProperty("Content-Length", var1.getBytes().length + "");
         var5.setRequestProperty("Content-Language", "en-US");
         var5.setUseCaches(false);
         var5.setDoInput(true);
         var5.setDoOutput(true);
         DataOutputStream var6 = new DataOutputStream(var5.getOutputStream());
         var6.writeBytes(var1);
         var6.flush();
         var6.close();
         BufferedReader var7 = new BufferedReader(new InputStreamReader(var5.getInputStream()));
         StringBuffer var8 = new StringBuffer();

         String var9;
         while ((var9 = var7.readLine()) != null) {
            var8.append(var9);
            var8.append('\r');
         }

         var7.close();
         return var8.toString();
      } catch (Exception var10) {
         if (!var2) {
            logger.error("Could not post to " + var0, var10);
         }

         return "";
      }
   }

   public static ListenableFuture downloadResourcePack(File var0, String var1, Map var2, int var3, IProgressUpdate var4, Proxy var5) {
      return h.submit(new HttpUtil$1(var4, var1, var5, var2, var0, var3));
   }

   public static int getSuitableLanPort() throws IOException {
      ServerSocket var0 = null;
      int var1 = -1;

      try {
         var0 = new ServerSocket(0);
         var1 = var0.getLocalPort();
      } finally {
         try {
            if (var0 != null) {
               var0.close();
            }
         } catch (IOException var8) {
         }
      }

      return var1;
   }

   public static String get(URL var0) throws IOException {
      HttpURLConnection var2 = (HttpURLConnection)var0.openConnection();
      var2.setRequestMethod("GET");
      BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
      StringBuilder var4 = new StringBuilder();

      String var5;
      while ((var5 = var3.readLine()) != null) {
         var4.append(var5);
         var4.append('\r');
      }

      var3.close();
      return var4.toString();
   }

   public static String L(URL var0, Map var1) throws IOException {
      HttpURLConnection var3 = (HttpURLConnection)var0.openConnection();

      try {
         var3.setRequestMethod("GET");
         var3.addRequestProperty("Accept", "*/*");

         for (Entry var11 : client.util.DecompilerRuntime.<Entry>asIterable(var1.entrySet())) {
            var3.addRequestProperty((String)var11.getKey(), (String)var11.getValue());
         }

         BufferedReader var10 = new BufferedReader(new InputStreamReader(var3.getInputStream()));
         StringBuilder var12 = new StringBuilder();

         String var13;
         while ((var13 = var10.readLine()) != null) {
            var12.append(var13);
         }

         var10.close();
         return var12.toString();
      } catch (IOException var9) {
         StringBuilder var6 = new StringBuilder();

         try {
            BufferedReader var7 = new BufferedReader(new InputStreamReader(var3.getErrorStream()));

            String var5;
            while ((var5 = var7.readLine()) != null) {
               var6.append(var5);
            }

            var7.close();
         } catch (Exception var8) {
            throw var9;
         }

         throw new IOException(var9.getMessage() + "\n" + var6.toString());
      }
   }
}
