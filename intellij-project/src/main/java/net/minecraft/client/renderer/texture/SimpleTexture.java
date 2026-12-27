package net.minecraft.client.renderer.texture;

import client.minecraft.EmissiveTextures;
import client.minecraft.TextureUtils;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleTexture extends AbstractTexture {
   public static final Logger logger = LogManager.getLogger();
   public final ResourceLocation textureLocation;
   public ResourceLocation C;
   public boolean K;

   public SimpleTexture(ResourceLocation var1) {
      this.textureLocation = var1;
   }

   public void loadTexture(IResourceManager var1) throws IOException {
      this.deleteGlTexture();
      InputStream var3 = null;

      try {
         IResource var4 = var1.getResource(this.textureLocation);
         var3 = var4.getInputStream();
         BufferedImage var5 = TextureUtil.readBufferedImage(var3);
         boolean var6 = false;
         boolean var7 = false;
         if (var4.hasMetadata()) {
            try {
               TextureMetadataSection var8 = (TextureMetadataSection)var4.getMetadata("texture");
               if (var8 != null) {
                  var6 = var8.o();
                  var7 = var8.M();
               }
            } catch (RuntimeException var12) {
               logger.warn("Failed reading metadata of: " + String.valueOf(this.textureLocation), var12);
            }
         }

         if (Config.isShaders()) {
            TextureUtils.uploadBufferedImage(this.getGlTextureId(), var5, var6, var7, var1, this.textureLocation, this.getMultiTexID());
         } else {
            TextureUtil.uploadTextureImageAllocate(this.getGlTextureId(), var5, var6, var7);
         }

         if (EmissiveTextures.isEnabled()) {
            EmissiveTextures.applyEmissiveTexture(this.textureLocation, this);
         }
      } finally {
         if (var3 != null) {
            var3.close();
         }

      }

   }
}
