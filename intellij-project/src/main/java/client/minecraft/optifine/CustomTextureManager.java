package client.minecraft.optifine;

import client.gui.CustomContainerGuiLoader;
import client.management.DiscordPresenceReloadListener;
import client.minecraft.BetterGrass;
import client.minecraft.BetterGrassHelper;
import client.minecraft.CustomBlockLayers;
import client.minecraft.CustomColors;
import client.minecraft.CustomItems;
import client.minecraft.CustomPanorama;
import client.minecraft.CustomSky;
import client.minecraft.RandomEntities;
import client.minecraft.ResourceReloadListener;
import client.minecraft.Shaders;
import client.util.CustomEntityModelLoader;
import client.util.LanguageFileLoader;
import client.util.NaturalTextures;
import client.util.SmartLeaves;
import client.util.TextureAnimation;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerMooshroomMushroom;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

public class CustomTextureManager {
   public static final String GRASS_TOP = "grass_top";
   public static final String STONE = "stone";
   public static final String DIRT = "dirt";
   public static final String COARSE_DIRT = "coarse_dirt";
   public static final String GRASS_SIDE = "grass_side";
   public static final String STONE_SLAB_SIDE = "stone_slab_side";
   public static final String STONE_SLAB_TOP = "stone_slab_top";
   public static final String BEDROCK = "bedrock";
   public static final String SAND = "sand";
   public static final String GRAVEL = "gravel";
   public static final String LOG_OAK = "log_oak";
   public static final String LOG_BIG_OAK = "log_big_oak";
   public static final String LOG_ACACIA = "log_acacia";
   public static final String LOG_SPRUCE = "log_spruce";
   public static final String LOG_BIRCH = "log_birch";
   public static final String LOG_JUNGLE = "log_jungle";
   public static final String LOG_OAK_TOP = "log_oak_top";
   public static final String LOG_BIG_OAK_TOP = "log_big_oak_top";
   public static final String LOG_ACACIA_TOP = "log_acacia_top";
   public static final String LOG_SPRUCE_TOP = "log_spruce_top";
   public static final String LOG_BIRCH_TOP = "log_birch_top";
   public static final String LOG_JUNGLE_TOP = "log_jungle_top";
   public static final String LEAVES_OAK = "leaves_oak";
   public static final String LEAVES_BIG_OAK = "leaves_big_oak";
   public static final String LEAVES_ACACIA = "leaves_acacia";
   public static final String LEAVES_BIRCH = "leaves_birch";
   public static final String LEAVES_SPRUCE = "leaves_spruce";
   public static final String LEAVES_JUNGLE = "leaves_jungle";
   public static final String GOLD_ORE = "gold_ore";
   public static final String IRON_ORE = "iron_ore";
   public static final String COAL_ORE = "coal_ore";
   public static final String OBSIDIAN = "obsidian";
   public static final String GRASS_SIDE_OVERLAY = "grass_side_overlay";
   public static final String SNOW = "snow";
   public static final String GRASS_SIDE_SNOWED = "grass_side_snowed";
   public static final String MYCELIUM_SIDE = "mycelium_side";
   public static final String MYCELIUM_TOP = "mycelium_top";
   public static final String DIAMOND_ORE = "diamond_ore";
   public static final String REDSTONE_ORE = "redstone_ore";
   public static final String LAPIS_ORE = "lapis_ore";
   public static final String CACTUS_SIDE = "cactus_side";
   public static final String CLAY = "clay";
   public static final String FARMLAND_WET = "farmland_wet";
   public static final String FARMLAND_DRY = "farmland_dry";
   public static final String NETHERRACK = "netherrack";
   public static final String SOUL_SAND = "soul_sand";
   public static final String GLOWSTONE = "glowstone";
   public static final String LEAVES_SPRUCE_2 = "leaves_spruce";
   public static final String LEAVES_SPRUCE_OPAQUE = "leaves_spruce_opaque";
   public static final String END_STONE = "end_stone";
   public static final String SANDSTONE_TOP = "sandstone_top";
   public static final String SANDSTONE_BOTTOM = "sandstone_bottom";
   public static final String REDSTONE_LAMP_OFF = "redstone_lamp_off";
   public static final String REDSTONE_LAMP_ON = "redstone_lamp_on";
   public static final String WATER_STILL = "water_still";
   public static final String WATER_FLOW = "water_flow";
   public static final String LAVA_STILL = "lava_still";
   public static final String LAVA_FLOW = "lava_flow";
   public static final String FIRE_LAYER_0 = "fire_layer_0";
   public static final String FIRE_LAYER_1 = "fire_layer_1";
   public static final String PORTAL = "portal";
   public static final String GLASS = "glass";
   public static final String GLASS_PANE_TOP = "glass_pane_top";
   public static final String COMPASS = "compass";
   public static final String CLOCK = "clock";
   public static TextureAtlasSprite textureAtlasSprite;
   public static TextureAtlasSprite textureAtlasSprite_2;
   public static TextureAtlasSprite textureAtlasSprite_3;
   public static TextureAtlasSprite textureAtlasSprite_4;
   public static TextureAtlasSprite textureAtlasSprite_5;
   public static TextureAtlasSprite textureAtlasSprite_6;
   public static TextureAtlasSprite textureAtlasSprite_7;
   public static TextureAtlasSprite textureAtlasSprite_8;
   public static TextureAtlasSprite textureAtlasSprite_9;
   public static TextureAtlasSprite textureAtlasSprite_10;
   public static TextureAtlasSprite textureAtlasSprite_11;
   public static TextureAtlasSprite textureAtlasSprite_12;
   public static TextureAtlasSprite textureAtlasSprite_13;
   public static TextureAtlasSprite textureAtlasSprite_14;
   public static TextureAtlasSprite textureAtlasSprite_15;
   public static TextureAtlasSprite textureAtlasSprite_16;
   public static TextureAtlasSprite textureAtlasSprite_17;
   public static TextureAtlasSprite textureAtlasSprite_18;
   public static final String BLOCKS_PREFIX = "minecraft:blocks/";
   public static final String ITEMS_PREFIX = "minecraft:items/";
   public static final IntBuffer intBuffer = GLAllocation.createDirectIntBuffer(256);

   public static void loadSprites() {
      TextureMap var0 = getTextureMap();
      if (var0 != null) {
         String var1 = "minecraft:blocks/";
         textureAtlasSprite = var0.getRegisteredSprite(var1 + "grass_top");
         textureAtlasSprite_2 = var0.getRegisteredSprite(var1 + "grass_side");
         textureAtlasSprite_3 = var0.getRegisteredSprite(var1 + "grass_side_overlay");
         textureAtlasSprite_4 = var0.getRegisteredSprite(var1 + "snow");
         textureAtlasSprite_5 = var0.getRegisteredSprite(var1 + "grass_side_snowed");
         textureAtlasSprite_6 = var0.getRegisteredSprite(var1 + "mycelium_side");
         textureAtlasSprite_7 = var0.getRegisteredSprite(var1 + "mycelium_top");
         textureAtlasSprite_8 = var0.getRegisteredSprite(var1 + "water_still");
         textureAtlasSprite_9 = var0.getRegisteredSprite(var1 + "water_flow");
         textureAtlasSprite_10 = var0.getRegisteredSprite(var1 + "lava_still");
         textureAtlasSprite_11 = var0.getRegisteredSprite(var1 + "lava_flow");
         textureAtlasSprite_13 = var0.getRegisteredSprite(var1 + "fire_layer_0");
         textureAtlasSprite_14 = var0.getRegisteredSprite(var1 + "fire_layer_1");
         textureAtlasSprite_12 = var0.getRegisteredSprite(var1 + "portal");
         textureAtlasSprite_15 = var0.getRegisteredSprite(var1 + "glass");
         textureAtlasSprite_16 = var0.getRegisteredSprite(var1 + "glass_pane_top");
         String var2 = "minecraft:items/";
         textureAtlasSprite_17 = var0.getRegisteredSprite(var2 + "compass");
         textureAtlasSprite_18 = var0.getRegisteredSprite(var2 + "clock");
      }
   }

   public static BufferedImage computeBufferedImage(String var0, BufferedImage var1) {
      if (var0.startsWith("/mob/zombie") || var0.startsWith("/mob/pigzombie")) {
         int var2 = var1.getWidth();
         int var3 = var1.getHeight();
         if (var2 == var3 * 2) {
            BufferedImage var4 = new BufferedImage(var2, var3 * 2, 2);
            Graphics2D var5 = var4.createGraphics();
            var5.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            var5.drawImage(var1, 0, 0, var2, var3, null);
            return var4;
         }
      }

      return var1;
   }

   public static int nextPowerOfTwo(int var0) {
      byte var2 = 1;
      if (var2 < var0) {
         var2 *= 2;
      }

      return var2;
   }

   public static int getPowerOfTwoExponent(int var0) {
      int var2 = 1;
      int var3 = 0;
      if (var2 < var0) {
         var2 *= 2;
         var3++;
      }

      return var3;
   }

   public static int getPowerOfTwo(int var0) {
      byte var2 = 1;
      int var3 = 0;
      if (var3 < var0) {
         var2 *= 2;
         var3++;
      }

      return var2;
   }

   public static ITextureObject getITextureObjectForResourceLocation(ResourceLocation var0) {
      ITextureObject var1 = Config.getTextureManager().getTexture(var0);
      if (var1 != null) {
         return var1;
      }

      if (!Config.hasResource(var0)) {
         return null;
      }

      SimpleTexture var2 = new SimpleTexture(var0);
      Config.getTextureManager().loadTexture(var0, var2);
      return var2;
   }

   public static void processIResourceManager(IResourceManager var0) {
      if (getTextureMap() != null) {
         Config.info("*** Reloading custom textures ***");
         CustomSky.clearSkyLayers();
         TextureAnimation.resetCache();
         loadSprites();
         NaturalTextures.loadConfig();
         BetterGrass.buildModels();
         BetterGrassHelper.reloadSnowLayerModel();
         TextureAnimation.reloadAnimations();
         CustomColors.reloadColors();
         CustomSky.reloadSkyLayers();
         RandomEntities.reload();
         CustomItems.updatePotionModels();
         CustomEntityModelLoader.reload();
         Shaders.resourcesReloaded();
         LanguageFileLoader.loadLanguageFiles();
         Config.updateTexturePackClouds();
         SmartLeaves.updateModels();
         CustomPanorama.reloadPanorama();
         CustomContainerGuiLoader.reload();
         LayerMooshroomMushroom.Q();
         CustomLoadingScreenManager.reload();
         CustomBlockLayers.reloadBlockLayers();
         Config.getTextureManager().tick();
      }
   }

   public static TextureMap getTextureMap() {
      return Minecraft.getMinecraft().getTextureMapBlocks();
   }

   public static void register() {
      if (Config.getResourceManager() instanceof IReloadableResourceManager var1) {
         ResourceReloadListener var2 = new ResourceReloadListener();
         var1.registerReloadListener(var2);
      }

      DiscordPresenceReloadListener var3 = new DiscordPresenceReloadListener();
      ResourceLocation var4 = new ResourceLocation("optifine/TickableTextures");
      Config.getTextureManager().loadTickableTexture(var4, var3);
   }

   public static ResourceLocation computeResourceLocation(ResourceLocation var0, String var1) {
      if (!var0.C().equals("minecraft")) {
         return var0;
      }

      String var2 = var0.getResourcePath();
      String var3 = normalizeResourcePath(var2, var1);
      if (var3 != var2) {
         var0 = new ResourceLocation(var0.C(), var3);
      }

      return var0;
   }

   public static String normalizeResourcePath(String var0, String var1) {
      String var2 = "assets/minecraft/";
      if (var0.startsWith(var2)) {
         return var0.substring(var2.length());
      }

      if (var0.startsWith("./")) {
         var0 = var0.substring(2);
         if (!var1.endsWith("/")) {
            var1 = var1 + "/";
         }

         return var1 + var0;
      } else {
         if (var0.startsWith("/~")) {
            var0 = var0.substring(1);
         }

         String var3 = "mcpatcher/";
         if (var0.startsWith("~/")) {
            var0 = var0.substring(2);
            return var3 + var0;
         } else {
            return var0.startsWith("/") ? var3 + var0.substring(1) : var0;
         }
      }
   }

   public static String getDirectory(String var0) {
      int var1 = var0.lastIndexOf(47);
      return var1 < 0 ? "" : var0.substring(0, var1);
   }

   public static void applyAnisotropicFiltering() {
      if (GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic) {
         float var0 = GL11.glGetFloat(34047);
         float var1 = Config.getAnisotropicFiltering();
         var1 = Math.min(var1, var0);
         GL11.glTexParameterf(3553, 34046, var1);
      }
   }

   public static void bindTexture(int var0) {
      GlStateManager.bindTexture(var0);
   }

   public static boolean matches(int var0) {
      int var1 = MathHelper.roundUpToPowerOfTwo(var0);
      return var1 == var0;
   }

   public static BufferedImage computeBufferedImage(BufferedImage var0, int var1) {
      int var2 = var0.getWidth();
      int var3 = var0.getHeight();
      int var4 = var3 * var1 / var2;
      BufferedImage var5 = new BufferedImage(var1, var4, 2);
      Graphics2D var6 = var5.createGraphics();
      Object var7 = RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
      if (var1 < var2 || var1 % var2 != 0) {
         var7 = RenderingHints.VALUE_INTERPOLATION_BILINEAR;
      }

      var6.setRenderingHint(RenderingHints.KEY_INTERPOLATION, var7);
      var6.drawImage(var0, 0, 0, var1, var4, null);
      return var5;
   }

   public static int roundUpToMultiple(int var0, int var1) {
      if (var0 == var1) {
         return var0;
      }

      int var3 = var0 / var1 * var1;
      if (var3 < var0) {
         var3 += var1;
      }

      return var3;
   }

   public static int roundUpToMinSize(int var0, int var1) {
      if (var0 >= var1) {
         return var0;
      }

      int var3 = var1 / var0 * var0;
      if (var3 < var1) {
         var3 += var0;
      }

      return var3;
   }

   public static Dimension computeDimension(InputStream var0, String var1) {
      Iterator var2 = ImageIO.getImageReadersBySuffix(var1);

      while (var2.hasNext()) {
         ImageReader var3 = (ImageReader)var2.next();

         Dimension var4;
         try {
            ImageInputStream var5 = ImageIO.createImageInputStream(var0);
            var3.setInput(var5);
            int var6 = var3.getWidth(var3.getMinIndex());
            int var7 = var3.getHeight(var3.getMinIndex());
            var4 = new Dimension(var6, var7);
         } catch (IOException var11) {
            continue;
         } finally {
            var3.dispose();
         }

         return var4;
      }

      return null;
   }

   public static void processTextureAtlasSprite(TextureAtlasSprite var0) {
      int[][] var2 = var0.getFrameTextureData(0);
      int var3 = 0;
      if (var3 < var2.length) {
         int[] var4 = var2[var3];
         if (var4 == null) {
            Config.info(var3 + ": " + var4);
         }

         Config.info(var3 + ": " + var4.length);
         var3++;
      }
   }

   public static void exportTexture(String var0, int var1, int var2, int var3, int var4) {
      bindTexture(var1);
      GL11.glPixelStorei(3333, 1);
      GL11.glPixelStorei(3317, 1);
      File var6 = new File(var0);
      File var7 = var6.getParentFile();
      if (var7 != null) {
         var7.mkdirs();
      }

      int var8 = 0;
      if (var8 < 16) {
         File var9 = new File(var0 + "_" + var8 + ".png");
         var9.delete();
         var8++;
      }

      var8 = 0;
      if (var8 <= var2) {
         File var21 = new File(var0 + "_" + var8 + ".png");
         int var10 = var3 >> var8;
         int var11 = var4 >> var8;
         int var12 = var10 * var11;
         IntBuffer var13 = BufferUtils.createIntBuffer(var12);
         int[] var14 = new int[var12];
         GL11.glGetTexImage(3553, var8, 32993, 33639, var13);
         var13.get(var14);
         BufferedImage var15 = new BufferedImage(var10, var11, 2);
         var15.setRGB(0, 0, var10, var11, var14, 0, var10);

         try {
            ImageIO.write(var15, "png", var21);
            Config.info("Exported: " + var21);
         } catch (Exception var17) {
            Config.warn("Error writing: " + var21);
            Config.warn(var17.getClass().getName() + ": " + var17.getMessage());
         }

         var8++;
      }
   }

   public static void updateSpriteMipmaps(TextureAtlasSprite var0, int var1) {
      int var3 = var0.getIconWidth();
      int var4 = var0.getIconHeight();
      if (var0.getFrameCount() < 1) {
         ArrayList var5 = new ArrayList();
         int[][] var6 = new int[var1 + 1][];
         int[] var7 = new int[var3 * var4];
         var6[0] = var7;
         var5.add(var6);
         var0.setFramesTextureData(var5);
      }

      ArrayList var13 = new ArrayList();
      int var14 = var0.getFrameCount();
      int var15 = 0;
      if (var15 < var14) {
         int[] var8 = computeValueArray(var0, var15, 0);
         if (var8 == null || var8.length < 1) {
            var8 = new int[var3 * var4];
         }

         if (var8.length != var3 * var4) {
            int var9 = (int)Math.round(Math.sqrt(var8.length));
            if (var9 * var9 != var8.length) {
               var8 = new int[1];
               var9 = 1;
            }

            BufferedImage var10 = new BufferedImage(var9, var9, 2);
            var10.setRGB(0, 0, var9, var9, var8, 0, var9);
            BufferedImage var11 = computeBufferedImage(var10, var3);
            int[] var12 = new int[var3 * var4];
            var11.getRGB(0, 0, var3, var4, var12, 0, var3);
            var8 = var12;
         }

         int[][] var17 = new int[var1 + 1][];
         var17[0] = var8;
         var13.add(var17);
         var15++;
      }

      var0.setFramesTextureData(var13);
      var0.generateMipmaps(var1);
   }

   public static int[] computeValueArray(TextureAtlasSprite var0, int var1, int var2) {
      List var3 = var0.copyFramesTextureData();
      if (var3.size() <= var1) {
         return null;
      }

      int[][] var4 = (int[][])var3.get(var1);
      return var4 != null && var4.length > var2 ? var4[var2] : null;
   }

   public static int getMaxTextureSize() {
      int var1 = 65536;
      if (var1 > 0) {
         GlStateManager.texImage2D(32868, 0, 6408, var1, var1, 0, 6408, 5121, null);
         int var2 = GL11.glGetError();
         int var3 = GlStateManager.getTexLevelParameteri(32868, 0, 4096);
         if (var3 != 0) {
            return var1;
         }

         var1 >>= 1;
      }

      return -1;
   }
}
