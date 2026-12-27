package net.minecraft.client.renderer.texture;

import java.util.concurrent.Callable;

public class TextureManager$1 implements Callable {
   final ITextureObject val$p_110579_2_f;

   TextureManager$1(TextureManager var1, ITextureObject var2) {
      this.val$p_110579_2_f = var2;
   }

   public String call() throws Exception {
      return this.val$p_110579_2_f.getClass().getName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
