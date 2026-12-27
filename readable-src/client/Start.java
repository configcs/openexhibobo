package client;

import java.util.Arrays;
import net.minecraft.client.main.Main;

public class Start {
   public static void main(String[] var0) {
      Main.main((String[])computeObjArray(new String[]{"--version", "mcp", "--accessToken", "0", "--assetsDir", "assets", "--assetIndex", "1.8", "--userProperties", "{}"}, var0));
   }

   public static Object[] computeObjArray(Object[] var0, Object[] var1) {
      Object[] var3 = Arrays.copyOf(var0, var0.length + var1.length);
      System.arraycopy(var1, 0, var3, var0.length, var1.length);
      return var3;
   }
}
