package net.minecraft.client.resources;

import java.io.IOException;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ColorizerGrass;

public class GrassColorReloadListener implements IResourceManagerReloadListener {
   public static final ResourceLocation LOC_GRASS_PNG;

   public void onResourceManagerReload(IResourceManager var1) {
      try {
         ColorizerGrass.setGrassBiomeColorizer(TextureUtil.readImageData(var1, LOC_GRASS_PNG));
      } catch (IOException var3) {
      }

   }

   static {
      String var0 = "textures/colormap/grass.png";
      LOC_GRASS_PNG = new ResourceLocation(var0);
   }
}
