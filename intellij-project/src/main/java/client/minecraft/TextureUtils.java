package client.minecraft;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class TextureUtils {
   public static final int DEFAULT_BUFFER_SIZE = 1048576;
   public static ByteBuffer byteBuffer = BufferUtils.createByteBuffer(4194304);
   public static IntBuffer intBuffer;
   public static int[] valueArray;
   public static final int DEFAULT_SPECULAR_COLOR = 0;
   public static final int DEFAULT_NORMAL_COLOR = -8421377;
   public static final int DEFAULT_CLEAR_COLOR = 0;
   public static Map multiTexMap;

   public static IntBuffer computeIntBuffer(int var0) {
      if (intBuffer.capacity() < var0) {
         int var1 = nextPowerOfTwo(var0);
         byteBuffer = BufferUtils.createByteBuffer(var1 * 4);
         intBuffer = byteBuffer.asIntBuffer();
      }

      return intBuffer;
   }

   public static int[] computeValueArray(int var0) {
      if (valueArray == null) {
         valueArray = new int[1048576];
      }

      if (valueArray.length < var0) {
         valueArray = new int[nextPowerOfTwo(var0)];
      }

      return valueArray;
   }

   public static int nextPowerOfTwo(int var0) {
      int var1 = var0 - 1;
      var1 |= var1 >> 1;
      var1 |= var1 >> 2;
      var1 |= var1 >> 4;
      var1 |= var1 >> 8;
      var1 |= var1 >> 16;
      return var1 + 1;
   }

   public static int getBitLength(int var0) {
      int var1 = 0;
      if ((var0 & -65536) != 0) {
         var1 += 16;
         var0 >>= 16;
      }

      if ((var0 & '\uff00') != 0) {
         var1 += 8;
         var0 >>= 8;
      }

      if ((var0 & 240) != 0) {
         var1 += 4;
         var0 >>= 4;
      }

      if ((var0 & 6) != 0) {
         var1 += 2;
         var0 >>= 2;
      }

      if ((var0 & 2) != 0) {
         ++var1;
      }

      return var1;
   }

   public static IntBuffer computeIntBuffer(int var0, int var1) {
      int[] var2 = computeValueArray(var0);
      IntBuffer var3 = computeIntBuffer(var0);
      Arrays.fill(valueArray, 0, var0, var1);
      intBuffer.put(valueArray, 0, var0);
      return intBuffer;
   }

   public static int[] computeValueArray_2(int var0) {
      int[] var1 = new int[var0 * 3];
      Arrays.fill(var1, 0, var0, 0);
      Arrays.fill(var1, var0, var0 * 2, -8421377);
      Arrays.fill(var1, var0 * 2, var0 * 3, 0);
      return var1;
   }

   public static int[] computeValueArray(int var0, int var1) {
      int[] var2 = new int[var0 * 3];
      Arrays.fill(var2, 0, var0, var1);
      Arrays.fill(var2, var0, var0 * 2, -8421377);
      Arrays.fill(var2, var0 * 2, var0 * 3, 0);
      return var2;
   }

   public static MultiTexID getMultiTexIDForAbstractTexture(AbstractTexture var0) {
      MultiTexID var1 = var0.r;
      if (var1 == null) {
         int var2 = var0.getGlTextureId();
         var1 = (MultiTexID)multiTexMap.get(var2);
         if (var1 == null) {
            var1 = new MultiTexID(var2, GL11.glGenTextures(), GL11.glGenTextures());
            multiTexMap.put(var2, var1);
         }

         var0.r = var1;
      }

      return var1;
   }

   public static void deleteMultiTex(AbstractTexture var0, int var1) {
      MultiTexID var2 = var0.r;
      if (var2 != null) {
         var0.r = null;
         multiTexMap.remove(var2.baseTexture);
         GlStateManager.deleteTexture(var2.normalTexture);
         GlStateManager.deleteTexture(var2.specularTexture);
         if (var2.baseTexture != var1) {
            ShadersLogger.warn("Error : MultiTexID.base mismatch: " + var2.baseTexture + ", texid: " + var1);
            GlStateManager.deleteTexture(var2.baseTexture);
         }
      }

   }

   public static void bindMultiTex(int var0, int var1) {
      if (Shaders.isRenderingWorld && GlStateManager.getActiveTextureUnit() == 33984) {
         GlStateManager.setActiveTexture(33986);
         GlStateManager.bindTexture(var0);
         GlStateManager.setActiveTexture(33987);
         GlStateManager.bindTexture(var1);
         GlStateManager.setActiveTexture(33984);
      }

   }

   public static void processMultiTexID(MultiTexID var0) {
      bindMultiTex(var0.normalTexture, var0.specularTexture);
   }

   public static void bindMultiTex(int var0, int var1, int var2) {
      if (Shaders.isRenderingWorld && GlStateManager.getActiveTextureUnit() == 33984) {
         GlStateManager.setActiveTexture(33986);
         GlStateManager.bindTexture(var1);
         GlStateManager.setActiveTexture(33987);
         GlStateManager.bindTexture(var2);
         GlStateManager.setActiveTexture(33984);
      }

      GlStateManager.bindTexture(var0);
   }

   public static void processMultiTexID_2(MultiTexID var0) {
      if (Shaders.isRenderingWorld && GlStateManager.getActiveTextureUnit() == 33984) {
         if (Shaders.configNormalMap) {
            GlStateManager.setActiveTexture(33986);
            GlStateManager.bindTexture(var0.normalTexture);
         }

         if (Shaders.configSpecularMap) {
            GlStateManager.setActiveTexture(33987);
            GlStateManager.bindTexture(var0.specularTexture);
         }

         GlStateManager.setActiveTexture(33984);
      }

      GlStateManager.bindTexture(var0.baseTexture);
   }

   public static void processITextureObject(ITextureObject var0) {
      int var2 = var0.getGlTextureId();
      processMultiTexID_2(var0.getMultiTexID());
      if (GlStateManager.getActiveTextureUnit() == 33984) {
         int var3 = Shaders.atlasSizeX;
         int var4 = Shaders.atlasSizeY;
         if (var0 instanceof TextureMap) {
            Shaders.atlasSizeX = ((TextureMap)var0).b;
            Shaders.atlasSizeY = ((TextureMap)var0).y;
         } else {
            Shaders.atlasSizeX = 0;
            Shaders.atlasSizeY = 0;
         }

         if (Shaders.atlasSizeX != var3 || Shaders.atlasSizeY != var4) {
            Shaders.shaderUniform2i_4.setValue(Shaders.atlasSizeX, Shaders.atlasSizeY);
         }
      }

   }

   public static void bindMultiTexById(int var0) {
      MultiTexID var1 = (MultiTexID)multiTexMap.get(var0);
      processMultiTexID_2(var1);
   }

   public static void allocateDynamicTexture(int var0, int var1, int var2, DynamicTexture var3) {
      MultiTexID var4 = var3.getMultiTexID();
      int[] var5 = var3.getTextureData();
      int var6 = var1 * var2;
      Arrays.fill(var5, var6, var6 * 2, -8421377);
      Arrays.fill(var5, var6 * 2, var6 * 3, 0);
      net.minecraft.client.renderer.texture.TextureUtil.allocateTexture(var4.baseTexture, var1, var2);
      net.minecraft.client.renderer.texture.TextureUtil.setTextureBlurMipmap(false, false);
      net.minecraft.client.renderer.texture.TextureUtil.setTextureClamped(false);
      net.minecraft.client.renderer.texture.TextureUtil.allocateTexture(var4.normalTexture, var1, var2);
      net.minecraft.client.renderer.texture.TextureUtil.setTextureBlurMipmap(false, false);
      net.minecraft.client.renderer.texture.TextureUtil.setTextureClamped(false);
      net.minecraft.client.renderer.texture.TextureUtil.allocateTexture(var4.specularTexture, var1, var2);
      net.minecraft.client.renderer.texture.TextureUtil.setTextureBlurMipmap(false, false);
      net.minecraft.client.renderer.texture.TextureUtil.setTextureClamped(false);
      GlStateManager.bindTexture(var4.baseTexture);
   }

   public static void uploadDynamicTexture(int var0, int[] var1, int var2, int var3, DynamicTexture var4) {
      MultiTexID var5 = var4.getMultiTexID();
      GlStateManager.bindTexture(var5.baseTexture);
      uploadTextureData(var1, var2, var3, 0, 0, 0);
      GlStateManager.bindTexture(var5.normalTexture);
      uploadTextureData(var1, var2, var3, 0, 0, 1);
      GlStateManager.bindTexture(var5.specularTexture);
      uploadTextureData(var1, var2, var3, 0, 0, 2);
      GlStateManager.bindTexture(var5.baseTexture);
   }

   public static void uploadTextureData(int[] var0, int var1, int var2, int var3, int var4, int var5) {
      int var6 = var1 * var2;
      IntBuffer var7 = computeIntBuffer(var6);
      var7.clear();
      int var8 = var5 * var6;
      if (var0.length >= var8 + var6) {
         var7.put(var0, var8, var6).position(0).limit(var6);
         GL11.glTexSubImage2D(3553, 0, var3, var4, var1, var2, 32993, 33639, var7);
         var7.clear();
      }

   }

   public static ITextureObject getITextureObject() {
      DynamicTexture var0 = new DynamicTexture(1, 1);
      var0.getTextureData()[0] = -1;
      var0.updateDynamicTexture();
      return var0;
   }

   public static void allocateTextureMap(int var0, int var1, int var2, int var3, Stitcher var4, TextureMap var5) {
      ShadersLogger.info("allocateTextureMap " + var1 + " " + var2 + " " + var3 + " ");
      var5.b = var2;
      var5.y = var3;
      MultiTexID var6 = getMultiTexIDForAbstractTexture(var5);
      net.minecraft.client.renderer.texture.TextureUtil.allocateTextureImpl(var6.baseTexture, var1, var2, var3);
      if (Shaders.configNormalMap) {
         net.minecraft.client.renderer.texture.TextureUtil.allocateTextureImpl(var6.normalTexture, var1, var2, var3);
      }

      if (Shaders.configSpecularMap) {
         net.minecraft.client.renderer.texture.TextureUtil.allocateTextureImpl(var6.specularTexture, var1, var2, var3);
      }

      GlStateManager.bindTexture(var0);
   }

   public static void uploadTextureMap(TextureMap var0, String var1, int[][] var2, int var3, int var4, int var5, int var6, boolean var7, boolean var8) {
      MultiTexID var9 = var0.r;
      net.minecraft.client.renderer.texture.TextureUtil.uploadTextureMipmap(var2, var3, var4, var5, var6, var7, var8);
      boolean var10 = false;
      if (Shaders.configNormalMap) {
         int[][] var11 = computeValueMatrix(var0, var1 + "_n", var3, var4, var2.length, var10, -8421377);
         GlStateManager.bindTexture(var9.normalTexture);
         net.minecraft.client.renderer.texture.TextureUtil.uploadTextureMipmap(var11, var3, var4, var5, var6, var7, var8);
      }

      if (Shaders.configSpecularMap) {
         int[][] var12 = computeValueMatrix(var0, var1 + "_s", var3, var4, var2.length, var10, 0);
         GlStateManager.bindTexture(var9.specularTexture);
         net.minecraft.client.renderer.texture.TextureUtil.uploadTextureMipmap(var12, var3, var4, var5, var6, var7, var8);
      }

      GlStateManager.bindTexture(var9.baseTexture);
   }

   public static int[][] computeValueMatrix(TextureMap var0, String var1, int var2, int var3, int var4, boolean var5, int var6) {
      MultiTexID var7 = var0.r;
      int[][] var8 = new int[var4][];
      int[] var9;
      var8[0] = var9 = new int[var2 * var3];
      boolean var10 = false;
      BufferedImage var11 = getBufferedImageForResourceLocation(var0.completeResourceLocation(new ResourceLocation(var1)));
      if (var11 != null) {
         int var12 = var11.getWidth();
         int var13 = var11.getHeight();
         if (var12 + (var5 ? 16 : 0) == var2) {
            var10 = true;
            var11.getRGB(0, 0, var12, var12, var9, 0, var12);
         }
      }

      if (!var10) {
         Arrays.fill(var9, var6);
      }

      GlStateManager.bindTexture(var7.specularTexture);
      var8 = computeValueMatrix(var8.length - 1, var2, var8);
      return var8;
   }

   public static BufferedImage getBufferedImageForResourceLocation(ResourceLocation var0) {
      try {
         if (!Config.hasResource(var0)) {
            return null;
         } else {
            InputStream var1 = Config.getResourceStream(var0);
            if (var1 == null) {
               return null;
            } else {
               BufferedImage var2 = ImageIO.read(var1);
               var1.close();
               return var2;
            }
         }
      } catch (IOException var3) {
         return null;
      }
   }

   public static int[][] computeValueMatrix(int var0, int var1, int[][] var2) {
      for(int var4 = 1; var4 <= var0; ++var4) {
         if (var2[var4] == null) {
            int var5 = var1 >> var4;
            int var6 = var5 * 2;
            int[] var7 = var2[var4 - 1];
            int[] var8 = var2[var4] = new int[var5 * var5];

            for(int var9 = 0; var9 < var5; ++var9) {
               for(int var10 = 0; var10 < var5; ++var10) {
                  int var11 = var9 * 2 * var6 + var10 * 2;
                  var8[var9 * var5 + var10] = averageColors(var7[var11], var7[var11 + 1], var7[var11 + var6], var7[var11 + var6 + 1]);
               }
            }
         }
      }

      return var2;
   }

   public static void uploadMipmapLayers(int[][] var0, int var1, int var2, int var3, int var4, int var5) {
      int var7 = var1 * var2;
      IntBuffer var8 = computeIntBuffer(var7);
      int var9 = var0.length;
      int var10 = 0;
      int var11 = var1;
      int var12 = var2;
      int var13 = var3;

      for(int var14 = var4; var11 > 0 && var12 > 0 && var10 < var9; ++var10) {
         int var15 = var11 * var12;
         int[] var16 = var0[var10];
         var8.clear();
         if (var16.length >= var15 * (var5 + 1)) {
            var8.put(var16, var15 * var5, var15).position(0).limit(var15);
            GL11.glTexSubImage2D(3553, var10, var13, var14, var11, var12, 32993, 33639, var8);
         }

         var11 >>= 1;
         var12 >>= 1;
         var13 >>= 1;
         var14 >>= 1;
      }

      var8.clear();
   }

   public static int blendColors(int var0, int var1, int var2, int var3) {
      int var5 = var0 >>> 24 & 255;
      int var6 = var1 >>> 24 & 255;
      int var7 = var2 >>> 24 & 255;
      int var8 = var3 >>> 24 & 255;
      int var9 = var5 + var6 + var7 + var8;
      int var10 = (var9 + 2) / 4;
      int var11;
      if (var9 != 0) {
         var11 = var9;
      } else {
         var11 = 4;
         var5 = 1;
         var6 = 1;
         var7 = 1;
         var8 = 1;
      }

      int var12 = (var11 + 1) / 2;
      int var13 = var10 << 24 | ((var0 >>> 16 & 255) * var5 + (var1 >>> 16 & 255) * var6 + (var2 >>> 16 & 255) * var7 + (var3 >>> 16 & 255) * var8 + var12) / var11 << 16 | ((var0 >>> 8 & 255) * var5 + (var1 >>> 8 & 255) * var6 + (var2 >>> 8 & 255) * var7 + (var3 >>> 8 & 255) * var8 + var12) / var11 << 8 | ((var0 >>> 0 & 255) * var5 + (var1 >>> 0 & 255) * var6 + (var2 >>> 0 & 255) * var7 + (var3 >>> 0 & 255) * var8 + var12) / var11 << 0;
      return var13;
   }

   public static int averageColors(int var0, int var1, int var2, int var3) {
      int var4 = ((var0 >>> 24 & 255) + (var1 >>> 24 & 255) + (var2 >>> 24 & 255) + (var3 >>> 24 & 255) + 2) / 4 << 24 | ((var0 >>> 16 & 255) + (var1 >>> 16 & 255) + (var2 >>> 16 & 255) + (var3 >>> 16 & 255) + 2) / 4 << 16 | ((var0 >>> 8 & 255) + (var1 >>> 8 & 255) + (var2 >>> 8 & 255) + (var3 >>> 8 & 255) + 2) / 4 << 8 | ((var0 >>> 0 & 255) + (var1 >>> 0 & 255) + (var2 >>> 0 & 255) + (var3 >>> 0 & 255) + 2) / 4 << 0;
      return var4;
   }

   public static void generateMipmaps(int[] var0, int var1, int var2, int var3) {
      Math.min(var2, var3);
      int var5 = var1;
      int var6 = var2;
      int var7 = var3;
      int var8 = 0;
      int var9 = 0;
      int var10 = 0;

      int var11;
      for(var11 = 0; var6 > 1 && var7 > 1; var5 = var8) {
         var8 = var5 + var6 * var7;
         var9 = var6 / 2;
         var10 = var7 / 2;

         for(int var12 = 0; var12 < var10; ++var12) {
            int var13 = var8 + var12 * var9;
            int var14 = var5 + var12 * 2 * var6;

            for(int var15 = 0; var15 < var9; ++var15) {
               var0[var13 + var15] = blendColors(var0[var14 + var15 * 2], var0[var14 + var15 * 2 + 1], var0[var14 + var6 + var15 * 2], var0[var14 + var6 + var15 * 2 + 1]);
            }
         }

         ++var11;
         var6 = var9;
         var7 = var10;
      }

      while(var11 > 0) {
         --var11;
         var6 = var2 >> var11;
         var7 = var3 >> var11;
         var5 = var8 - var6 * var7;
         int var20 = var5;

         for(int var21 = 0; var21 < var7; ++var21) {
            for(int var22 = 0; var22 < var6; ++var22) {
               if (var0[var20] == 0) {
                  var0[var20] = var0[var8 + var21 / 2 * var9 + var22 / 2] & 16777215;
               }

               ++var20;
            }
         }

         var8 = var5;
         var9 = var6;
      }

   }

   public static void generateMipmapsAverage(int[] var0, int var1, int var2, int var3) {
      Math.min(var2, var3);
      int var5 = var1;
      int var6 = var2;
      int var7 = var3;
      int var8 = 0;
      int var9 = 0;
      int var10 = 0;

      int var11;
      for(var11 = 0; var6 > 1 && var7 > 1; var5 = var8) {
         var8 = var5 + var6 * var7;
         var9 = var6 / 2;
         var10 = var7 / 2;

         for(int var12 = 0; var12 < var10; ++var12) {
            int var13 = var8 + var12 * var9;
            int var14 = var5 + var12 * 2 * var6;

            for(int var15 = 0; var15 < var9; ++var15) {
               var0[var13 + var15] = averageColors(var0[var14 + var15 * 2], var0[var14 + var15 * 2 + 1], var0[var14 + var6 + var15 * 2], var0[var14 + var6 + var15 * 2 + 1]);
            }
         }

         ++var11;
         var6 = var9;
         var7 = var10;
      }

      while(var11 > 0) {
         --var11;
         var6 = var2 >> var11;
         var7 = var3 >> var11;
         var5 = var8 - var6 * var7;
         int var20 = var5;

         for(int var21 = 0; var21 < var7; ++var21) {
            for(int var22 = 0; var22 < var6; ++var22) {
               if (var0[var20] == 0) {
                  var0[var20] = var0[var8 + var21 / 2 * var9 + var22 / 2] & 16777215;
               }

               ++var20;
            }
         }

         var8 = var5;
         var9 = var6;
      }

   }

   public static boolean matches(int[] var0, int var1, int var2) {
      int var4 = var1 * var2;
      if (var0[0] >>> 24 == 255 && var0[var4 - 1] == 0) {
         return true;
      } else {
         for(int var5 = 0; var5 < var4; ++var5) {
            int var6 = var0[var5] >>> 24;
            if (var6 != 0 && var6 != 255) {
               return true;
            }
         }

         return false;
      }
   }

   public static void copyTextureLevels(int[] var0, int var1, int var2, int var3, int var4) {
      int var6 = 0;
      int var7 = var1;
      int var8 = var2;
      int var9 = var3;

      for(int var10 = var4; var7 > 0 && var8 > 0; var10 /= 2) {
         GL11.glCopyTexSubImage2D(3553, var6, var9, var10, 0, 0, var7, var8);
         ++var6;
         var7 /= 2;
         var8 /= 2;
         var9 /= 2;
      }

   }

   public static void uploadMultiTex(MultiTexID var0, int[] var1, int var2, int var3, boolean var4, boolean var5) {
      int var6 = var4 ? 9729 : 9728;
      int var7 = var5 ? '脯' : 10497;
      int var8 = var2 * var3;
      IntBuffer var9 = computeIntBuffer(var8);
      var9.clear();
      var9.put(var1, 0, var8).position(0).limit(var8);
      GlStateManager.bindTexture(var0.baseTexture);
      GL11.glTexImage2D(3553, 0, 6408, var2, var3, 0, 32993, 33639, var9);
      GL11.glTexParameteri(3553, 10241, var6);
      GL11.glTexParameteri(3553, 10240, var6);
      GL11.glTexParameteri(3553, 10242, var7);
      GL11.glTexParameteri(3553, 10243, var7);
      var9.put(var1, var8, var8).position(0).limit(var8);
      GlStateManager.bindTexture(var0.normalTexture);
      GL11.glTexImage2D(3553, 0, 6408, var2, var3, 0, 32993, 33639, var9);
      GL11.glTexParameteri(3553, 10241, var6);
      GL11.glTexParameteri(3553, 10240, var6);
      GL11.glTexParameteri(3553, 10242, var7);
      GL11.glTexParameteri(3553, 10243, var7);
      var9.put(var1, var8 * 2, var8).position(0).limit(var8);
      GlStateManager.bindTexture(var0.specularTexture);
      GL11.glTexImage2D(3553, 0, 6408, var2, var3, 0, 32993, 33639, var9);
      GL11.glTexParameteri(3553, 10241, var6);
      GL11.glTexParameteri(3553, 10240, var6);
      GL11.glTexParameteri(3553, 10242, var7);
      GL11.glTexParameteri(3553, 10243, var7);
      GlStateManager.bindTexture(var0.baseTexture);
   }

   public static void uploadMultiTexRegion(MultiTexID var0, int[] var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7) {
      int var8 = var2 * var3;
      IntBuffer var9 = computeIntBuffer(var8);
      var9.clear();
      var9.put(var1, 0, var8);
      var9.position(0).limit(var8);
      GlStateManager.bindTexture(var0.baseTexture);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GL11.glTexSubImage2D(3553, 0, var4, var5, var2, var3, 32993, 33639, var9);
      if (var1.length == var8 * 3) {
         var9.clear();
         var9.put(var1, var8, var8).position(0);
         var9.position(0).limit(var8);
      }

      GlStateManager.bindTexture(var0.normalTexture);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GL11.glTexSubImage2D(3553, 0, var4, var5, var2, var3, 32993, 33639, var9);
      if (var1.length == var8 * 3) {
         var9.clear();
         var9.put(var1, var8 * 2, var8);
         var9.position(0).limit(var8);
      }

      GlStateManager.bindTexture(var0.specularTexture);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10242, 10497);
      GL11.glTexParameteri(3553, 10243, 10497);
      GL11.glTexSubImage2D(3553, 0, var4, var5, var2, var3, 32993, 33639, var9);
      GlStateManager.setActiveTexture(33984);
   }

   public static ResourceLocation computeResourceLocation(ResourceLocation var0, String var1) {
      if (var0 == null) {
         return null;
      } else {
         String var2 = var0.getResourcePath();
         String[] var3 = var2.split(".png");
         String var4 = var3[0];
         return new ResourceLocation(var0.C(), var4 + "_" + var1 + ".png");
      }
   }

   public static void updateMultiTexMaps(IResourceManager var0, ResourceLocation var1, int var2, int var3, int[] var4) {
      if (Shaders.configNormalMap) {
         updateMultiTexMap(var0, computeResourceLocation(var1, "n"), var2, var3, var4, var2 * var3, -8421377);
      }

      if (Shaders.configSpecularMap) {
         updateMultiTexMap(var0, computeResourceLocation(var1, "s"), var2, var3, var4, var2 * var3 * 2, 0);
      }

   }

   public static void updateMultiTexMap(IResourceManager var0, ResourceLocation var1, int var2, int var3, int[] var4, int var5, int var6) {
      if (!isIResourceManager(var0, var1, var2, var3, var4, var5)) {
         Arrays.fill(var4, var5, var5 + var2 * var3, var6);
      }

   }

   public static boolean isIResourceManager(IResourceManager var0, ResourceLocation var1, int var2, int var3, int[] var4, int var5) {
      if (var1 == null) {
         return false;
      } else {
         try {
            IResource var6 = var0.getResource(var1);
            BufferedImage var7 = ImageIO.read(var6.getInputStream());
            if (var7 == null) {
               return false;
            } else if (var7.getWidth() == var2 && var7.getHeight() == var3) {
               var7.getRGB(0, 0, var2, var3, var4, var5, var2);
               return true;
            } else {
               return false;
            }
         } catch (IOException var8) {
            return false;
         }
      }
   }

   public static int uploadBufferedImage(int var0, BufferedImage var1, boolean var2, boolean var3, IResourceManager var4, ResourceLocation var5, MultiTexID var6) {
      int var7 = var1.getWidth();
      int var8 = var1.getHeight();
      int var9 = var7 * var8;
      int[] var10 = computeValueArray(var9 * 3);
      var1.getRGB(0, 0, var7, var8, var10, 0, var7);
      updateMultiTexMaps(var4, var5, var7, var8, var10);
      uploadMultiTex(var6, var10, var7, var8, var2, var3);
      return var0;
   }

   public static void generateMipmapsNoop(int[] var0, int var1, int var2, int var3) {
   }

   public static int blendColors(int var0, int var1, int var2) {
      int var3 = 255 - var2;
      return ((var0 >>> 24 & 255) * var2 + (var1 >>> 24 & 255) * var3) / 255 << 24 | ((var0 >>> 16 & 255) * var2 + (var1 >>> 16 & 255) * var3) / 255 << 16 | ((var0 >>> 8 & 255) * var2 + (var1 >>> 8 & 255) * var3) / 255 << 8 | ((var0 >>> 0 & 255) * var2 + (var1 >>> 0 & 255) * var3) / 255 << 0;
   }

   public static void loadLayeredTexture(LayeredTexture var0, IResourceManager var1, List var2) {
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;
      int[] var7 = null;

      for(Object var9 : var2) {
         String var10 = (String)var9;
         if (var10 != null) {
            try {
               ResourceLocation var11 = new ResourceLocation(var10);
               InputStream var12 = var1.getResource(var11).getInputStream();
               BufferedImage var13 = ImageIO.read(var12);
               if (var6 == 0) {
                  var4 = var13.getWidth();
                  var5 = var13.getHeight();
                  var6 = var4 * var5;
                  var7 = computeValueArray(var6, 0);
               }

               int[] var14 = computeValueArray(var6 * 3);
               var13.getRGB(0, 0, var4, var5, var14, 0, var4);
               updateMultiTexMaps(var1, var11, var4, var5, var14);

               for(int var15 = 0; var15 < var6; ++var15) {
                  int var16 = var14[var15] >>> 24 & 255;
                  var7[var6 * 0 + var15] = blendColors(var14[var6 * 0 + var15], var7[var6 * 0 + var15], var16);
                  var7[var6 * 1 + var15] = blendColors(var14[var6 * 1 + var15], var7[var6 * 1 + var15], var16);
                  var7[var6 * 2 + var15] = blendColors(var14[var6 * 2 + var15], var7[var6 * 2 + var15], var16);
               }
            } catch (IOException var17) {
               var17.printStackTrace();
            }
         }
      }

      uploadMultiTex(var0.getMultiTexID(), var7, var4, var5, false, false);
   }

   public static void updateTextureFilters() {
      TextureManager var0 = Minecraft.getMinecraft().getTextureManager();
      ITextureObject var1 = var0.getTexture(TextureMap.locationBlocksTexture);
      if (var1 != null) {
         MultiTexID var2 = var1.getMultiTexID();
         GlStateManager.bindTexture(var2.baseTexture);
         GL11.glTexParameteri(3553, 10241, Shaders.valueArray_2[Shaders.configTexMinFilB]);
         GL11.glTexParameteri(3553, 10240, Shaders.valueArray_3[Shaders.configTexMagFilB]);
         GlStateManager.bindTexture(var2.normalTexture);
         GL11.glTexParameteri(3553, 10241, Shaders.valueArray_2[Shaders.configTexMinFilN]);
         GL11.glTexParameteri(3553, 10240, Shaders.valueArray_3[Shaders.configTexMagFilN]);
         GlStateManager.bindTexture(var2.specularTexture);
         GL11.glTexParameteri(3553, 10241, Shaders.valueArray_2[Shaders.configTexMinFilS]);
         GL11.glTexParameteri(3553, 10240, Shaders.valueArray_3[Shaders.configTexMagFilS]);
         GlStateManager.bindTexture(0);
      }

   }

   public static int[][] computeValueMatrix(int[][] var0, int var1, int var2, int var3) {
      int var5 = var0.length;
      int[][] var6 = new int[var5][];

      for(int var7 = 0; var7 < var5; ++var7) {
         int[] var8 = var0[var7];
         if (var8 != null) {
            int var9 = (var1 >> var7) * (var2 >> var7);
            int[] var10 = new int[var9 * 3];
            var6[var7] = var10;
            int var11 = var8.length / 3;
            int var12 = var9 * var3;
            int var13 = 0;
            System.arraycopy(var8, var12, var10, var13, var9);
            var12 += var11;
            var13 += var9;
            System.arraycopy(var8, var12, var10, var13, var9);
            var12 += var11;
            var13 += var9;
            System.arraycopy(var8, var12, var10, var13, var9);
         }
      }

      return var6;
   }

   public static int[][] computeValueMatrix(TextureAtlasSprite var0, int[][] var1, int var2, int var3) {
      boolean var4 = true;
      return var1;
   }

   public static void updateSpriteMipmapsNoop(TextureAtlasSprite var0, int[] var1) {
   }

   static {
      intBuffer = byteBuffer.asIntBuffer();
      valueArray = new int[1048576];
      multiTexMap = new HashMap();
   }
}
