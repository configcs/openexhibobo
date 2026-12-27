package client.network;

import java.net.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;

public class OptiFineHttpRequest {
   public String host = null;
   public int port = 0;
   public Proxy proxy;
   public String method;
   public String path;
   public String protocolVersion;
   public Map headers;
   public byte[] byteValArray;
   public int redirectCount;
   public static final String GET = "GET";
   public static final String HEAD = "HEAD";
   public static final String POST = "POST";
   public static final String HTTP_1_0 = "HTTP/1.0";
   public static final String HTTP_1_1 = "HTTP/1.1";

   public OptiFineHttpRequest(String var1, int var2, Proxy var3, String var4, String var5, String var6, Map var7, byte[] var8) {
      this.proxy = Proxy.NO_PROXY;
      this.method = null;
      this.path = null;
      this.protocolVersion = null;
      this.headers = new LinkedHashMap();
      this.byteValArray = null;
      this.redirectCount = 0;
      this.host = var1;
      this.port = var2;
      this.proxy = var3;
      this.method = var4;
      this.path = var5;
      this.protocolVersion = var6;
      this.headers = var7;
      this.byteValArray = var8;
   }

   public String getText() {
      return this.host;
   }

   public int getPort() {
      return this.port;
   }

   public String getText_2() {
      return this.method;
   }

   public String getText_3() {
      return this.path;
   }

   public String getText_4() {
      return this.protocolVersion;
   }

   public Map getHeaders() {
      return this.headers;
   }

   public byte[] getByteValArray() {
      return this.byteValArray;
   }

   public int getRedirectCount() {
      return this.redirectCount;
   }

   public void setRedirectCount(int var1) {
      this.redirectCount = var1;
   }

   public Proxy getProxy() {
      return this.proxy;
   }
}
