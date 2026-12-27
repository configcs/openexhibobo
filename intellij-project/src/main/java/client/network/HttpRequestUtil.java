package client.network;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.Proxy;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.src.Config;

public class HttpRequestUtil {
   public static final Map PIPELINE_CACHE = new HashMap();
   public static final String USER_AGENT = "User-Agent";
   public static final String HOST = "Host";
   public static final String ACCEPT = "Accept";
   public static final String LOCATION = "Location";
   public static final String KEEP_ALIVE = "Keep-Alive";
   public static final String CONNECTION = "Connection";
   public static final String KEEP_ALIVE_2 = "keep-alive";
   public static final String TRANSFER_ENCODING = "Transfer-Encoding";
   public static final String CHUNKED = "chunked";

   public static void sendRequest(String var0, ViaPlatformLoadListener var1) throws IOException {
      sendRequest(var0, var1, Proxy.NO_PROXY);
   }

   public static void sendRequest(String var0, ViaPlatformLoadListener var1, Proxy var2) throws IOException {
      OptiFineHttpRequest var3 = computeOptiFineHttpRequest(var0, var2);
      HttpRequestTask var4 = new HttpRequestTask(var3, var1);
      processHttpRequestTask(var4);
   }

   public static OptiFineHttpRequest computeOptiFineHttpRequest(String var0, Proxy var1) throws IOException {
      URL var2 = new URL(var0);
      if (!var2.getProtocol().equals("http")) {
         throw new IOException("Only protocol http is supported: " + String.valueOf(var2));
      } else {
         String var3 = var2.getFile();
         String var4 = var2.getHost();
         int var5 = var2.getPort();
         if (var5 <= 0) {
            var5 = 80;
         }

         String var6 = "GET";
         String var7 = "HTTP/1.1";
         LinkedHashMap var8 = new LinkedHashMap();
         var8.put("User-Agent", "Java/" + System.getProperty("java.version"));
         var8.put("Host", var4);
         var8.put("Accept", "text/html, image/gif, image/png");
         var8.put("Connection", "keep-alive");
         byte[] var9 = new byte[0];
         OptiFineHttpRequest var10 = new OptiFineHttpRequest(var4, var5, var1, var6, var3, var7, var8, var9);
         return var10;
      }
   }

   public static void processHttpRequestTask(HttpRequestTask var0) {
      OptiFineHttpRequest var2 = var0.getOptiFineHttpRequest();

      for(HttpPipeline var3 = computeHttpPipeline(var2.getText(), var2.getPort(), var2.getProxy()); !var3.isHttpRequestTask(var0); var3 = computeHttpPipeline(var2.getText(), var2.getPort(), var2.getProxy())) {
         removePipeline(var2.getText(), var2.getPort(), var2.getProxy(), var3);
      }

   }

   public static synchronized HttpPipeline computeHttpPipeline(String var0, int var1, Proxy var2) {
      String var3 = buildPipelineKey(var0, var1, var2);
      HttpPipeline var4 = (HttpPipeline)PIPELINE_CACHE.get(var3);
      if (var4 == null) {
         var4 = new HttpPipeline(var0, var1, var2);
         PIPELINE_CACHE.put(var3, var4);
      }

      return var4;
   }

   public static synchronized void removePipeline(String var0, int var1, Proxy var2, HttpPipeline var3) {
      String var4 = buildPipelineKey(var0, var1, var2);
      HttpPipeline var5 = (HttpPipeline)PIPELINE_CACHE.get(var4);
      if (var5 == var3) {
         PIPELINE_CACHE.remove(var4);
      }

   }

   public static String buildPipelineKey(String var0, int var1, Proxy var2) {
      String var3 = var0 + ":" + var1 + "-" + String.valueOf(var2);
      return var3;
   }

   public static byte[] computeByteValArray(String var0) throws IOException {
      return computeByteValArray(var0, Proxy.NO_PROXY);
   }

   public static byte[] computeByteValArray(String var0, Proxy var1) throws IOException {
      if (var0.startsWith("file:")) {
         URL var5 = new URL(var0);
         InputStream var6 = var5.openStream();
         byte[] var4 = Config.readAllBytes(var6);
         return var4;
      } else {
         OptiFineHttpRequest var2 = computeOptiFineHttpRequest(var0, var1);
         HttpResponse var3 = computeHttpResponse(var2);
         if (var3.getStatusCode() / 100 != 2) {
            throw new IOException("HTTP response: " + var3.getStatusCode());
         } else {
            return var3.getByteValArray();
         }
      }
   }

   public static HttpResponse computeHttpResponse(OptiFineHttpRequest var0) throws IOException {
      HashMap var1 = new HashMap();
      String var2 = "Response";
      String var3 = "Exception";
      ViaPlatformLoadCallback var4 = new ViaPlatformLoadCallback(var1);
      synchronized(var1) {
         HttpRequestTask var6 = new HttpRequestTask(var0, var4);
         processHttpRequestTask(var6);

         try {
            var1.wait();
         } catch (InterruptedException var10) {
            throw new InterruptedIOException("Interrupted");
         }

         Exception var7 = (Exception)var1.get("Exception");
         if (var7 != null) {
            if (var7 instanceof IOException) {
               throw (IOException)var7;
            } else if (var7 instanceof RuntimeException) {
               throw (RuntimeException)var7;
            } else {
               throw new RuntimeException(var7.getMessage(), var7);
            }
         } else {
            HttpResponse var8 = (HttpResponse)var1.get("Response");
            if (var8 == null) {
               throw new IOException("Response is null");
            } else {
               return var8;
            }
         }
      }
   }

   public static boolean hasPendingRequests() {
      for(Object var2 : PIPELINE_CACHE.values()) {
         HttpPipeline var3 = (HttpPipeline)var2;
         if (var3.hasPendingRequests()) {
            return true;
         }
      }

      return false;
   }
}
