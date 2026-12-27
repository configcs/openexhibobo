package net.minecraft.client.renderer.texture;

import java.util.concurrent.Callable;

public class TextureMap$1 implements Callable {
   final TextureAtlasSprite val$textureatlassprite1;

   TextureMap$1(TextureMap var1, TextureAtlasSprite var2) {
      this.val$textureatlassprite1 = var2;
   }

   public String call() throws Exception {
      return this.val$textureatlassprite1.getIconName();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
