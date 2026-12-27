package net.minecraft.client.audio;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import net.minecraft.client.Minecraft;

public class SoundManager$2$1 extends URLConnection {
   final SoundManager$2 this$0;

   SoundManager$2$1(SoundManager$2 var1, URL var2) {
      super(var2);
      this.this$0 = var1;
   }

   public void connect() throws IOException {
   }

   public InputStream getInputStream() throws IOException {
      return Minecraft.getMinecraft().getResourceManager().getResource(this.this$0.val$p_148612_0_).getInputStream();
   }
}
