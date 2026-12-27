package net.minecraft.client.renderer.texture;

import client.minecraft.RenderBitsets;
import client.minecraft.Shaders;
import client.minecraft.optifine.CustomTextureManager;
import client.util.VersionCounter;
import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationFrame;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;

public class TextureAtlasSprite {
   public final String iconName;
   public List framesTextureData = Lists.newArrayList();
   public int[][] interpolatedFrameData;
   public AnimationMetadataSection animationMetadata;
   public boolean rotated;
   public int originX;
   public int originY;
   public int width;
   public int height;
   public float minU;
   public float maxU;
   public float minV;
   public float maxV;
   public int frameCounter;
   public int tickCounter;
   public static String locationNameClock = "builtin/clock";
   public static String locationNameCompass = "builtin/compass";
   public int indexInMap = -1;
   public float baseU;
   public float baseV;
   public int g;
   public int sheetHeight;
   public int y = -1;
   public TextureAtlasSprite spriteSingle = null;
   public boolean b = false;
   public int mipmapLevels = 0;
   public TextureAtlasSprite spriteNormal = null;
   public TextureAtlasSprite spriteSpecular = null;
   public boolean isShaded = false;
   public boolean isEmissive = false;
   public TextureAtlasSprite spriteEmissive = null;
   public int animationIndex = -1;
   public boolean animationActive = false;

   public TextureAtlasSprite(String var1, boolean var2) {
      this.iconName = var1;
      this.b = var2;
   }

   public TextureAtlasSprite(String var1) {
      this.iconName = var1;
      if (Config.isTextureFilteringEnhanced()) {
         this.spriteSingle = new TextureAtlasSprite(this.getIconName() + ".spriteSingle", true);
      }

   }

   public static TextureAtlasSprite makeAtlasSprite(ResourceLocation var0) {
      String var1 = var0.toString();
      return (TextureAtlasSprite)(locationNameClock.equals(var1) ? new TextureClock(var1) : (locationNameCompass.equals(var1) ? new TextureCompass(var1) : new TextureAtlasSprite(var1)));
   }

   public static void setLocationNameClock(String var0) {
      locationNameClock = var0;
   }

   public static void setLocationNameCompass(String var0) {
      locationNameCompass = var0;
   }

   public void initSprite(int var1, int var2, int var3, int var4, boolean var5) {
      this.originX = var3;
      this.originY = var4;
      TextureManager.y();
      this.rotated = var5;
      float var7 = (float)((double)0.01F / (double)var1);
      float var8 = (float)((double)0.01F / (double)var2);
      this.minU = (float)var3 / (float)((double)var1) + var7;
      this.maxU = (float)(var3 + this.width) / (float)((double)var1) - var7;
      this.minV = (float)var4 / (float)var2 + var8;
      this.maxV = (float)(var4 + this.height) / (float)var2 - var8;
      this.baseU = Math.min(this.minU, this.maxU);
      this.baseV = Math.min(this.minV, this.maxV);
      if (this.spriteSingle != null) {
         this.spriteSingle.initSprite(this.width, this.height, 0, 0, false);
      }

      if (this.spriteNormal != null) {
         this.spriteNormal.copyFrom(this);
      }

      if (this.spriteSpecular != null) {
         this.spriteSpecular.copyFrom(this);
      }

   }

   public void copyFrom(TextureAtlasSprite var1) {
      this.originX = var1.originX;
      this.originY = var1.originY;
      this.width = var1.width;
      this.height = var1.height;
      this.rotated = var1.rotated;
      this.minU = var1.minU;
      this.maxU = var1.maxU;
      this.minV = var1.minV;
      this.maxV = var1.maxV;
      if (var1 != Config.getTextureMapBlocks().getMissingSprite()) {
         this.indexInMap = var1.indexInMap;
      }

      this.baseU = var1.baseU;
      this.baseV = var1.baseV;
      this.g = var1.g;
      this.sheetHeight = var1.sheetHeight;
      this.y = var1.y;
      this.mipmapLevels = var1.mipmapLevels;
      if (this.spriteSingle != null) {
         this.spriteSingle.initSprite(this.width, this.height, 0, 0, false);
      }

      this.animationIndex = var1.animationIndex;
   }

   public int getOriginX() {
      return this.originX;
   }

   public int getOriginY() {
      return this.originY;
   }

   public int getIconWidth() {
      return this.width;
   }

   public int getIconHeight() {
      return this.height;
   }

   public float getMinU() {
      return this.minU;
   }

   public float getMaxU() {
      return this.maxU;
   }

   public float getInterpolatedU(double var1) {
      float var3 = this.maxU - this.minU;
      return this.minU + var3 * (float)var1 / 16.0F;
   }

   public float getMinV() {
      return this.minV;
   }

   public float getMaxV() {
      return this.maxV;
   }

   public float getInterpolatedV(double var1) {
      float var3 = this.maxV - this.minV;
      return this.minV + var3 * ((float)var1 / 16.0F);
   }

   public String getIconName() {
      return this.iconName;
   }

   public void updateAnimation() {
      boolean var1 = TextureManager.y();
      if (this.animationMetadata != null) {
         this.animationActive = RenderBitsets.isEnabled() ? RenderBitsets.matches(this.animationIndex) : true;
         ++this.tickCounter;
         if (this.tickCounter >= this.animationMetadata.getFrameTimeSingle(this.frameCounter)) {
            int var2 = this.animationMetadata.getFrameIndex(this.frameCounter);
            int var3 = this.animationMetadata.getFrameCount() == 0 ? this.framesTextureData.size() : this.animationMetadata.getFrameCount();
            this.frameCounter = (this.frameCounter + 1) % var3;
            this.tickCounter = 0;
            int var4 = this.animationMetadata.getFrameIndex(this.frameCounter);
            boolean var5 = false;
            boolean var6 = this.b;
            if (!this.animationActive) {
               return;
            }

            if (var2 != var4 && var4 >= 0 && var4 < this.framesTextureData.size()) {
               TextureUtil.uploadTextureMipmap((int[][])this.framesTextureData.get(var4), this.width, this.height, this.originX, this.originY, var5, var6);
            }

            if (var1) {
               return;
            }
         }

         if (this.animationMetadata.isInterpolate()) {
            if (!this.animationActive) {
               return;
            }

            this.updateAnimationInterpolated();
         }
      }

   }

   public void updateAnimationInterpolated() {
      double var2 = (double)1.0F - (double)this.tickCounter / (double)this.animationMetadata.getFrameTimeSingle(this.frameCounter);
      int var4 = this.animationMetadata.getFrameIndex(this.frameCounter);
      int var5 = this.animationMetadata.getFrameCount() == 0 ? this.framesTextureData.size() : this.animationMetadata.getFrameCount();
      int var6 = this.animationMetadata.getFrameIndex((this.frameCounter + 1) % var5);
      if (var4 != var6 && var6 >= 0 && var6 < this.framesTextureData.size()) {
         int[][] var7 = (int[][])this.framesTextureData.get(var4);
         int[][] var8 = (int[][])this.framesTextureData.get(var6);
         if (this.interpolatedFrameData == null || this.interpolatedFrameData.length != var7.length) {
            this.interpolatedFrameData = new int[var7.length][];
         }

         for(int var9 = 0; var9 < var7.length; ++var9) {
            if (this.interpolatedFrameData[var9] == null) {
               this.interpolatedFrameData[var9] = new int[var7[var9].length];
            }

            if (var9 < var8.length && var8[var9].length == var7[var9].length) {
               for(int var10 = 0; var10 < var7[var9].length; ++var10) {
                  int var11 = var7[var9][var10];
                  int var12 = var8[var9][var10];
                  int var13 = (int)((double)((var11 & 16711680) >> 16) * var2 + (double)((var12 & 16711680) >> 16) * ((double)1.0F - var2));
                  int var14 = (int)((double)((var11 & '\uff00') >> 8) * var2 + (double)((var12 & '\uff00') >> 8) * ((double)1.0F - var2));
                  int var15 = (int)((double)(var11 & 255) * var2 + (double)(var12 & 255) * ((double)1.0F - var2));
                  this.interpolatedFrameData[var9][var10] = var11 & -16777216 | var13 << 16 | var14 << 8 | var15;
               }
            }
         }

         TextureUtil.uploadTextureMipmap(this.interpolatedFrameData, this.width, this.height, this.originX, this.originY, false, false);
      }

   }

   public int[][] getFrameTextureData(int var1) {
      return (int[][])this.framesTextureData.get(var1);
   }

   public int getFrameCount() {
      return this.framesTextureData.size();
   }

   public void setIconWidth(int var1) {
      this.width = var1;
      if (this.spriteSingle != null) {
         this.spriteSingle.setIconWidth(this.width);
      }

   }

   public void setIconHeight(int var1) {
      this.height = var1;
      if (this.spriteSingle != null) {
         this.spriteSingle.setIconHeight(this.height);
      }

   }

   public void loadSprite(BufferedImage[] var1, AnimationMetadataSection var2) throws IOException {
      boolean var10000 = TextureManager.y();
      this.resetSprite();
      boolean var3 = var10000;
      int var4 = var1[0].getWidth();
      int var5 = var1[0].getHeight();
      this.width = var4;
      this.height = var5;
      if (this.spriteSingle != null) {
         this.spriteSingle.width = this.width;
         this.spriteSingle.height = this.height;
      }

      int[][] var6 = new int[var1.length][];
      int var7 = 0;

      while(true) {
         if (var7 < var1.length) {
            BufferedImage var8 = var1[var7];
            if (var8 != null) {
               if (this.width >> var7 != var8.getWidth()) {
                  var8 = CustomTextureManager.computeBufferedImage(var8, this.width >> var7);
               }

               if (var7 > 0 && (var8.getWidth() != var4 >> var7 || var8.getHeight() != var5 >> var7)) {
                  throw new RuntimeException(String.format("Unable to load miplevel: %d, image is size: %dx%d, expected %dx%d", var7, var8.getWidth(), var8.getHeight(), var4 >> var7, var5 >> var7));
               }

               var6[var7] = new int[var8.getWidth() * var8.getHeight()];
               var8.getRGB(0, 0, var8.getWidth(), var8.getHeight(), var6[var7], 0, var8.getWidth());
            }

            ++var7;
            if (var3) {
               continue;
            }
         }

         label118: {
            if (var2 == null) {
               if (var5 != var4) {
                  throw new RuntimeException("broken aspect ratio and not an animation");
               }

               this.framesTextureData.add(var6);
               if (var3) {
                  break label118;
               }
            }

            var7 = var5 / var4;
            int var14 = var4;
            int var9 = var4;
            this.height = this.width;
            if (var2.getFrameCount() > 0) {
               for(int var11 : client.util.DecompilerRuntime.<Integer>asIterable(var2.getFrameIndexSet())) {
                  if (var11 >= var7) {
                     throw new RuntimeException("invalid frameindex " + var11);
                  }

                  this.allocateFrameTextureData(var11);
                  this.framesTextureData.set(var11, getFrameTextureData(var6, var14, var9, var11));
                  if (!var3) {
                     break;
                  }
               }

               this.animationMetadata = var2;
               if (var3) {
                  break label118;
               }
            }

            ArrayList var17 = Lists.newArrayList();
            int var19 = 0;

            while(var19 < var7) {
               this.framesTextureData.add(getFrameTextureData(var6, var14, var9, var19));
               var17.add(new AnimationFrame(var19, -1));
               ++var19;
               if (!var3) {
                  break;
               }
            }

            this.animationMetadata = new AnimationMetadataSection(var17, this.width, this.height, var2.getFrameTime(), var2.isInterpolate());
         }

         if (!this.isShaded) {
            if (Config.isShaders()) {
               this.initShaderSprites();
            }

            var7 = 0;

            while(var7 < this.framesTextureData.size()) {
               int[][] var15 = (int[][])this.framesTextureData.get(var7);
               if (var15 != null && !this.iconName.startsWith("minecraft:blocks/leaves_")) {
                  int var16 = 0;

                  while(var16 < var15.length) {
                     int[] var18 = var15[var16];
                     this.fixTransparency(var18);
                     ++var16;
                     if (!var3) {
                        break;
                     }
                  }
               }

               ++var7;
               if (!var3) {
                  break;
               }
            }

            if (this.spriteSingle != null) {
               this.spriteSingle.loadSprite(var1, var2);
            }
         }

         return;
      }
   }

   public void generateMipmaps(int var1) {
      boolean var10000 = TextureManager.y();
      ArrayList var3 = Lists.newArrayList();
      boolean var2 = var10000;
      int var4 = 0;

      while(var4 < this.framesTextureData.size()) {
         int[][] var5 = (int[][])this.framesTextureData.get(var4);
         if (var5 != null) {
            try {
               var3.add(TextureUtil.generateMipmapData(var1, this.width, var5));
            } catch (Throwable var9) {
               CrashReport var7 = CrashReport.makeCrashReport(var9, "Generating mipmaps for frame");
               CrashReportCategory var8 = var7.makeCategory("Frame being iterated");
               var8.addCrashSection("Frame index", var4);
               var8.addCrashSectionCallable("Frame sizes", new TextureAtlasSprite$1(this, var5));
               throw new ReportedException(var7);
            }
         }

         ++var4;
         if (!var2) {
            break;
         }
      }

      this.setFramesTextureData(var3);
      if (this.spriteSingle != null) {
         this.spriteSingle.generateMipmaps(var1);
      }

   }

   public void allocateFrameTextureData(int var1) {
      boolean var2 = TextureManager.y();
      if (this.framesTextureData.size() <= var1) {
         int var3 = this.framesTextureData.size();

         while(var3 <= var1) {
            this.framesTextureData.add((int[][])null);
            ++var3;
            if (!var2) {
               break;
            }
         }
      }

      if (this.spriteSingle != null) {
         this.spriteSingle.allocateFrameTextureData(var1);
      }

   }

   public static int[][] getFrameTextureData(int[][] var0, int var1, int var2, int var3) {
      int[][] var5 = new int[var0.length][];

      for(int var6 = 0; var6 < var0.length; ++var6) {
         int[] var7 = var0[var6];
         if (var7 != null) {
            var5[var6] = new int[(var1 >> var6) * (var2 >> var6)];
            System.arraycopy(var7, var3 * var5[var6].length, var5[var6], 0, var5[var6].length);
         }
      }

      return var5;
   }

   public void clearFramesTextureData() {
      this.framesTextureData.clear();
      if (this.spriteSingle != null) {
         this.spriteSingle.clearFramesTextureData();
      }

   }

   public boolean hasAnimationMetadata() {
      return this.animationMetadata != null;
   }

   public void setFramesTextureData(List var1) {
      this.framesTextureData = var1;
      if (this.spriteSingle != null) {
         this.spriteSingle.setFramesTextureData(var1);
      }

   }

   public void resetSprite() {
      this.animationMetadata = null;
      this.setFramesTextureData(Lists.newArrayList());
      this.frameCounter = 0;
      this.tickCounter = 0;
      if (this.spriteSingle != null) {
         this.spriteSingle.resetSprite();
      }

   }

   public String toString() {
      String var10000 = this.iconName;
      int var10001 = this.framesTextureData.size();
      float var1 = this.maxV;
      float var2 = this.minV;
      float var3 = this.maxU;
      float var4 = this.minU;
      int var5 = this.width;
      int var6 = this.height;
      int var7 = this.originY;
      int var8 = this.originX;
      boolean var9 = this.rotated;
      int var10 = var10001;
      String var11 = var10000;
      return "TextureAtlasSprite{name='" + var11 + "', frameCount=" + var10 + ", rotated=" + var9 + ", x=" + var8 + ", y=" + var7 + ", height=" + var6 + ", width=" + var5 + ", u0=" + var4 + ", u1=" + var3 + ", v0=" + var2 + ", v1=" + var1 + "}";
   }

   public boolean hasCustomLoader(IResourceManager var1, ResourceLocation var2) {
      return false;
   }

   public boolean load(IResourceManager var1, ResourceLocation var2) {
      return true;
   }

   public int getIndexInMap() {
      return this.indexInMap;
   }

   public void setIndexInMap(int var1) {
      this.indexInMap = var1;
   }

   public void assignIndexInMap(VersionCounter var1) {
      if (this.indexInMap < 0) {
         this.indexInMap = var1.getAndIncrement();
      }

   }

   public int getAnimationIndex() {
      return this.animationIndex;
   }

   public void setAnimationIndex(int var1) {
      this.animationIndex = var1;
      if (this.spriteNormal != null) {
         this.spriteNormal.setAnimationIndex(var1);
      }

      if (this.spriteSpecular != null) {
         this.spriteSpecular.setAnimationIndex(var1);
      }

   }

   public boolean isAnimationActive() {
      return this.animationActive;
   }

   public void fixTransparency(int[] var1) {
      boolean var2 = TextureManager.y();
      if (var1 != null) {
         long var3 = 0L;
         long var5 = 0L;
         long var7 = 0L;
         long var9 = 0L;
         int var11 = 0;

         while(var11 < var1.length) {
            int var12 = var1[var11];
            int var13 = var12 >> 24 & 255;
            if (var13 >= 16) {
               int var14 = var12 >> 16 & 255;
               int var15 = var12 >> 8 & 255;
               int var16 = var12 & 255;
               var3 += (long)var14;
               var5 += (long)var15;
               var7 += (long)var16;
               ++var9;
            }

            ++var11;
            if (!var2) {
               break;
            }
         }

         if (var9 > 0L) {
            var11 = (int)(var3 / var9);
            int var19 = (int)(var5 / var9);
            int var20 = (int)(var7 / var9);
            int var21 = var11 << 16 | var19 << 8 | var20;
            int var22 = 0;

            while(var22 < var1.length) {
               int var23 = var1[var22];
               int var17 = var23 >> 24 & 255;
               if (var17 <= 16) {
                  var1[var22] = var21;
               }

               ++var22;
               if (!var2) {
                  break;
               }
            }
         }
      }

   }

   public double getSpriteU16(float var1) {
      float var2 = this.maxU - this.minU;
      return (double)((var1 - this.minU) / var2 * 16.0F);
   }

   public double getSpriteV16(float var1) {
      float var2 = this.maxV - this.minV;
      return (double)((var1 - this.minV) / var2 * 16.0F);
   }

   public void updateSpriteTexture() {
      if (this.y < 0) {
         this.y = TextureUtil.glGenTextures();
         TextureUtil.allocateTextureImpl(this.y, this.mipmapLevels, this.width, this.height);
         CustomTextureManager.applyAnisotropicFiltering();
      }

      CustomTextureManager.bindTexture(this.y);
   }

   public void deleteSpriteTexture() {
      if (this.y >= 0) {
         TextureUtil.deleteTexture(this.y);
         this.y = -1;
      }

   }

   public float toLocalU(float var1) {
      var1 -= this.baseU;
      float var2 = (float)this.g / (float)this.width;
      var1 *= var2;
      return var1;
   }

   public float toLocalV(float var1) {
      var1 -= this.baseV;
      float var2 = (float)this.sheetHeight / (float)this.height;
      var1 *= var2;
      return var1;
   }

   public List copyFramesTextureData() {
      ArrayList var1 = new ArrayList();
      var1.addAll(this.framesTextureData);
      return var1;
   }

   public AnimationMetadataSection getAnimationMetadata() {
      return this.animationMetadata;
   }

   public void setAnimationMetadata(AnimationMetadataSection var1) {
      this.animationMetadata = var1;
   }

   public void initShaderSprites() {
      if (Shaders.configNormalMap) {
         String var1 = this.iconName + "_n";
         ResourceLocation var2 = new ResourceLocation(var1);
         var2 = Config.getTextureMapBlocks().completeResourceLocation(var2);
         if (Config.hasResource(var2)) {
            this.spriteNormal = new TextureAtlasSprite(var1);
            this.spriteNormal.isShaded = true;
            this.spriteNormal.copyFrom(this);
            this.spriteNormal.generateMipmaps(this.mipmapLevels);
         }
      }

      if (Shaders.configSpecularMap) {
         String var3 = this.iconName + "_s";
         ResourceLocation var5 = new ResourceLocation(var3);
         var5 = Config.getTextureMapBlocks().completeResourceLocation(var5);
         if (Config.hasResource(var5)) {
            this.spriteSpecular = new TextureAtlasSprite(var3);
            this.spriteSpecular.isShaded = true;
            this.spriteSpecular.copyFrom(this);
            this.spriteSpecular.generateMipmaps(this.mipmapLevels);
         }
      }

   }
}
