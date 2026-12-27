package net.minecraft.client.renderer.texture;

import client.minecraft.TextureUtils;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LayeredColorMaskTexture extends AbstractTexture {
   public static final Logger LOG = LogManager.getLogger();
   public final ResourceLocation textureLocation;
   public final List w;
   public final List o;
   public static final String a = "Couldn't load layered image";

   public LayeredColorMaskTexture(ResourceLocation var1, List var2, List var3) {
      this.textureLocation = var1;
      this.w = var2;
      this.o = var3;
   }

   public void loadTexture(IResourceManager var1) throws IOException {
      this.deleteGlTexture();

      BufferedImage var3;
      try {
         BufferedImage var4 = TextureUtil.readBufferedImage(var1.getResource(this.textureLocation).getInputStream());
         int var5 = var4.getType();
         if (var5 == 0) {
            var5 = 6;
         }

         var3 = new BufferedImage(var4.getWidth(), var4.getHeight(), var5);
         Graphics var6 = var3.getGraphics();
         var6.drawImage(var4, 0, 0, (ImageObserver)null);

         for(int var7 = 0; var7 < 17 && var7 < this.w.size() && var7 < this.o.size(); ++var7) {
            String var8 = (String)this.w.get(var7);
            MapColor var9 = ((EnumDyeColor)this.o.get(var7)).getMapColor();
            if (var8 != null) {
               InputStream var10 = var1.getResource(new ResourceLocation(var8)).getInputStream();
               BufferedImage var11 = TextureUtil.readBufferedImage(var10);
               if (var11.getWidth() == var3.getWidth() && var11.getHeight() == var3.getHeight() && var11.getType() == 6) {
                  for(int var12 = 0; var12 < var11.getHeight(); ++var12) {
                     for(int var13 = 0; var13 < var11.getWidth(); ++var13) {
                        int var14 = var11.getRGB(var13, var12);
                        if ((var14 & -16777216) != 0) {
                           int var15 = (var14 & 16711680) << 8 & -16777216;
                           int var16 = var4.getRGB(var13, var12);
                           int var17 = MathHelper.multiplyRgb(var16, var9.colorValue) & 16777215;
                           var11.setRGB(var13, var12, var15 | var17);
                        }
                     }
                  }

                  var3.getGraphics().drawImage(var11, 0, 0, (ImageObserver)null);
               }
            }
         }
      } catch (IOException var18) {
         LOG.error("Couldn't load layered image", var18);
         return;
      }

      if (Config.isShaders()) {
         TextureUtils.uploadBufferedImage(this.getGlTextureId(), var3, false, false, var1, this.textureLocation, this.getMultiTexID());
      } else {
         TextureUtil.uploadTextureImage(this.getGlTextureId(), var3);
      }

   }
}
