package client.security;

import com.google.gson.JsonParser;
import exhibition.util.security.AESCipher;
import exhibition.util.security.Connection;

public class AuthResponseParser {
   public static final String JKG5NZ4TVXS8CD0N = "Jkg5NZ4tVxs8CD0n";

   public static Object getObjectForConnection(Connection var0) {
      return JsonParser.parseString(AESCipher.computeAESCipher_2("Jkg5NZ4tVxs8CD0n", var0.getText_3().trim()).getText());
   }
}
