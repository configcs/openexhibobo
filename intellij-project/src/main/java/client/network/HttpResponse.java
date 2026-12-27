package client.network;

import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
   public int statusCode = 0;
   public String statusLine = null;
   public Map headers = new LinkedHashMap();
   public byte[] byteValArray = null;

   public HttpResponse(int var1, String var2, Map var3, byte[] var4) {
      this.statusCode = var1;
      this.statusLine = var2;
      this.headers = var3;
      this.byteValArray = var4;
   }

   public int getStatusCode() {
      return this.statusCode;
   }

   public String getText() {
      return this.statusLine;
   }

   public Map getHeaders() {
      return this.headers;
   }

   public String getHeader(String var1) {
      return (String)this.headers.get(var1);
   }

   public byte[] getByteValArray() {
      return this.byteValArray;
   }
}
