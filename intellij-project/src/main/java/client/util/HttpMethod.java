package client.util;

public class HttpMethod {
   String methodName;
   static HttpMethod httpMethod = new HttpMethod("GET");
   static HttpMethod httpMethod_2 = new HttpMethod("POST");

   public HttpMethod(String var1) {
      this.methodName = var1;
   }

   public String getText() {
      return this.methodName;
   }
}
