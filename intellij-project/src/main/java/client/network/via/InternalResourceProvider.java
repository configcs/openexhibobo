package client.network.via;

import client.util.ShaderPackSource;
import java.io.InputStream;

public class InternalResourceProvider implements ShaderPackSource {
   public static final String SOURCE_NAME = "(internal)";

   public void close() {
   }

   public InputStream computeInputStream(String var1) {
      return InternalResourceProvider.class.getResourceAsStream(var1);
   }

   public String getOff() {
      return "(internal)";
   }

   public boolean hasResource(String var1) {
      return false;
   }
}
