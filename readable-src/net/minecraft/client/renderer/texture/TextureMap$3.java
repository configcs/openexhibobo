package net.minecraft.client.renderer.texture;

import java.util.concurrent.Callable;

public class TextureMap$3 implements Callable {
   final TextureAtlasSprite val$textureatlassprite1;
   public static final String a = " frames";

   TextureMap$3(TextureMap var1, TextureAtlasSprite var2) {
      this.val$textureatlassprite1 = var2;
   }

   public String call() throws Exception {
      int var10000 = this.val$textureatlassprite1.getFrameCount();
      return var10000 + " frames";
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
