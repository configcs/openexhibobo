package net.minecraft.client.renderer.texture;

import client.minecraft.Reflector;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class TextureUtil {
   public static final Logger logger = LogManager.getLogger();
   public static final IntBuffer dataBuffer = GLAllocation.createDirectIntBuffer(4194304);
   public static final DynamicTexture missingTexture = new DynamicTexture(16, 16);
   public static final int[] missingTextureData;
   public static final int[] S;
   public static int[] s;

   public static int glGenTextures() {
      return GlStateManager.generateTexture();
   }

   public static void deleteTexture(int var0) {
      GlStateManager.deleteTexture(var0);
   }

   public static int uploadTextureImage(int var0, BufferedImage var1) {
      return uploadTextureImageAllocate(var0, var1, false, false);
   }

   public static void uploadTexture(int var0, int[] var1, int var2, int var3) {
      bindTexture(var0);
      uploadTextureSub(0, var1, var2, var3, 0, 0, false, false, false);
   }

   public static int[][] generateMipmapData(int var0, int var1, int[][] var2) {
      boolean var10000 = TextureManager.y();
      int[][] var4 = new int[var0 + 1][];
      var4[0] = var2[0];
      boolean var3 = var10000;
      if (var0 > 0) {
         boolean var5 = false;
         int var6 = 0;

         while(var6 < var2[0].length) {
            if (var2[0][var6] >> 24 == 0) {
               var5 = true;
               if (var3) {
                  break;
               }
            }

            ++var6;
            if (!var3) {
               break;
            }
         }

         var6 = 1;

         while(var6 <= var0) {
            label62: {
               if (var2[var6] != null) {
                  var4[var6] = var2[var6];
                  if (var3) {
                     break label62;
                  }
               }

               int[] var7 = var4[var6 - 1];
               int[] var8 = new int[var7.length >> 2];
               int var9 = var1 >> var6;
               int var10 = var8.length / var9;
               int var11 = var9 << 1;
               int var12 = 0;

               while(var12 < var9) {
                  int var13 = 0;

                  while(var13 < var10) {
                     int var14 = 2 * (var12 + var13 * var11);
                     var8[var12 + var13 * var9] = a(var7[var14 + 0], var7[var14 + 1], var7[var14 + 0 + var11], var7[var14 + 1 + var11], var5);
                     ++var13;
                     if (!var3) {
                        break;
                     }
                  }

                  ++var12;
                  if (!var3) {
                     break;
                  }
               }

               var4[var6] = var8;
            }

            ++var6;
            if (!var3) {
               break;
            }
         }
      }

      return var4;
   }

   public static int a(int var0, int var1, int var2, int var3, boolean var4) {
      return client.minecraft.TextureUtil.blendColors(var0, var1, var2, var3);
   }

   public static int blendColorComponent(int var0, int var1, int var2, int var3, int var4) {
      float var5 = (float)Math.pow((double)((float)(var0 >> var4 & 255) / 255.0F), 2.2);
      float var6 = (float)Math.pow((double)((float)(var1 >> var4 & 255) / 255.0F), 2.2);
      float var7 = (float)Math.pow((double)((float)(var2 >> var4 & 255) / 255.0F), 2.2);
      float var8 = (float)Math.pow((double)((float)(var3 >> var4 & 255) / 255.0F), 2.2);
      float var9 = (float)Math.pow((double)(var5 + var6 + var7 + var8) * (double)0.25F, 0.45454545454545453);
      return (int)((double)var9 * (double)255.0F);
   }

   public static void uploadTextureMipmap(int[][] var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6) {
      boolean var10000 = TextureManager.y();
      int var8 = 0;
      boolean var7 = var10000;

      while(var8 < var0.length) {
         int[] var9 = var0[var8];
         uploadTextureSub(var8, var9, var1 >> var8, var2 >> var8, var3 >> var8, var4 >> var8, var5, var6, var0.length > 1);
         ++var8;
         if (!var7) {
            break;
         }
      }

   }

   public static void uploadTextureSub(int var0, int[] var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7, boolean var8) {
      int var9 = 4194304 / var2;
      setTextureBlurMipmap(var6, var8);
      setTextureClamped(var7);

      int var10;
      for(int var11 = 0; var11 < var2 * var3; var11 += var2 * var10) {
         int var12 = var11 / var2;
         var10 = Math.min(var9, var3 - var12);
         int var13 = var2 * var10;
         copyToBufferPos(var1, var11, var13);
         GL11.glTexSubImage2D(3553, var0, var4, var5 + var12, var2, var10, 32993, 33639, dataBuffer);
      }

   }

   public static int uploadTextureImageAllocate(int var0, BufferedImage var1, boolean var2, boolean var3) {
      allocateTexture(var0, var1.getWidth(), var1.getHeight());
      return uploadTextureImageSub(var0, var1, 0, 0, var2, var3);
   }

   public static void allocateTexture(int var0, int var1, int var2) {
      allocateTextureImpl(var0, 0, var1, var2);
   }

   public static void allocateTextureImpl(int var0, int var1, int var2, int var3) {
      Class var4 = TextureUtil.class;
      if (Reflector.reflectorClass_51.exists()) {
         var4 = Reflector.reflectorClass_51.getTargetClass();
      }

      synchronized(var4) {
         deleteTexture(var0);
         bindTexture(var0);
      }

      if (var1 >= 0) {
         GL11.glTexParameteri(3553, 33085, var1);
         GL11.glTexParameterf(3553, 33082, 0.0F);
         GL11.glTexParameterf(3553, 33083, (float)var1);
         GL11.glTexParameterf(3553, 34049, 0.0F);
      }

      for(int var5 = 0; var5 <= var1; ++var5) {
         GL11.glTexImage2D(3553, var5, 6408, var2 >> var5, var3 >> var5, 0, 32993, 33639, (IntBuffer)null);
      }

   }

   public static int uploadTextureImageSub(int var0, BufferedImage var1, int var2, int var3, boolean var4, boolean var5) {
      bindTexture(var0);
      uploadTextureImageSubImpl(var1, var2, var3, var4, var5);
      return var0;
   }

   public static void uploadTextureImageSubImpl(BufferedImage var0, int var1, int var2, boolean var3, boolean var4) {
      int var6 = var0.getWidth();
      int var7 = var0.getHeight();
      int var8 = 4194304 / var6;
      int[] var9 = s;
      boolean var10000 = TextureManager.y();
      setTextureBlurred(var3);
      boolean var5 = var10000;
      setTextureClamped(var4);
      int var10 = 0;

      while(var10 < var6 * var7) {
         int var11 = var10 / var6;
         int var12 = Math.min(var8, var7 - var11);
         int var13 = var6 * var12;
         var0.getRGB(0, var11, var6, var12, var9, 0, var6);
         copyToBuffer(var9, var13);
         GL11.glTexSubImage2D(3553, 0, var1, var2 + var11, var6, var12, 32993, 33639, dataBuffer);
         var10 += var6 * var8;
         if (!var5) {
            break;
         }
      }

   }

   public static void setTextureClamped(boolean var0) {
      if (var0) {
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
      } else {
         GL11.glTexParameteri(3553, 10242, 10497);
         GL11.glTexParameteri(3553, 10243, 10497);
      }

   }

   public static void setTextureBlurred(boolean var0) {
      setTextureBlurMipmap(var0, false);
   }

   public static void setTextureBlurMipmap(boolean var0, boolean var1) {
      if (var0) {
         GL11.glTexParameteri(3553, 10241, var1 ? 9987 : 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
      } else {
         int var2 = Config.getMipmapFilter();
         GL11.glTexParameteri(3553, 10241, var1 ? var2 : 9728);
         GL11.glTexParameteri(3553, 10240, 9728);
      }

   }

   public static void copyToBuffer(int[] var0, int var1) {
      copyToBufferPos(var0, 0, var1);
   }

   public static void copyToBufferPos(int[] var0, int var1, int var2) {
      int[] var3 = var0;
      if (Minecraft.getMinecraft().gameSettings.anaglyph) {
         var3 = updateAnaglyph(var0);
      }

      dataBuffer.clear();
      dataBuffer.put(var3, var1, var2);
      dataBuffer.position(0).limit(var2);
   }

   static void bindTexture(int var0) {
      GlStateManager.bindTexture(var0);
   }

   public static int[] readImageData(IResourceManager var0, ResourceLocation var1) throws IOException {
      BufferedImage var2 = readBufferedImage(var0.getResource(var1).getInputStream());
      if (var2 == null) {
         return null;
      } else {
         int var3 = var2.getWidth();
         int var4 = var2.getHeight();
         int[] var5 = new int[var3 * var4];
         var2.getRGB(0, 0, var3, var4, var5, 0, var3);
         return var5;
      }
   }

   public static BufferedImage readBufferedImage(InputStream var0) throws IOException {
      if (var0 == null) {
         return null;
      } else {
         BufferedImage var1;
         try {
            var1 = ImageIO.read(var0);
         } finally {
            IOUtils.closeQuietly(var0);
         }

         return var1;
      }
   }

   public static int[] updateAnaglyph(int[] var0) {
      int[] var1 = new int[var0.length];

      for(int var2 = 0; var2 < var0.length; ++var2) {
         var1[var2] = anaglyphColor(var0[var2]);
      }

      return var1;
   }

   public static int anaglyphColor(int var0) {
      int var1 = var0 >> 24 & 255;
      int var2 = var0 >> 16 & 255;
      int var3 = var0 >> 8 & 255;
      int var4 = var0 & 255;
      int var5 = (var2 * 30 + var3 * 59 + var4 * 11) / 100;
      int var6 = (var2 * 30 + var3 * 70) / 100;
      int var7 = (var2 * 30 + var4 * 70) / 100;
      return var1 << 24 | var5 << 16 | var6 << 8 | var7;
   }

   public static void processPixelValues(int[] var0, int var1, int var2) {
      boolean var10000 = TextureManager.y();
      int[] var4 = new int[var1];
      boolean var3 = var10000;
      int var5 = var2 / 2;
      int var6 = 0;

      while(var6 < var5) {
         System.arraycopy(var0, var6 * var1, var4, 0, var1);
         System.arraycopy(var0, (var2 - 1 - var6) * var1, var0, var6 * var1, var1);
         System.arraycopy(var4, 0, var0, (var2 - 1 - var6) * var1, var1);
         ++var6;
         if (!var3) {
            break;
         }
      }

   }

   static {
      missingTextureData = missingTexture.getTextureData();
      s = new int[4194304];
      int var8 = -16777216;
      int var9 = -524040;
      int[] var10 = new int[]{-524040, -524040, -524040, -524040, -524040, -524040, -524040, -524040};
      int[] var11 = new int[]{-16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216};
      int var12 = var10.length;

      for(int var13 = 0; var13 < 16; ++var13) {
         System.arraycopy(var13 < var12 ? var10 : var11, 0, missingTextureData, 16 * var13, var12);
         System.arraycopy(var13 < var12 ? var11 : var10, 0, missingTextureData, 16 * var13 + var12, var12);
      }

      missingTexture.updateDynamicTexture();
      S = new int[4];
   }
}
