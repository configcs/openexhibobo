package client.minecraft;

import client.util.ShaderPackSource;
import java.io.InputStream;

public class ShaderPackNone implements ShaderPackSource {
   public static final String OFF = "OFF";

   public void close() {
   }

   public InputStream computeInputStream(String var1) {
      return null;
   }

   public boolean hasResource(String var1) {
      return false;
   }

   public String getOff() {
      return "OFF";
   }
}
