package net.minecraft.client.renderer.texture;

import java.util.concurrent.Callable;

public class TextureAtlasSprite$1 implements Callable {
   final int[][] val$aint;

   TextureAtlasSprite$1(TextureAtlasSprite var1, int[][] var2) {
      this.val$aint = var2;
   }

   public String call() throws Exception {
      boolean var10000 = TextureManager.y();
      StringBuilder var2 = new StringBuilder();
      boolean var1 = var10000;

      for(int[] var6 : this.val$aint) {
         if (var2.length() > 0) {
            var2.append(", ");
         }

         var2.append(var6 == null ? "null" : var6.length);
         if (!var1) {
            break;
         }
      }

      return var2.toString();
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
