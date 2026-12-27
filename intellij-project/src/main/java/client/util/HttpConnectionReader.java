package client.util;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;

public class HttpConnectionReader {
   public static String readAll(InputStreamReader var0) throws IOException {
      StringBuilder var3 = new StringBuilder();

      int var2;
      while((var2 = var0.read()) != -1) {
         var3.append((char)var2);
      }

      return var3.toString();
   }

   public static InputStreamReader computeInputStreamReader(HttpURLConnection var0) throws IOException {
      return new InputStreamReader(var0.getInputStream());
   }

   public static String readResponse(HttpURLConnection var0) throws IOException {
      return readAll(computeInputStreamReader(var0));
   }
}
