package net.minecraft.client.renderer.texture;

import client.minecraft.TextureUtils;
import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LayeredTexture extends AbstractTexture {
   public static final Logger logger = LogManager.getLogger();
   public final List layeredTextureNames;
   public ResourceLocation Z;
   public static final String b = "Couldn't load layered image";

   public LayeredTexture(String[] var1) {
      this.layeredTextureNames = Lists.newArrayList(var1);
      if (var1.length > 0 && var1[0] != null) {
         this.Z = new ResourceLocation(var1[0]);
      }

   }

   public void loadTexture(IResourceManager var1) throws IOException {
      this.deleteGlTexture();
      BufferedImage var3 = null;

      try {
         for(String var5 : client.util.DecompilerRuntime.<String>asIterable(this.layeredTextureNames)) {
            if (var5 != null) {
               InputStream var6 = var1.getResource(new ResourceLocation(var5)).getInputStream();
               BufferedImage var7 = TextureUtil.readBufferedImage(var6);
               if (var3 == null) {
                  var3 = new BufferedImage(var7.getWidth(), var7.getHeight(), 2);
               }

               var3.getGraphics().drawImage(var7, 0, 0, (ImageObserver)null);
            }
         }
      } catch (IOException var8) {
         logger.error("Couldn't load layered image", var8);
         return;
      }

      if (Config.isShaders()) {
         TextureUtils.uploadBufferedImage(this.getGlTextureId(), var3, false, false, var1, this.Z, this.getMultiTexID());
      } else {
         TextureUtil.uploadTextureImage(this.getGlTextureId(), var3);
      }

   }
}
