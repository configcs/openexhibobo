package client.network;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;

public class HttpPipelineSender extends Thread {
   public HttpPipeline httpPipeline = null;
   public static final String CRLF = "\r\n";
   public static final Charset charset;

   public HttpPipelineSender(HttpPipeline var1) {
      super("HttpPipelineSender");
      this.httpPipeline = var1;
   }

   public void run() {
      HttpRequestTask var2 = null;

      try {
         this.performRequest();

         while(!Thread.interrupted()) {
            var2 = this.httpPipeline.getHttpRequestTask();
            OptiFineHttpRequest var3 = var2.getOptiFineHttpRequest();
            OutputStream var4 = this.httpPipeline.getOutputStream();
            this.writeRequest(var3, var4);
            this.httpPipeline.processHttpRequestTask(var2);
         }
      } catch (InterruptedException var5) {
      } catch (Exception var6) {
         this.httpPipeline.handleSendException(var2, var6);
      }

   }

   public void performRequest() throws IOException {
      String var1 = this.httpPipeline.getText();
      int var2 = this.httpPipeline.getPort();
      Proxy var3 = this.httpPipeline.getProxy();
      Socket var4 = new Socket(var3);
      var4.connect(new InetSocketAddress(var1, var2), 5000);
      this.httpPipeline.processSocket(var4);
   }

   public void writeRequest(OptiFineHttpRequest var1, OutputStream var2) throws IOException {
      String var10003 = var1.getText_2();
      this.writeString(var2, var10003 + " " + var1.getText_3() + " " + var1.getText_4() + "\r\n");
      Map var4 = var1.getHeaders();
      Iterator var5 = var4.keySet().iterator();
      Object var3 = null;

      while(var5.hasNext()) {
         String var6 = (String)var5.next();
         String var7 = (String)var1.getHeaders().get(var6);
         this.writeString(var2, var6 + ": " + var7 + "\r\n");
         if (var3 == null) {
            break;
         }
      }

      this.writeString(var2, "\r\n");
   }

   public void writeString(OutputStream var1, String var2) throws IOException {
      byte[] var3 = var2.getBytes(charset);
      var1.write(var3);
   }

   static {
      charset = StandardCharsets.US_ASCII;
   }
}
