package net.minecraft.client.renderer.texture;

import client.minecraft.BetterGrass;
import client.minecraft.BlockModelRenderer;
import client.minecraft.CustomItems;
import client.minecraft.EmissiveTextures;
import client.minecraft.Reflector;
import client.minecraft.ReflectorForge;
import client.minecraft.RenderBitsets;
import client.minecraft.TextureUtils;
import client.minecraft.optifine.CustomTextureManager;
import client.util.VersionCounter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.StitcherException;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TextureMap extends AbstractTexture implements ITickableTextureObject {
   public static boolean ENABLE_SKIP = true;
   public static final Logger logger;
   public static final ResourceLocation LOCATION_MISSING_TEXTURE;
   public static final ResourceLocation locationBlocksTexture;
   public final List listAnimatedSprites;
   public final Map mapRegisteredSprites;
   public final Map mapUploadedSprites;
   public final String basePath;
   public final IIconCreator iconCreator;
   public int mipmapLevels;
   public final TextureAtlasSprite missingImage;
   public boolean skipFirst;
   public TextureAtlasSprite[] spriteGrid;
   public int gridCellSize;
   public int gridWidth;
   public int gridHeight;
   public double gridScaleU;
   public double gridScaleV;
   public VersionCounter spriteIndexCounter;
   public int b;
   public int y;
   public int activeAnimationCount;
   public int lastUpdateCounter;
   public static final long MAX_SPRITE_SIZE = -3853012487624458241L;

   public TextureMap(String var1) {
      this(var1, (IIconCreator)null);
   }

   public TextureMap(String var1, boolean var2) {
      this(var1, (IIconCreator)null, var2);
   }

   public TextureMap(String var1, IIconCreator var2) {
      this(var1, var2, false);
   }

   public TextureMap(String var1, IIconCreator var2, boolean var3) {
      this.skipFirst = false;
      this.spriteGrid = null;
      this.gridCellSize = -1;
      this.gridWidth = -1;
      this.gridHeight = -1;
      this.gridScaleU = (double)-1.0F;
      this.gridScaleV = (double)-1.0F;
      this.spriteIndexCounter = new VersionCounter(0);
      this.b = 0;
      this.y = 0;
      this.listAnimatedSprites = Lists.newArrayList();
      this.mapRegisteredSprites = Maps.newHashMap();
      this.mapUploadedSprites = Maps.newHashMap();
      this.missingImage = new TextureAtlasSprite("missingno");
      this.basePath = var1;
      this.iconCreator = var2;
      this.skipFirst = var3 && ENABLE_SKIP;
   }

   public void initMissingImage() {
      int var1 = this.getMinimumSpriteSize();
      int[] var2 = this.generateMissingImage(var1);
      this.missingImage.setIconWidth(var1);
      this.missingImage.setIconHeight(var1);
      int[][] var3 = new int[this.mipmapLevels + 1][];
      var3[0] = var2;
      this.missingImage.setFramesTextureData(Lists.newArrayList(new int[][][]{var3}));
      this.missingImage.setIndexInMap(this.spriteIndexCounter.getAndIncrement());
   }

   public void loadTexture(IResourceManager var1) throws IOException {
      if (this.iconCreator != null) {
         this.loadSprites(var1, this.iconCreator);
      }

   }

   public void loadSprites(IResourceManager var1, IIconCreator var2) {
      this.mapRegisteredSprites.clear();
      this.spriteIndexCounter.reset();
      var2.registerSprites(this);
      if (this.mipmapLevels >= 4) {
         this.mipmapLevels = this.computeMipmapLevel(this.mapRegisteredSprites, var1);
         Config.logInfo("Mipmap levels: " + this.mipmapLevels);
      }

      this.initMissingImage();
      this.deleteGlTexture();
      this.loadTextureAtlas(var1);
   }

   public void loadTextureAtlas(IResourceManager var1) {
      Config.info("Multitexture: " + Config.isTextureFilteringEnhanced());
      if (Config.isTextureFilteringEnhanced()) {
         for(TextureAtlasSprite var4 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(this.mapUploadedSprites.values())) {
            var4.deleteSpriteTexture();
         }
      }

      BlockModelRenderer.processTextureMap(this);
      CustomItems.processTextureMap(this);
      BetterGrass.processTextureMap(this);
      int var38 = CustomTextureManager.getMaxTextureSize();
      Stitcher var39 = new Stitcher(var38, var38, true, 0, this.mipmapLevels);
      this.mapUploadedSprites.clear();
      this.listAnimatedSprites.clear();
      int var5 = (int)MAX_SPRITE_SIZE;
      Reflector.invokeStatic(Reflector.reflectorMethod_66, new Object[]{this});
      int var6 = this.getMinimumSpriteSize();
      this.gridCellSize = var6;
      int var7 = 1 << this.mipmapLevels;
      int var8 = 0;
      int var9 = 0;
      Iterator var10 = this.mapRegisteredSprites.entrySet().iterator();

      while(true) {
         if (var10.hasNext()) {
            Map.Entry var11 = (Map.Entry)var10.next();
            if (!this.skipFirst) {
               TextureAtlasSprite var41 = (TextureAtlasSprite)var11.getValue();
               ResourceLocation var43 = new ResourceLocation(var41.getIconName());
               ResourceLocation var47 = this.completeResourceLocation(var43, 0);
               var41.assignIndexInMap(this.spriteIndexCounter);
               if (var41.hasCustomLoader(var1, var43)) {
                  if (!var41.load(var1, var43)) {
                     var5 = Math.min(var5, Math.min(var41.getIconWidth(), var41.getIconHeight()));
                     var39.addSprite(var41);
                     Config.debug("Custom loader (skipped): " + String.valueOf(var41));
                     ++var9;
                  }

                  Config.debug("Custom loader: " + String.valueOf(var41));
                  ++var8;
                  continue;
               }

               try {
                  IResource var50 = var1.getResource(var47);
                  BufferedImage[] var54 = new BufferedImage[1 + this.mipmapLevels];
                  var54[0] = TextureUtil.readBufferedImage(var50.getInputStream());
                  int var56 = var54[0].getWidth();
                  int var58 = var54[0].getHeight();
                  if (var56 < 1 || var58 < 1) {
                     Config.warn("Invalid sprite size: " + String.valueOf(var41));
                     continue;
                  }

                  if (var56 < var6 || this.mipmapLevels > 0) {
                     int var61 = this.mipmapLevels > 0 ? CustomTextureManager.roundUpToMultiple(var56, var6) : CustomTextureManager.roundUpToMinSize(var56, var6);
                     if (var61 != var56) {
                        if (!CustomTextureManager.matches(var56)) {
                           String var27 = var41.getIconName();
                           Config.logInfo("Scaled non power of 2: " + var27 + ", " + var56 + " -> " + var61);
                        } else {
                           String var30 = var41.getIconName();
                           Config.logInfo("Scaled too small texture: " + var30 + ", " + var56 + " -> " + var61);
                        }

                        int var63 = var58 * var61 / var56;
                        var54[0] = CustomTextureManager.computeBufferedImage(var54[0], var61);
                     }
                  }

                  TextureMetadataSection var62 = (TextureMetadataSection)var50.getMetadata("texture");
                  if (var62 != null) {
                     List var64 = var62.getListMipmaps();
                     if (!var64.isEmpty()) {
                        int var21 = var54[0].getWidth();
                        int var22 = var54[0].getHeight();
                        if (MathHelper.roundUpToPowerOfTwo(var21) != var21 || MathHelper.roundUpToPowerOfTwo(var22) != var22) {
                           throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                        }
                     }

                     for(int var67 : client.util.DecompilerRuntime.<Integer>asIterable(var64)) {
                        if (var67 > 0 && var67 < var54.length - 1 && var54[var67] == null) {
                           ResourceLocation var23 = this.completeResourceLocation(var43, var67);

                           try {
                              var54[var67] = TextureUtil.readBufferedImage(var1.getResource(var23).getInputStream());
                           } catch (IOException var35) {
                              logger.error("Unable to load miplevel {} from: {}", new Object[]{var67, var23, var35});
                           }
                        }
                     }
                  }

                  AnimationMetadataSection var65 = (AnimationMetadataSection)var50.getMetadata("animation");
                  var41.loadSprite(var54, var65);
               } catch (RuntimeException var36) {
                  logger.error("Unable to parse metadata from " + String.valueOf(var47), var36);
                  ReflectorForge.trackBrokenTexture(var47, var36.getMessage());
                  continue;
               } catch (IOException var37) {
                  logger.error("Using missing texture, unable to load " + String.valueOf(var47) + ", " + var37.getClass().getName());
                  ReflectorForge.processResourceLocation(var47);
                  continue;
               }

               var5 = Math.min(var5, Math.min(var41.getIconWidth(), var41.getIconHeight()));
               int var51 = Math.min(Integer.lowestOneBit(var41.getIconWidth()), Integer.lowestOneBit(var41.getIconHeight()));
               if (var51 < var7) {
                  logger.warn("Texture {} with size {}x{} limits mip level from {} to {}", new Object[]{var47, var41.getIconWidth(), var41.getIconHeight(), MathHelper.calculateLogBaseTwo(var7), MathHelper.calculateLogBaseTwo(var51)});
                  var7 = var51;
               }

               var39.addSprite(var41);
               continue;
            }
         }

         if (var8 > 0) {
            Config.info("Custom loader sprites: " + var8);
         }

         if (var9 > 0) {
            Config.info("Custom loader sprites (skipped): " + var9);
         }

         int var40 = Math.min(var5, var7);
         int var12 = MathHelper.calculateLogBaseTwo(var40);
         if (var12 < 0) {
            var12 = 0;
         }

         if (var12 < this.mipmapLevels) {
            logger.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", new Object[]{this.basePath, this.mipmapLevels, var12, var40});
            this.mipmapLevels = var12;
         }

         for(TextureAtlasSprite var14 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(this.mapRegisteredSprites.values())) {
            if (this.skipFirst) {
               break;
            }

            try {
               var14.generateMipmaps(this.mipmapLevels);
            } catch (Throwable var34) {
               CrashReport var16 = CrashReport.makeCrashReport(var34, "Applying mipmap");
               CrashReportCategory var17 = var16.makeCategory("Sprite being mipmapped");
               var17.addCrashSectionCallable("Sprite name", new TextureMap$1(this, var14));
               var17.addCrashSectionCallable("Sprite size", new TextureMap$2(this, var14));
               var17.addCrashSectionCallable("Sprite frames", new TextureMap$3(this, var14));
               var17.addCrashSection("Mipmap levels", this.mipmapLevels);
               throw new ReportedException(var16);
            }
         }

         this.missingImage.generateMipmaps(this.mipmapLevels);
         var39.addSprite(this.missingImage);
         this.skipFirst = false;

         try {
            var39.doStitch();
         } catch (StitcherException var33) {
            throw var33;
         }

         logger.info("Created: {}x{} {}-atlas", new Object[]{var39.getCurrentWidth(), var39.getCurrentHeight(), this.basePath});
         if (Config.isShaders()) {
            TextureUtils.allocateTextureMap(this.getGlTextureId(), this.mipmapLevels, var39.getCurrentWidth(), var39.getCurrentHeight(), var39, this);
         } else {
            TextureUtil.allocateTextureImpl(this.getGlTextureId(), this.mipmapLevels, var39.getCurrentWidth(), var39.getCurrentHeight());
         }

         HashMap var42 = Maps.newHashMap(this.mapRegisteredSprites);

         for(TextureAtlasSprite var15 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(var39.getStichSlots())) {
            String var52 = var15.getIconName();
            var42.remove(var52);
            this.mapUploadedSprites.put(var52, var15);

            try {
               if (Config.isShaders()) {
                  TextureUtils.uploadTextureMap(this, var15.getIconName(), var15.getFrameTextureData(0), var15.getIconWidth(), var15.getIconHeight(), var15.getOriginX(), var15.getOriginY(), false, false);
               } else {
                  TextureUtil.uploadTextureMipmap(var15.getFrameTextureData(0), var15.getIconWidth(), var15.getIconHeight(), var15.getOriginX(), var15.getOriginY(), false, false);
               }
            } catch (Throwable var32) {
               CrashReport var18 = CrashReport.makeCrashReport(var32, "Stitching texture atlas");
               CrashReportCategory var19 = var18.makeCategory("Texture being stitched together");
               var19.addCrashSection("Atlas path", this.basePath);
               var19.addCrashSection("Sprite", var15);
               throw new ReportedException(var18);
            }

            if (var15.hasAnimationMetadata()) {
               var15.setAnimationIndex(this.listAnimatedSprites.size());
               this.listAnimatedSprites.add(var15);
            }
         }

         for(TextureAtlasSprite var48 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(var42.values())) {
            var48.copyFrom(this.missingImage);
         }

         Config.logInfo("Animated sprites: " + this.listAnimatedSprites.size());
         if (Config.isTextureFilteringEnhanced()) {
            int var46 = var39.getCurrentWidth();
            int var49 = var39.getCurrentHeight();

            for(TextureAtlasSprite var55 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(var39.getStichSlots())) {
               var55.g = var46;
               var55.sheetHeight = var49;
               var55.mipmapLevels = this.mipmapLevels;
               TextureAtlasSprite var57 = var55.spriteSingle;
               if (var57 != null) {
                  if (var57.getIconWidth() <= 0) {
                     var57.setIconWidth(var55.getIconWidth());
                     var57.setIconHeight(var55.getIconHeight());
                     var57.initSprite(var55.getIconWidth(), var55.getIconHeight(), 0, 0, false);
                     var57.clearFramesTextureData();
                     List var59 = var55.copyFramesTextureData();
                     var57.setFramesTextureData(var59);
                     var57.setAnimationMetadata(var55.getAnimationMetadata());
                  }

                  var57.g = var46;
                  var57.sheetHeight = var49;
                  var57.mipmapLevels = this.mipmapLevels;
                  var57.setAnimationIndex(var55.getAnimationIndex());
                  var55.updateSpriteTexture();
                  boolean var60 = false;
                  boolean var20 = true;

                  try {
                     TextureUtil.uploadTextureMipmap(var57.getFrameTextureData(0), var57.getIconWidth(), var57.getIconHeight(), var57.getOriginX(), var57.getOriginY(), var60, var20);
                  } catch (Exception var31) {
                     Config.info("Error uploading sprite single: " + String.valueOf(var57) + ", parent: " + String.valueOf(var55));
                     var31.printStackTrace();
                  }
               }
            }

            Config.getMinecraft().getTextureManager().bindTexture(locationBlocksTexture);
         }

         Reflector.invokeStatic(Reflector.reflectorMethod_67, new Object[]{this});
         this.buildSpriteGrid(var39.getCurrentWidth(), var39.getCurrentHeight());
         if (Config.equals(System.getProperty("saveTextureMap"), "true")) {
            Config.info("Exporting texture map: " + this.basePath);
            CustomTextureManager.exportTexture("debug/" + this.basePath.replaceAll("/", "_"), this.getGlTextureId(), this.mipmapLevels, var39.getCurrentWidth(), var39.getCurrentHeight());
         }

         return;
      }
   }

   public ResourceLocation completeResourceLocation(ResourceLocation var1) {
      return this.completeResourceLocation(var1, 0);
   }

   public ResourceLocation completeResourceLocation(ResourceLocation var1, int var2) {
      ResourceLocation var10000;
      if (this.isCustomResourceLocation(var1)) {
         String var10002 = var1.C();
         String var10003 = var1.getResourcePath();
         var10000 = new ResourceLocation(var10002, var10003 + ".png");
      } else {
         var10000 = var2 == 0 ? new ResourceLocation(var1.C(), String.format("%s/%s%s", this.basePath, var1.getResourcePath(), ".png")) : new ResourceLocation(var1.C(), String.format("%s/mipmaps/%s.%d%s", this.basePath, var1.getResourcePath(), var2, ".png"));
      }

      return var10000;
   }

   public TextureAtlasSprite getAtlasSprite(String var1) {
      TextureAtlasSprite var2 = (TextureAtlasSprite)this.mapUploadedSprites.get(var1);
      if (var2 == null) {
         var2 = this.missingImage;
      }

      return var2;
   }

   public void updateAnimations() {
      boolean var2 = false;
      boolean var3 = false;
      TextureUtil.bindTexture(this.getGlTextureId());
      int var4 = 0;

      for(TextureAtlasSprite var6 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(this.listAnimatedSprites)) {
         if (this.isAnimationEnabled(var6)) {
            var6.updateAnimation();
            if (var6.isAnimationActive()) {
               ++var4;
            }

            if (var6.spriteNormal != null) {
               var2 = true;
            }

            if (var6.spriteSpecular != null) {
               var3 = true;
            }
         }
      }

      if (Config.isTextureFilteringEnhanced()) {
         for(TextureAtlasSprite var12 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(this.listAnimatedSprites)) {
            if (this.isAnimationEnabled(var12)) {
               TextureAtlasSprite var7 = var12.spriteSingle;
               if (var7 != null) {
                  if (var12 == CustomTextureManager.textureAtlasSprite_18 || var12 == CustomTextureManager.textureAtlasSprite_17) {
                     var7.frameCounter = var12.frameCounter;
                  }

                  var12.updateSpriteTexture();
                  var7.updateAnimation();
                  if (var7.isAnimationActive()) {
                     ++var4;
                  }
               }
            }
         }

         TextureUtil.bindTexture(this.getGlTextureId());
      }

      if (Config.isShaders()) {
         if (var2) {
            TextureUtil.bindTexture(this.getMultiTexID().normalTexture);

            for(TextureAtlasSprite var13 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(this.listAnimatedSprites)) {
               if (var13.spriteNormal != null && this.isAnimationEnabled(var13)) {
                  if (var13 == CustomTextureManager.textureAtlasSprite_18 || var13 == CustomTextureManager.textureAtlasSprite_17) {
                     var13.spriteNormal.frameCounter = var13.frameCounter;
                  }

                  var13.spriteNormal.updateAnimation();
                  if (var13.spriteNormal.isAnimationActive()) {
                     ++var4;
                  }
               }
            }
         }

         if (var3) {
            TextureUtil.bindTexture(this.getMultiTexID().specularTexture);

            for(TextureAtlasSprite var14 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(this.listAnimatedSprites)) {
               if (var14.spriteSpecular != null && this.isAnimationEnabled(var14)) {
                  if (var14 == CustomTextureManager.textureAtlasSprite_18 || var14 == CustomTextureManager.textureAtlasSprite_17) {
                     var14.spriteNormal.frameCounter = var14.frameCounter;
                  }

                  var14.spriteSpecular.updateAnimation();
                  if (var14.spriteSpecular.isAnimationActive()) {
                     ++var4;
                  }
               }
            }
         }

         if (var2 || var3) {
            TextureUtil.bindTexture(this.getGlTextureId());
         }
      }

      int var11 = Config.getMinecraft().entityRenderer.frameCounter;
      if (var11 != this.lastUpdateCounter) {
         this.activeAnimationCount = var4;
         this.lastUpdateCounter = var11;
      }

      if (RenderBitsets.isEnabled()) {
         RenderBitsets.clearUsedSprites();
      }

   }

   public TextureAtlasSprite registerSprite(ResourceLocation var1) {
      if (var1 == null) {
         throw new IllegalArgumentException("Location cannot be null!");
      } else {
         TextureAtlasSprite var2 = (TextureAtlasSprite)this.mapRegisteredSprites.get(var1.toString());
         if (var2 == null) {
            var2 = TextureAtlasSprite.makeAtlasSprite(var1);
            this.mapRegisteredSprites.put(var1.toString(), var2);
            var2.assignIndexInMap(this.spriteIndexCounter);
            if (Config.isEmissiveTextures()) {
               this.registerEmissiveSprite(var1, var2);
            }
         }

         return var2;
      }
   }

   public void tick() {
      this.updateAnimations();
   }

   public void setMipmapLevels(int var1) {
      this.mipmapLevels = var1;
   }

   public TextureAtlasSprite getMissingSprite() {
      return this.missingImage;
   }

   public TextureAtlasSprite getTextureExtry(String var1) {
      return (TextureAtlasSprite)this.mapRegisteredSprites.get(var1);
   }

   public boolean setTextureEntry(String var1, TextureAtlasSprite var2) {
      if (!this.mapRegisteredSprites.containsKey(var1)) {
         this.mapRegisteredSprites.put(var1, var2);
         var2.assignIndexInMap(this.spriteIndexCounter);
         return true;
      } else {
         return false;
      }
   }

   public boolean setTextureEntry(TextureAtlasSprite var1) {
      return this.setTextureEntry(var1.getIconName(), var1);
   }

   public String getBasePath() {
      return this.basePath;
   }

   public int getMipmapLevels() {
      return this.mipmapLevels;
   }

   public boolean isCustomResourceLocation(ResourceLocation var1) {
      String var2 = var1.getResourcePath();
      return this.isCustomPath(var2);
   }

   public boolean isCustomPath(String var1) {
      String var2 = var1.toLowerCase();
      return var2.startsWith("mcpatcher/") || var2.startsWith("optifine/");
   }

   public TextureAtlasSprite getRegisteredSprite(String var1) {
      ResourceLocation var2 = new ResourceLocation(var1);
      return (TextureAtlasSprite)this.mapRegisteredSprites.get(var2.toString());
   }

   public TextureAtlasSprite getRegisteredSprite(ResourceLocation var1) {
      return (TextureAtlasSprite)this.mapRegisteredSprites.get(var1.toString());
   }

   public boolean isAnimationEnabled(TextureAtlasSprite var1) {
      return var1 != CustomTextureManager.textureAtlasSprite_8 && var1 != CustomTextureManager.textureAtlasSprite_9 ? (var1 != CustomTextureManager.textureAtlasSprite_10 && var1 != CustomTextureManager.textureAtlasSprite_11 ? (var1 != CustomTextureManager.textureAtlasSprite_13 && var1 != CustomTextureManager.textureAtlasSprite_14 ? (var1 == CustomTextureManager.textureAtlasSprite_12 ? Config.isAnimatedPortal() : (var1 != CustomTextureManager.textureAtlasSprite_18 && var1 != CustomTextureManager.textureAtlasSprite_17 ? Config.isAnimatedTerrain() : true)) : Config.isAnimatedFire()) : Config.isAnimatedLava()) : Config.isAnimatedWater();
   }

   public int getSpriteIndexCount() {
      return this.spriteIndexCounter.getCurrentValue();
   }

   public int computeMipmapLevel(Map var1, IResourceManager var2) {
      int var3 = this.computeSpriteSize(var1, var2, 20);
      if (var3 < 16) {
         var3 = 16;
      }

      var3 = MathHelper.roundUpToPowerOfTwo(var3);
      if (var3 > 16) {
         Config.logInfo("Sprite size: " + var3);
      }

      int var4 = MathHelper.calculateLogBaseTwo(var3);
      if (var4 < 4) {
         var4 = 4;
      }

      return var4;
   }

   public int computeSpriteSize(Map var1, IResourceManager var2, int var3) {
      boolean var10000 = TextureManager.y();
      HashMap var5 = new HashMap();
      boolean var4 = var10000;

      for(Object var7 : var1.entrySet()) {
         Map.Entry var8 = (Map.Entry)var7;
         TextureAtlasSprite var9 = (TextureAtlasSprite)var8.getValue();
         ResourceLocation var10 = new ResourceLocation(var9.getIconName());
         ResourceLocation var11 = this.completeResourceLocation(var10);
         if (!var9.hasCustomLoader(var2, var10)) {
            try {
               IResource var12 = var2.getResource(var11);
               if (var12 != null) {
                  InputStream var13 = var12.getInputStream();
                  if (var13 != null) {
                     Dimension var14 = CustomTextureManager.computeDimension(var13, "png");
                     var13.close();
                     if (var14 != null) {
                        label53: {
                           int var15 = var14.width;
                           int var16 = MathHelper.roundUpToPowerOfTwo(var15);
                           if (!var5.containsKey(var16)) {
                              var5.put(var16, 1);
                              if (var4) {
                                 break label53;
                              }
                           }

                           int var17 = (Integer)var5.get(var16);
                           var5.put(var16, var17 + 1);
                        }
                     }
                  }
               }
            } catch (Exception var18) {
            }
         }

         if (!var4) {
            break;
         }
      }

      int var19 = 0;
      Set var20 = var5.keySet();
      TreeSet var21 = new TreeSet(var20);

      for(int var26 : client.util.DecompilerRuntime.<Integer>asIterable(var21)) {
         int var22 = (Integer)var5.get(var26);
         var19 += var22;
         if (!var4) {
            break;
         }
      }

      int var25 = 16;
      int var27 = 0;
      int var23 = var19 * var3 / 100;

      for(int var29 : client.util.DecompilerRuntime.<Integer>asIterable(var21)) {
         int var30 = (Integer)var5.get(var29);
         var27 += var30;
         if (var29 > var25) {
            var25 = var29;
         }

         if (var27 > var23) {
            return var25;
         }

         if (!var4) {
            break;
         }
      }

      return var25;
   }

   public int getMinimumSpriteSize() {
      int var1 = 1 << this.mipmapLevels;
      if (var1 < 8) {
         var1 = 8;
      }

      return var1;
   }

   public int[] generateMissingImage(int var1) {
      BufferedImage var2 = new BufferedImage(16, 16, 2);
      var2.setRGB(0, 0, 16, 16, TextureUtil.missingTextureData, 0, 16);
      BufferedImage var3 = CustomTextureManager.computeBufferedImage(var2, var1);
      int[] var4 = new int[var1 * var1];
      var3.getRGB(0, 0, var1, var1, var4, 0, var1);
      return var4;
   }

   public boolean isGlTextureBound() {
      int var1 = GlStateManager.getBoundTexture();
      int var2 = this.getGlTextureId();
      return var1 == var2;
   }

   public void buildSpriteGrid(int var1, int var2) {
      this.gridWidth = -1;
      this.gridHeight = -1;
      this.spriteGrid = null;
      if (this.gridCellSize > 0) {
         this.gridWidth = var1 / this.gridCellSize;
         this.gridHeight = var2 / this.gridCellSize;
         this.spriteGrid = new TextureAtlasSprite[this.gridWidth * this.gridHeight];
         this.gridScaleU = (double)1.0F / (double)this.gridWidth;
         this.gridScaleV = (double)1.0F / (double)this.gridHeight;

         for(TextureAtlasSprite var5 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(this.mapUploadedSprites.values())) {
            double var6 = (double)0.5F / (double)var1;
            double var8 = (double)0.5F / (double)var2;
            double var10 = (double)Math.min(var5.getMinU(), var5.getMaxU()) + var6;
            double var12 = (double)Math.min(var5.getMinV(), var5.getMaxV()) + var8;
            double var14 = (double)Math.max(var5.getMinU(), var5.getMaxU()) - var6;
            double var16 = (double)Math.max(var5.getMinV(), var5.getMaxV()) - var8;
            int var18 = (int)(var10 / this.gridScaleU);
            int var19 = (int)(var12 / this.gridScaleV);
            int var20 = (int)(var14 / this.gridScaleU);
            int var21 = (int)(var16 / this.gridScaleV);

            for(int var22 = var18; var22 <= var20; ++var22) {
               if (var22 >= 0 && var22 < this.gridWidth) {
                  for(int var23 = var19; var23 <= var21; ++var23) {
                     if (var23 >= 0 && var23 < this.gridWidth) {
                        int var24 = var23 * this.gridWidth + var22;
                        this.spriteGrid[var24] = var5;
                     } else {
                        Config.warn("Invalid grid V: " + var23 + ", icon: " + var5.getIconName());
                     }
                  }
               } else {
                  Config.warn("Invalid grid U: " + var22 + ", icon: " + var5.getIconName());
               }
            }
         }
      }

   }

   public TextureAtlasSprite getSpriteAt(double var1, double var3) {
      if (this.spriteGrid == null) {
         return null;
      } else {
         int var5 = (int)(var1 / this.gridScaleU);
         int var6 = (int)(var3 / this.gridScaleV);
         int var7 = var6 * this.gridWidth + var5;
         return var7 >= 0 && var7 <= this.spriteGrid.length ? this.spriteGrid[var7] : null;
      }
   }

   public void registerEmissiveSprite(ResourceLocation var1, TextureAtlasSprite var2) {
      String var3 = EmissiveTextures.getText();
      if (var3 != null && !var1.getResourcePath().endsWith(var3)) {
         String var10002 = var1.C();
         String var10003 = var1.getResourcePath();
         ResourceLocation var4 = new ResourceLocation(var10002, var10003 + var3);
         ResourceLocation var5 = this.completeResourceLocation(var4);
         if (Config.hasResource(var5)) {
            TextureAtlasSprite var6 = this.registerSprite(var4);
            var6.isEmissive = true;
            var2.spriteEmissive = var6;
         }
      }

   }

   public int getAnimatedSpriteCount() {
      return this.listAnimatedSprites.size();
   }

   public int getActiveAnimationCount() {
      return this.activeAnimationCount;
   }

   static {
      ENABLE_SKIP = Boolean.parseBoolean(System.getProperty("fml.skipFirstTextureLoad", "true"));
      logger = LogManager.getLogger();
      LOCATION_MISSING_TEXTURE = new ResourceLocation("missingno");
      locationBlocksTexture = new ResourceLocation("textures/atlas/blocks.png");
   }
}
