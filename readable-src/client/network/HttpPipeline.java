package client.network;

import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Proxy;
import java.net.Socket;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.src.Config;

public class HttpPipeline {
   public String host;
   public int port;
   public Proxy proxy;
   public final List inFlightRequests;
   public final List sendQueue;
   public Socket socket;
   public InputStream inputStream;
   public OutputStream outputStream;
   public HttpPipelineSender httpPipelineSender;
   public HttpPipelineReceiver httpPipelineReceiver;
   public int requestCount;
   public boolean responseReceived;
   public long keepAliveTimeoutMs;
   public int maxRequests;
   public long lastActivityTime;
   public boolean closed;
   public static final String NEWLINE = "\n";
   public static final int DEFAULT_TIMEOUT_MS = 5000;
   public static final int DEFAULT_IDLE_TIMEOUT_MS = 5000;
   public static final Pattern PATTERN = Pattern.compile("^[a-zA-Z]+://.*");

   public HttpPipeline(String var1, int var2) {
      this(var1, var2, Proxy.NO_PROXY);
   }

   public HttpPipeline(String var1, int var2, Proxy var3) {
      this.host = null;
      this.port = 0;
      this.proxy = Proxy.NO_PROXY;
      this.inFlightRequests = new LinkedList();
      this.sendQueue = new LinkedList();
      this.socket = null;
      this.inputStream = null;
      this.outputStream = null;
      this.httpPipelineSender = null;
      this.httpPipelineReceiver = null;
      this.requestCount = 0;
      this.responseReceived = false;
      this.keepAliveTimeoutMs = 5000L;
      this.maxRequests = 1000;
      this.lastActivityTime = System.currentTimeMillis();
      this.closed = false;
      this.host = var1;
      this.port = var2;
      this.proxy = var3;
      this.httpPipelineSender = new HttpPipelineSender(this);
      this.httpPipelineSender.start();
      this.httpPipelineReceiver = new HttpPipelineReceiver(this);
      this.httpPipelineReceiver.start();
   }

   public synchronized boolean isHttpRequestTask(HttpRequestTask var1) {
      if (this.isUnavailable()) {
         return false;
      } else {
         this.enqueueTask(var1, this.inFlightRequests);
         this.enqueueTask(var1, this.sendQueue);
         ++this.requestCount;
         return true;
      }
   }

   public void enqueueTask(HttpRequestTask var1, List var2) {
      var2.add(var1);
      this.notifyAll();
   }

   public synchronized void processSocket(Socket var1) throws IOException {
      if (!this.closed) {
         if (this.socket != null) {
            throw new IllegalArgumentException("Already connected");
         }

         this.socket = var1;
         this.socket.setTcpNoDelay(true);
         this.inputStream = this.socket.getInputStream();
         this.outputStream = new BufferedOutputStream(this.socket.getOutputStream());
         this.updateLastActivity();
         this.notifyAll();
      }

   }

   public synchronized OutputStream getOutputStream() throws IOException, InterruptedException {
      while(this.outputStream == null) {
         this.checkTimeout();
         this.wait(1000L);
      }

      return this.outputStream;
   }

   public synchronized InputStream getInputStream() throws IOException, InterruptedException {
      while(this.inputStream == null) {
         this.checkTimeout();
         this.wait(1000L);
      }

      return this.inputStream;
   }

   public synchronized HttpRequestTask getHttpRequestTask() throws InterruptedException, IOException {
      if (this.sendQueue.size() <= 0 && this.outputStream != null) {
         this.outputStream.flush();
      }

      return this.computeHttpRequestTask(this.sendQueue, true);
   }

   public synchronized HttpRequestTask getHttpRequestTask_2() throws InterruptedException {
      return this.computeHttpRequestTask(this.inFlightRequests, false);
   }

   public HttpRequestTask computeHttpRequestTask(List var1, boolean var2) throws InterruptedException {
      while(var1.size() <= 0) {
         this.checkTimeout();
         this.wait(1000L);
      }

      this.updateLastActivity();
      if (var2) {
         return (HttpRequestTask)var1.remove(0);
      } else {
         return (HttpRequestTask)var1.get(0);
      }
   }

   public void checkTimeout() {
      if (this.socket != null) {
         long var1 = this.keepAliveTimeoutMs;
         if (this.inFlightRequests.size() > 0) {
            var1 = 5000L;
         }

         long var3 = System.currentTimeMillis();
         if (var3 > this.lastActivityTime + var1) {
            this.processException(new InterruptedException("Timeout " + var1));
         }
      }

   }

   public void updateLastActivity() {
      this.lastActivityTime = System.currentTimeMillis();
   }

   public synchronized void processHttpRequestTask(HttpRequestTask var1) {
      if (!this.closed) {
         this.updateLastActivity();
      }

   }

   public synchronized void handleResponse(HttpRequestTask var1, HttpResponse var2) {
      if (!this.closed) {
         this.responseReceived = true;
         this.updateLastActivity();
         if (this.inFlightRequests.size() <= 0 || this.inFlightRequests.get(0) != var1) {
            throw new IllegalArgumentException("Response out of order: " + String.valueOf(var1));
         }

         this.inFlightRequests.remove(0);
         var1.setCompleted(true);
         String var4 = var2.getHeader("Location");
         if (var2.getStatusCode() / 100 == 3 && var4 != null && var1.getOptiFineHttpRequest().getRedirectCount() < 5) {
            try {
               var4 = this.resolveRedirectUrl(var4, var1.getOptiFineHttpRequest());
               OptiFineHttpRequest var9 = HttpRequestUtil.computeOptiFineHttpRequest(var4, var1.getOptiFineHttpRequest().getProxy());
               var9.setRedirectCount(var1.getOptiFineHttpRequest().getRedirectCount() + 1);
               HttpRequestTask var6 = new HttpRequestTask(var9, var1.getViaPlatformLoadListener());
               HttpRequestUtil.processHttpRequestTask(var6);
            } catch (IOException var7) {
               var1.getViaPlatformLoadListener().onFailure(var1.getOptiFineHttpRequest(), var7);
            }
         } else {
            ViaPlatformLoadListener var5 = var1.getViaPlatformLoadListener();
            var5.onResponse(var1.getOptiFineHttpRequest(), var2);
         }

         this.processHttpResponse(var2);
      }

   }

   public String resolveRedirectUrl(String var1, OptiFineHttpRequest var2) {
      if (PATTERN.matcher(var1).matches()) {
         return var1;
      } else if (var1.startsWith("//")) {
         return "http:" + var1;
      } else {
         String var3 = var2.getText();
         if (var2.getPort() != 80) {
            var3 = var3 + ":" + var2.getPort();
         }

         if (var1.startsWith("/")) {
            return "http://" + var3 + var1;
         } else {
            String var4 = var2.getText_3();
            int var5 = var4.lastIndexOf("/");
            String var10000;
            if (var5 >= 0) {
               String var9 = var4.substring(0, var5 + 1);
               var10000 = "http://" + var3 + var9 + var1;
            } else {
               var10000 = "http://" + var3 + "/" + var1;
            }

            return var10000;
         }
      }
   }

   public void processHttpResponse(HttpResponse var1) {
      String var3 = var1.getHeader("Connection");
      if (var3 != null && !var3.equalsIgnoreCase("keep-alive")) {
         this.processException(new EOFException("Connection not keep-alive"));
      }

      String var4 = var1.getHeader("Keep-Alive");
      if (var4 != null) {
         String[] var5 = Config.tokenize(var4, ",;");

         for(int var6 = 0; var6 < var5.length; ++var6) {
            String var7 = var5[var6];
            String[] var8 = this.computeTextArray(var7, '=');
            if (var8.length >= 2) {
               if (var8[0].equals("timeout")) {
                  int var9 = Config.parseInt(var8[1], -1);
                  if (var9 > 0) {
                     this.keepAliveTimeoutMs = (long)var9 * 1000L;
                  }
               }

               if (var8[0].equals("max")) {
                  int var10 = Config.parseInt(var8[1], -1);
                  if (var10 > 0) {
                     this.maxRequests = var10;
                  }
               }
            }
         }
      }

   }

   public String[] computeTextArray(String var1, char var2) {
      int var3 = var1.indexOf(var2);
      if (var3 < 0) {
         return new String[]{var1};
      } else {
         String var4 = var1.substring(0, var3);
         String var5 = var1.substring(var3 + 1);
         return new String[]{var4, var5};
      }
   }

   public synchronized void handleSendException(HttpRequestTask var1, Exception var2) {
      this.processException(var2);
   }

   public synchronized void handleReceiveException(HttpRequestTask var1, Exception var2) {
      this.processException(var2);
   }

   public synchronized void processException(Exception var1) {
      if (!this.closed) {
         this.closed = true;
         this.processException_2(var1);
         if (this.httpPipelineSender != null) {
            this.httpPipelineSender.interrupt();
         }

         if (this.httpPipelineReceiver != null) {
            this.httpPipelineReceiver.interrupt();
         }

         try {
            if (this.socket != null) {
               this.socket.close();
            }
         } catch (IOException var3) {
         }

         this.socket = null;
         this.inputStream = null;
         this.outputStream = null;
      }

   }

   public void processException_2(Exception var1) {
      if (this.inFlightRequests.size() > 0) {
         if (!this.responseReceived) {
            HttpRequestTask var3 = (HttpRequestTask)this.inFlightRequests.remove(0);
            var3.getViaPlatformLoadListener().onFailure(var3.getOptiFineHttpRequest(), var1);
            var3.setCompleted(true);
         }

         while(this.inFlightRequests.size() > 0) {
            HttpRequestTask var4 = (HttpRequestTask)this.inFlightRequests.remove(0);
            HttpRequestUtil.processHttpRequestTask(var4);
         }
      }

   }

   public synchronized boolean isUnavailable() {
      return this.closed || this.requestCount >= this.maxRequests;
   }

   public int getRequestCount() {
      return this.requestCount;
   }

   public synchronized boolean hasPendingRequests() {
      return this.inFlightRequests.size() > 0;
   }

   public String getText() {
      return this.host;
   }

   public int getPort() {
      return this.port;
   }

   public Proxy getProxy() {
      return this.proxy;
   }
}
