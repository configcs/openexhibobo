package client.network;

import client.minecraft.optifine.PlayerModelHttpClient;
import java.util.Map;

public class HttpRequestThread extends Thread {
   public final String url;
   public final Map headers;
   public final byte[] byteValArray;
   public final HttpResponseCallback httpResponseCallback;

   public HttpRequestThread(String var1, Map var2, byte[] var3, HttpResponseCallback var4) {
      this.url = var1;
      this.headers = var2;
      this.byteValArray = var3;
      this.httpResponseCallback = var4;
   }

   public void run() {
      try {
         PlayerModelHttpClient.postRequest(this.url, this.headers, this.byteValArray);
         this.httpResponseCallback.onResponse(this.url, this.byteValArray, (Throwable)null);
      } catch (Exception var2) {
         this.httpResponseCallback.onResponse(this.url, this.byteValArray, var2);
      }

   }

   public String getText() {
      return this.url;
   }

   public byte[] getByteValArray() {
      return this.byteValArray;
   }

   public HttpResponseCallback getHttpResponseCallback() {
      return this.httpResponseCallback;
   }
}
