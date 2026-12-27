package exhibition.util.security;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;

public class Connection {
   public String url;
   public String body;
   public String response;
   public Map params;
   public Map headers;

   public Connection(String var1) {
      this(var1, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/60.0.3112.113 Safari/537.36");
   }

   public Connection(String var1, String var2) {
      this.response = null;
      this.params = Maps.newHashMap();
      this.headers = Maps.newHashMap();
      this.setText(var1);
      this.computeConnection(var2);
   }

   public static Connection computeConnection_5(String var0) {
      return new Connection(var0, " E.  U: ");
   }

   public static Connection computeConnection_6(String var0) {
      return new Connection(var0, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/60.0.3112.113 Safari/537.36");
   }

   public void setText(String var1) {
      this.url = var1;
   }

   public Connection computeConnection_4(String var1) {
      this.body = var1;
      return this;
   }

   public Connection computeConnection(String var1) {
      this.headers.put("User-Agent", var1);
      return this;
   }

   public Connection computeConnection_2(String var1) {
      this.headers.put("Accept", var1);
      return this;
   }

   public Connection computeConnection_3(String var1) {
      this.headers.put("Content-Type", var1);
      return this;
   }

   public Connection computeConnection_2(String[] var1) {
      int var3 = 0;
      if (var3 < var1.length) {
         this.params.put(var1[var3], var1[var3 + 1]);
         var3 += 2;
      }

      return this;
   }

   public Connection computeConnection(String[] var1) {
      int var3 = 0;
      if (var3 < var1.length) {
         this.headers.put(var1[var3], var1[var3 + 1]);
         var3 += 2;
      }

      return this;
   }

   public Connection computeConnection(Object var1) {
      this.response = (String)var1;
      return this;
   }

   public String getText() {
      return this.url;
   }

   public String getText_2() {
      return this.body;
   }

   public Map getParams() {
      return this.params;
   }

   public Map getHeaders() {
      return this.headers;
   }

   public String getText_3() {
      return this.response;
   }

   public String getPayload() {
      if (this.getText_2() != null) {
         return this.getText_2();
      } else {
         StringBuilder var2 = new StringBuilder();
         Iterator var3 = this.getParams().entrySet().iterator();
         if (var3.hasNext()) {
            Map.Entry var4 = (Map.Entry)var3.next();
            var2.append(String.format("%s=%s", var4.getKey(), var4.getValue())).append(var3.hasNext() ? "&" : "");
         }

         return var2.toString();
      }
   }
}
