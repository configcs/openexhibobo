package client.util;

import client.minecraft.OrderedProperties;
import client.minecraft.RenderBitsets;
import client.minecraft.optifine.CustomTextureManager;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;
import javax.imageio.ImageIO;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class TextureAnimation {
   public static client.minecraft.TextureAnimation[] textureAnimationArray;
   public static int activeAnimationCount = 0;
   public static int lastFrameCounter = 0;

   public static void resetCache() {
      textureAnimationArray = null;
   }

   public static void reloadAnimations() {
      textureAnimationArray = null;
      activeAnimationCount = 0;
      IResourcePack[] var0 = Config.getResourcePacks();
      textureAnimationArray = computeTextureAnimationArray(var0);
      updateAnimations();
   }

   public static void updateAnimations() {
      if (textureAnimationArray != null && Config.isAnimatedTextures()) {
         int var1 = 0;
         int var2 = 0;
         if (var2 < textureAnimationArray.length) {
            client.minecraft.TextureAnimation var3 = textureAnimationArray[var2];
            var3.updateAnimation();
            if (var3.isActive()) {
               ++var1;
            }

            ++var2;
         }

         var2 = Config.getMinecraft().entityRenderer.frameCounter;
         if (var2 != lastFrameCounter) {
            activeAnimationCount = var1;
            lastFrameCounter = var2;
         }

         if (RenderBitsets.isEnabled()) {
            RenderBitsets.clearBoundTextures();
         }
      }

      activeAnimationCount = 0;
   }

   public static client.minecraft.TextureAnimation[] computeTextureAnimationArray(IResourcePack[] var0) {
      ArrayList var2 = new ArrayList();
      int var3 = 0;
      if (var3 < var0.length) {
         IResourcePack var4 = var0[var3];
         client.minecraft.TextureAnimation[] var5 = getTextureAnimationArrayForIResourcePack(var4);
         if (var5 != null) {
            var2.addAll(Arrays.asList(var5));
         }

         ++var3;
      }

      client.minecraft.TextureAnimation[] var7 = (client.minecraft.TextureAnimation[])var2.toArray(new client.minecraft.TextureAnimation[var2.size()]);
      return var7;
   }

   public static client.minecraft.TextureAnimation[] getTextureAnimationArrayForIResourcePack(IResourcePack var0) {
      String[] var2 = ResourcePackUtil.computeTextArray((IResourcePack)var0, (String)"mcpatcher/anim/", (String)".properties", (String[])null);
      if (var2.length <= 0) {
         return null;
      } else {
         ArrayList var3 = new ArrayList();

         for(int var4 = 0; var4 < var2.length; ++var4) {
            String var5 = var2[var4];
            Config.info("Texture animation: " + var5);

            try {
               ResourceLocation var6 = new ResourceLocation(var5);
               InputStream var7 = var0.getInputStream(var6);
               OrderedProperties var8 = new OrderedProperties();
               ((Properties)var8).load(var7);
               var7.close();
               client.minecraft.TextureAnimation var9 = computeTextureAnimation(var8, var6);
               if (var9 != null) {
                  ResourceLocation var10 = new ResourceLocation(var9.getText_2());
                  if (Config.findResourcePack(var10) != var0) {
                     Config.info("Skipped: " + var5 + ", target texture not loaded from same resource pack");
                  } else {
                     var3.add(var9);
                  }
               }
            } catch (FileNotFoundException var11) {
               Config.warn("File not found: " + var11.getMessage());
            } catch (IOException var12) {
               var12.printStackTrace();
            }
         }

         client.minecraft.TextureAnimation[] var13 = (client.minecraft.TextureAnimation[])var3.toArray(new client.minecraft.TextureAnimation[var3.size()]);
         return var13;
      }
   }

   public static client.minecraft.TextureAnimation computeTextureAnimation(Properties var0, ResourceLocation var1) {
      String var2 = var0.getProperty("from");
      String var3 = var0.getProperty("to");
      int var4 = Config.parseInt(var0.getProperty("x"), -1);
      int var5 = Config.parseInt(var0.getProperty("y"), -1);
      int var6 = Config.parseInt(var0.getProperty("w"), -1);
      int var7 = Config.parseInt(var0.getProperty("h"), -1);
      if (var2 != null && var3 != null) {
         if (var4 >= 0 && var5 >= 0 && var6 >= 0 && var7 >= 0) {
            var2 = var2.trim();
            var3 = var3.trim();
            String var8 = CustomTextureManager.getDirectory(var1.getResourcePath());
            var2 = CustomTextureManager.normalizeResourcePath(var2, var8);
            var3 = CustomTextureManager.normalizeResourcePath(var3, var8);
            byte[] var9 = computeByteValArray(var2, var6);
            if (var9 == null) {
               Config.warn("TextureAnimation: Source texture not found: " + var3);
               return null;
            } else {
               int var10 = var9.length / 4;
               int var11 = var10 / (var6 * var7);
               int var12 = var11 * var6 * var7;
               if (var10 != var12) {
                  Config.warn("TextureAnimation: Source texture has invalid number of frames: " + var2 + ", frames: " + (float)var10 / (float)(var6 * var7));
                  return null;
               } else {
                  ResourceLocation var13 = new ResourceLocation(var3);

                  try {
                     InputStream var14 = Config.getResourceStream(var13);
                     if (var14 == null) {
                        Config.warn("TextureAnimation: Target texture not found: " + var3);
                        return null;
                     } else {
                        BufferedImage var15 = getBufferedImageForInputStream(var14);
                        if (var4 + var6 <= var15.getWidth() && var5 + var7 <= var15.getHeight()) {
                           client.minecraft.TextureAnimation var16 = new client.minecraft.TextureAnimation(var2, var9, var3, var13, var4, var5, var6, var7, var0);
                           return var16;
                        } else {
                           Config.warn("TextureAnimation: Animation coordinates are outside the target texture: " + var3);
                           return null;
                        }
                     }
                  } catch (IOException var17) {
                     Config.warn("TextureAnimation: Target texture not found: " + var3);
                     return null;
                  }
               }
            }
         } else {
            Config.warn("TextureAnimation: Invalid coordinates");
            return null;
         }
      } else {
         Config.warn("TextureAnimation: Source or target texture not specified");
         return null;
      }
   }

   public static byte[] computeByteValArray(String var0, int var1) {
      byte[] var2 = computeByteValArray_2(var0, var1);
      if (var2 == null) {
         var2 = computeByteValArray_2("/anim" + var0, var1);
      }

      return var2;
   }

   public static byte[] computeByteValArray_2(String var0, int var1) {
      GameSettings var3 = Config.getGameSettings();

      try {
         ResourceLocation var4 = new ResourceLocation(var0);
         InputStream var5 = Config.getResourceStream(var4);
         if (var5 == null) {
            return null;
         } else {
            BufferedImage var6 = getBufferedImageForInputStream(var5);
            var5.close();
            if (var6 == null) {
               return null;
            } else {
               if (var1 > 0 && var6.getWidth() != var1) {
                  double var7 = (double)(var6.getHeight() / var6.getWidth());
                  int var9 = (int)((double)var1 * var7);
                  var6 = computeBufferedImage(var6, var1, var9);
               }

               int var21 = var6.getWidth();
               int var8 = var6.getHeight();
               int[] var22 = new int[var21 * var8];
               byte[] var10 = new byte[var21 * var8 * 4];
               var6.getRGB(0, 0, var21, var8, var22, 0, var21);
               int var11 = 0;
               if (var11 < var22.length) {
                  int var12 = var22[var11] >> 24 & 255;
                  int var13 = var22[var11] >> 16 & 255;
                  int var14 = var22[var11] >> 8 & 255;
                  int var15 = var22[var11] & 255;
                  if (var3 != null && var3.anaglyph) {
                     int var16 = (var13 * 30 + var14 * 59 + var15 * 11) / 100;
                     int var17 = (var13 * 30 + var14 * 70) / 100;
                     int var18 = (var13 * 30 + var15 * 70) / 100;
                     var13 = var16;
                     var14 = var17;
                     var15 = var18;
                  }

                  var10[var11 * 4] = (byte)var13;
                  var10[var11 * 4 + 1] = (byte)var14;
                  var10[var11 * 4 + 2] = (byte)var15;
                  var10[var11 * 4 + 3] = (byte)var12;
                  ++var11;
               }

               return var10;
            }
         }
      } catch (FileNotFoundException var19) {
         return null;
      } catch (Exception var20) {
         var20.printStackTrace();
         return null;
      }
   }

   public static BufferedImage getBufferedImageForInputStream(InputStream var0) throws IOException {
      BufferedImage var1 = ImageIO.read(var0);
      var0.close();
      return var1;
   }

   public static BufferedImage computeBufferedImage(BufferedImage var0, int var1, int var2) {
      BufferedImage var3 = new BufferedImage(var1, var2, 2);
      Graphics2D var4 = var3.createGraphics();
      var4.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      var4.drawImage(var0, 0, 0, var1, var2, (ImageObserver)null);
      return var3;
   }

   public static int getAnimationCount() {
      return textureAnimationArray == null ? 0 : textureAnimationArray.length;
   }

   public static int getActiveAnimationCount() {
      return activeAnimationCount;
   }
}
