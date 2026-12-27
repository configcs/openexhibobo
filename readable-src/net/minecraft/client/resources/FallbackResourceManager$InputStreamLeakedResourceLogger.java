package net.minecraft.client.resources;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import net.minecraft.util.ResourceLocation;

public class FallbackResourceManager$InputStreamLeakedResourceLogger extends InputStream {
   public final InputStream inputStream;
   public final String message;
   public boolean isClosed = false;

   public FallbackResourceManager$InputStreamLeakedResourceLogger(InputStream var1, ResourceLocation var2, String var3) {
      this.inputStream = var1;
      ByteArrayOutputStream var4 = new ByteArrayOutputStream();
      (new Exception()).printStackTrace(new PrintStream(var4));
      String var10001 = String.valueOf(var2);
      String var5 = var4.toString();
      String var7 = var10001;
      this.message = "Leaked resource: '" + var7 + "' loaded from pack: '" + var3 + "'\n" + var5;
   }

   public void close() throws IOException {
      this.inputStream.close();
      this.isClosed = true;
   }

   public void finalize() throws Throwable {
      if (!this.isClosed) {
         FallbackResourceManager.logger.warn(this.message);
      }

      super.finalize();
   }

   public int read() throws IOException {
      return this.inputStream.read();
   }
}
