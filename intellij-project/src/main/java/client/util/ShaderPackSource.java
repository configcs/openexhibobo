package client.util;

import java.io.InputStream;

public interface ShaderPackSource {
   String getOff();

   InputStream computeInputStream(String var1);

   boolean hasResource(String var1);

   void close();
}
