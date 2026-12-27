package client.misc;

public class HttpMethod {
   public static HttpMethod httpMethod = new HttpMethod("GET");
   public static HttpMethod httpMethod_2 = new HttpMethod("POST");
   String methodName;

   HttpMethod(String var1) {
      this.methodName = var1;
   }

   public String getText() {
      return this.methodName;
   }
}
