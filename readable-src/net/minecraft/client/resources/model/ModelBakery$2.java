package net.minecraft.client.resources.model;

import java.util.Set;
import net.minecraft.client.renderer.texture.IIconCreator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

public class ModelBakery$2 implements IIconCreator {
   final Set val$set;
   final ModelBakery this$0;

   ModelBakery$2(ModelBakery var1, Set var2) {
      this.this$0 = var1;
      this.val$set = var2;
   }

   public void registerSprites(TextureMap var1) {
      for(ResourceLocation var4 : client.util.DecompilerRuntime.<ResourceLocation>asIterable(this.val$set)) {
         TextureAtlasSprite var5 = var1.registerSprite(var4);
         this.this$0.sprites.put(var4, var5);
      }

   }
}
