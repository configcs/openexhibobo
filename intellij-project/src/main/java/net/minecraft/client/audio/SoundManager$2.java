package net.minecraft.client.audio;

import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import net.minecraft.util.ResourceLocation;

public class SoundManager$2 extends URLStreamHandler {
   final ResourceLocation val$p_148612_0_;

   SoundManager$2(ResourceLocation var1) {
      this.val$p_148612_0_ = var1;
   }

   public URLConnection openConnection(URL var1) {
      return new SoundManager$2$1(this, var1);
   }
}
