package client.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class HttpRequest implements AutoCloseable {
   public Socket socket;
   public String path;
   public String query;

   public HttpRequest(Socket var1) throws Exception {
      this.socket = var1;
      BufferedReader var3 = new BufferedReader(new InputStreamReader(var1.getInputStream()));
      String[] var4 = var3.readLine().split(" ");
      this.path = var4[1];
      this.query = "";
      if (this.path.contains("?")) {
         this.query = this.path.substring(this.path.indexOf(63) + 1);
         this.path = this.path.substring(0, this.path.indexOf(63));
      }

   }

   public void sendResponse(String var1) throws Exception {
      this.performRequest(var1.getBytes(StandardCharsets.UTF_8));
   }

   public void performRequest(byte[] var1) throws Exception {
      this.socket.getOutputStream().write(var1);
   }

   public void close() throws Exception {
      this.socket.getOutputStream().flush();
      this.socket.close();
   }
}
