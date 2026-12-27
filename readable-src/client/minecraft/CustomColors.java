package client.minecraft;

import client.minecraft.optifine.CustomTextureManager;
import client.minecraft.optifine.FoliageColorizer;
import client.minecraft.optifine.GrassColorizer;
import client.util.BlockColorResolver;
import client.util.PositionInterpolator;
import client.util.ResourcePackUtil;
import client.util.StringPathUtils;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.BlockStem;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

public class CustomColors {
   public static String paletteFormat = "vanilla";
   public static CustomColormap customColormap = null;
   public static CustomColormap customColormap_2 = null;
   public static CustomColormap customColormap_3 = null;
   public static CustomColormap customColormap_4 = null;
   public static CustomColormap customColormap_5 = null;
   public static CustomColormap[] customColormapArray = null;
   public static CustomColormap[][] customColormapMatrix = null;
   public static CustomColormap customColormap_6 = null;
   public static final PositionInterpolator positionInterpolator = new PositionInterpolator();
   public static CustomColormap customColormap_7 = null;
   public static final PositionInterpolator positionInterpolator_2 = new PositionInterpolator();
   public static CustomColormap customColormap_8 = null;
   public static final PositionInterpolator positionInterpolator_3 = new PositionInterpolator();
   public static CustomColormap customColormap_9 = null;
   public static final PositionInterpolator positionInterpolator_4 = new PositionInterpolator();
   public static LightmapBlender[] lightmapBlenderArray = null;
   public static int minLightmapDimension = 0;
   public static CustomColormap customColormap_10 = null;
   public static CustomColormap customColormap_11 = null;
   public static int xpOrbTime = -1;
   public static CustomColormap customColormap_12 = null;
   public static CustomColormap customColormap_13 = null;
   public static CustomColormap customColormap_14 = null;
   public static CustomColormap customColormap_15 = null;
   public static CustomColormap customColormap_16 = null;
   public static boolean useDefaultColors = true;
   public static int waterParticleColor = -1;
   public static int portalParticleColor = -1;
   public static int lilyPadColor = -1;
   public static int xpBarTextColor = -1;
   public static int bossTextColor = -1;
   public static int signTextColor = -1;
   public static Vec3 vec3 = null;
   public static Vec3 vec3_2 = null;
   public static Vec3 vec3_3 = null;
   public static int[] valueArray = null;
   public static int[] valueArray_2 = null;
   public static float[][] amountMatrix = null;
   public static float[][] amountMatrix_2 = null;
   public static int[] valueArray_3 = null;
   public static int[] valueArray_4 = null;
   public static int[] valueArray_5 = null;
   public static final IBlockState iBlockState;
   public static final IBlockState iBlockState_2;
   public static Random random;
   public static final BlockColorizer blockColorizer;
   public static final BlockColorizer blockColorizer_2;
   public static final BlockColorizer blockColorizer_3;
   public static final BlockColorizer blockColorizer_4;
   public static final BlockColorizer blockColorizer_5;

   public static void reloadColors() {
      paletteFormat = "vanilla";
      customColormap = null;
      customColormap_3 = null;
      customColormap_2 = null;
      customColormap_5 = null;
      customColormap_4 = null;
      customColormap_6 = null;
      customColormap_7 = null;
      customColormap_8 = null;
      customColormap_9 = null;
      customColormap_10 = null;
      customColormap_11 = null;
      xpOrbTime = -1;
      customColormap_12 = null;
      customColormap_13 = null;
      customColormap_16 = null;
      lightmapBlenderArray = null;
      waterParticleColor = -1;
      portalParticleColor = -1;
      lilyPadColor = -1;
      xpBarTextColor = -1;
      bossTextColor = -1;
      signTextColor = -1;
      vec3 = null;
      vec3_2 = null;
      vec3_3 = null;
      customColormapArray = null;
      customColormapMatrix = null;
      useDefaultColors = true;
      valueArray = null;
      valueArray_2 = null;
      amountMatrix = null;
      amountMatrix_2 = null;
      valueArray_3 = null;
      updateMapColors(valueArray_4);
      valueArray_5 = null;
      paletteFormat = getPropertyValue("mcpatcher/color.properties", "palette.format", CustomColormap.textArray, "vanilla");
      String var0 = "mcpatcher/colormap/";
      String[] var1 = new String[]{"water.png", "watercolorX.png"};
      customColormap = computeCustomColormap(var0, var1, 256, 256);
      updateColorBlending();
      if (Config.isCustomColors()) {
         String[] var2 = new String[]{"pine.png", "pinecolor.png"};
         customColormap_2 = computeCustomColormap(var0, var2, 256, 256);
         String[] var3 = new String[]{"birch.png", "birchcolor.png"};
         customColormap_3 = computeCustomColormap(var0, var3, 256, 256);
         String[] var4 = new String[]{"swampgrass.png", "swampgrasscolor.png"};
         customColormap_5 = computeCustomColormap(var0, var4, 256, 256);
         String[] var5 = new String[]{"swampfoliage.png", "swampfoliagecolor.png"};
         customColormap_4 = computeCustomColormap(var0, var5, 256, 256);
         String[] var6 = new String[]{"sky0.png", "skycolor0.png"};
         customColormap_6 = computeCustomColormap(var0, var6, 256, 256);
         String[] var7 = new String[]{"fog0.png", "fogcolor0.png"};
         customColormap_7 = computeCustomColormap(var0, var7, 256, 256);
         String[] var8 = new String[]{"underwater.png", "underwatercolor.png"};
         customColormap_8 = computeCustomColormap(var0, var8, 256, 256);
         String[] var9 = new String[]{"underlava.png", "underlavacolor.png"};
         customColormap_9 = computeCustomColormap(var0, var9, 256, 256);
         String[] var10 = new String[]{"redstone.png", "redstonecolor.png"};
         customColormap_10 = computeCustomColormap(var0, var10, 16, 1);
         customColormap_11 = computeCustomColormap(var0 + "xporb.png", -1, -1);
         customColormap_12 = computeCustomColormap(var0 + "durability.png", -1, -1);
         String[] var11 = new String[]{"stem.png", "stemcolor.png"};
         customColormap_13 = computeCustomColormap(var0, var11, 8, 1);
         customColormap_15 = computeCustomColormap(var0 + "pumpkinstem.png", 8, 1);
         customColormap_14 = computeCustomColormap(var0 + "melonstem.png", 8, 1);
         String[] var12 = new String[]{"myceliumparticle.png", "myceliumparticlecolor.png"};
         customColormap_16 = computeCustomColormap(var0, var12, -1, -1);
         Pair var13 = getPair();
         lightmapBlenderArray = (LightmapBlender[])var13.getLeft();
         minLightmapDimension = (Integer)var13.getRight();
         loadColorProperties("mcpatcher/color.properties");
         customColormapMatrix = computeCustomColormapMatrix(new String[]{var0 + "custom/", var0 + "blocks/"}, customColormapArray, 256, 256);
         updateColorBlending();
      }

   }

   public static String getPropertyValue(String var0, String var1, String[] var2, String var3) {
      try {
         ResourceLocation var4 = new ResourceLocation(var0);
         InputStream var5 = Config.getResourceStream(var4);
         if (var5 == null) {
            return var3;
         } else {
            OrderedProperties var6 = new OrderedProperties();
            ((Properties)var6).load(var5);
            var5.close();
            String var7 = ((Properties)var6).getProperty(var1);
            if (var7 == null) {
               return var3;
            } else {
               List var8 = Arrays.asList(var2);
               if (!var8.contains(var7)) {
                  logError("Invalid value: " + var1 + "=" + var7);
                  logError("Expected values: " + Config.join((Object[])var2));
                  return var3;
               } else {
                  logInfo(var1 + "=" + var7);
                  return var7;
               }
            }
         }
      } catch (FileNotFoundException var9) {
         return var3;
      } catch (IOException var10) {
         var10.printStackTrace();
         return var3;
      }
   }

   public static Pair getPair() {
      String var1 = "mcpatcher/lightmap/world";
      String var2 = ".png";
      String[] var3 = ResourcePackUtil.computeTextArray(var1, var2);
      HashMap var4 = new HashMap();

      for(int var5 = 0; var5 < var3.length; ++var5) {
         String var6 = var3[var5];
         String var7 = StringPathUtils.stripPrefixAndSuffix(var6, var1, var2);
         int var8 = Config.parseInt(var7, Integer.MIN_VALUE);
         if (var8 == Integer.MIN_VALUE) {
            logError("Invalid dimension ID: " + var7 + ", path: " + var6);
         } else {
            var4.put(var8, var6);
         }
      }

      Set var22 = var4.keySet();
      Integer[] var23 = (Integer[])var22.toArray(new Integer[var22.size()]);
      Arrays.sort(var23);
      if (var23.length <= 0) {
         return new ImmutablePair((Object)null, 0);
      } else {
         int var24 = var23[0];
         int var25 = var23[var23.length - 1];
         int var9 = var25 - var24 + 1;
         CustomColormap[] var10 = new CustomColormap[var9];

         for(int var11 = 0; var11 < var23.length; ++var11) {
            Integer var12 = var23[var11];
            String var13 = (String)var4.get(var12);
            CustomColormap var14 = computeCustomColormap(var13, -1, -1);
            if (var14 != null) {
               if (var14.getWidth() < 16) {
                  logError("Invalid lightmap width: " + var14.getWidth() + ", path: " + var13);
               } else {
                  int var15 = var12 - var24;
                  var10[var15] = var14;
               }
            }
         }

         LightmapBlender[] var26 = new LightmapBlender[var10.length];

         for(int var27 = 0; var27 < var10.length; ++var27) {
            CustomColormap var28 = var10[var27];
            if (var28 != null) {
               String var29 = var28.blockName;
               String var30 = var28.basePath;
               CustomColormap var16 = computeCustomColormap(var30 + "/" + var29 + "_rain.png", -1, -1);
               CustomColormap var17 = computeCustomColormap(var30 + "/" + var29 + "_thunder.png", -1, -1);
               CustomLightmap var18 = new CustomLightmap(var28);
               CustomLightmap var19 = var16 != null ? new CustomLightmap(var16) : null;
               CustomLightmap var20 = var17 != null ? new CustomLightmap(var17) : null;
               LightmapBlender var21 = new LightmapBlender(var18, var19, var20);
               var26[var27] = var21;
            }
         }

         return new ImmutablePair(var26, var24);
      }
   }

   public static int getImageHeight(String var0, int var1) {
      try {
         InputStream var2 = Config.getResourceStream(new ResourceLocation(var0));
         if (var2 == null) {
            return var1;
         } else {
            BufferedImage var3 = ImageIO.read(var2);
            var2.close();
            return var3 == null ? var1 : var3.getHeight();
         }
      } catch (IOException var4) {
         return var1;
      }
   }

   public static void loadColorProperties(String var0) {
      try {
         ResourceLocation var1 = new ResourceLocation(var0);
         InputStream var2 = Config.getResourceStream(var1);
         if (var2 == null) {
            return;
         }

         logInfo("Loading " + var0);
         OrderedProperties var3 = new OrderedProperties();
         ((Properties)var3).load(var2);
         var2.close();
         waterParticleColor = getFirstColor(var3, new String[]{"particle.water", "drop.water"});
         portalParticleColor = getColor(var3, "particle.portal");
         lilyPadColor = getColor(var3, "lilypad");
         xpBarTextColor = getColor(var3, "text.xpbar");
         bossTextColor = getColor(var3, "text.boss");
         signTextColor = getColor(var3, "text.sign");
         vec3 = computeVec3(var3, "fog.nether");
         vec3_2 = computeVec3(var3, "fog.end");
         vec3_3 = computeVec3(var3, "sky.end");
         customColormapArray = computeCustomColormapArray(var3, var0);
         valueArray = computeValueArray(var3, var0, "egg.shell.", "Spawn egg shell");
         valueArray_2 = computeValueArray(var3, var0, "egg.spots.", "Spawn egg spot");
         amountMatrix = computeAmountMatrix(var3, var0, "collar.", "Wolf collar");
         amountMatrix_2 = computeAmountMatrix(var3, var0, "sheep.", "Sheep");
         valueArray_3 = computeValueArray_2(var3, var0, "text.code.", "Text");
         int[] var4 = computeValueArray_3(var3, var0, "map.", "Map");
         if (var4 != null) {
            if (valueArray_4 == null) {
               valueArray_4 = getValueArray();
            }

            updateMapColors(var4);
         }

         valueArray_5 = computeValueArray_4(var3, var0, "potion.", "Potion");
         xpOrbTime = Config.parseInt(((Properties)var3).getProperty("xporb.time"), -1);
      } catch (FileNotFoundException var5) {
      } catch (IOException var6) {
         var6.printStackTrace();
      }

   }

   public static CustomColormap[] computeCustomColormapArray(Properties var0, String var1) {
      ArrayList var3 = new ArrayList();
      String var4 = "palette.block.";
      HashMap var5 = new HashMap();
      Iterator var6 = var0.keySet().iterator();
      if (var6.hasNext()) {
         Object var7 = var6.next();
         String var8 = (String)var7;
         String var9 = var0.getProperty(var8);
         if (var8.startsWith(var4)) {
            var5.put(var8, var9);
         }
      }

      String[] var17 = (String[])var5.keySet().toArray(new String[var5.size()]);
      int var18 = 0;
      if (var18 < var17.length) {
         String var21 = var17[var18];
         String var22 = var0.getProperty(var21);
         logInfo("Block palette: " + var21 + " = " + var22);
         String var10 = var21.substring(var4.length());
         String var11 = CustomTextureManager.getDirectory(var1);
         var10 = CustomTextureManager.normalizeResourcePath(var10, var11);
         CustomColormap var12 = computeCustomColormap(var10, 256, 256);
         if (var12 == null) {
            logError("Colormap not found: " + var10);
         }

         ConnectedParser var13 = new ConnectedParser("CustomColors");
         MatchBlock[] var14 = var13.computeMatchBlockArray(var22);
         if (var14 != null && var14.length > 0) {
            int var15 = 0;
            if (var15 < var14.length) {
               MatchBlock var16 = var14[var15];
               var12.processMatchBlock(var16);
               ++var15;
            }

            var3.add(var12);
         }

         logError("Invalid match blocks: " + var22);
         ++var18;
      }

      if (var3.size() <= 0) {
         return null;
      } else {
         CustomColormap[] var20 = (CustomColormap[])var3.toArray(new CustomColormap[var3.size()]);
         return var20;
      }
   }

   public static CustomColormap[][] computeCustomColormapMatrix(String[] var0, CustomColormap[] var1, int var2, int var3) {
      String[] var5 = ResourcePackUtil.computeTextArray(var0, new String[]{".properties"});
      Arrays.sort(var5);
      ArrayList var6 = new ArrayList();
      int var7 = 0;
      if (var7 < var5.length) {
         String var8 = var5[var7];
         logInfo("Block colormap: " + var8);

         try {
            ResourceLocation var9 = new ResourceLocation("minecraft", var8);
            InputStream var10 = Config.getResourceStream(var9);
            if (var10 == null) {
               logError("File not found: " + var8);
            }

            OrderedProperties var11 = new OrderedProperties();
            ((Properties)var11).load(var10);
            var10.close();
            CustomColormap var12 = new CustomColormap(var11, var8, var2, var3, paletteFormat);
            if (var12.initPalette(var8) && var12.validateBlocks(var8)) {
               addColormapToMatrix(var12, var6);
            }
         } catch (FileNotFoundException var13) {
            logError("File not found: " + var8);
         } catch (Exception var14) {
            var14.printStackTrace();
         }

         ++var7;
      }

      if (var1 != null) {
         var7 = 0;
         if (var7 < var1.length) {
            CustomColormap var19 = var1[var7];
            addColormapToMatrix(var19, var6);
            ++var7;
         }
      }

      if (var6.size() <= 0) {
         return null;
      } else {
         CustomColormap[][] var18 = getCustomColormapMatrixForList(var6);
         return var18;
      }
   }

   public static void addColormapToMatrix(CustomColormap var0, List var1) {
      int[] var3 = var0.getValueArray();
      if (var3 != null && var3.length > 0) {
         int var4 = 0;
         if (var4 < var3.length) {
            int var5 = var3[var4];
            if (var5 < 0) {
               logError("Invalid block ID: " + var5);
            }

            addColormapAtIndex(var0, var1, var5);
            ++var4;
         }
      }

      logError("No match blocks: " + Config.join(var3));
   }

   public static void addColormapAtIndex(CustomColormap var0, List var1, int var2) {
      if (var2 >= var1.size()) {
         var1.add((Object)null);
      }

      Object var4 = (List)var1.get(var2);
      if (var4 == null) {
         var4 = new ArrayList();
         ((List)var4).set(var2, var4);
      }

      ((List)var4).add(var0);
   }

   public static CustomColormap[][] getCustomColormapMatrixForList(List var0) {
      CustomColormap[][] var2 = new CustomColormap[var0.size()][];

      for(int var3 = 0; var3 < var0.size(); ++var3) {
         List var4 = (List)var0.get(var3);
         if (var4 != null) {
            CustomColormap[] var5 = (CustomColormap[])var4.toArray(new CustomColormap[var4.size()]);
            var2[var3] = var5;
         }
      }

      return var2;
   }

   public static int getFirstColor(Properties var0, String[] var1) {
      int var3 = 0;
      if (var3 < var1.length) {
         String var4 = var1[var3];
         int var5 = getColor(var0, var4);
         if (var5 >= 0) {
            return var5;
         }

         ++var3;
      }

      return -1;
   }

   public static int getColor(Properties var0, String var1) {
      String var2 = var0.getProperty(var1);
      if (var2 == null) {
         return -1;
      } else {
         var2 = var2.trim();
         int var3 = parseColor(var2);
         if (var3 < 0) {
            logError("Invalid color: " + var1 + " = " + var2);
            return var3;
         } else {
            logInfo(var1 + " = " + var2);
            return var3;
         }
      }
   }

   public static int parseColor(String var0) {
      if (var0 == null) {
         return -1;
      } else {
         var0 = var0.trim();

         try {
            int var1 = Integer.parseInt(var0, 16) & 16777215;
            return var1;
         } catch (NumberFormatException var2) {
            return -1;
         }
      }
   }

   public static Vec3 computeVec3(Properties var0, String var1) {
      int var2 = getColor(var0, var1);
      if (var2 < 0) {
         return null;
      } else {
         int var3 = var2 >> 16 & 255;
         int var4 = var2 >> 8 & 255;
         int var5 = var2 & 255;
         float var6 = (float)var3 / 255.0F;
         float var7 = (float)var4 / 255.0F;
         float var8 = (float)var5 / 255.0F;
         return new Vec3((double)var6, (double)var7, (double)var8);
      }
   }

   public static CustomColormap computeCustomColormap(String var0, String[] var1, int var2, int var3) {
      int var5 = 0;
      if (var5 < var1.length) {
         String var6 = var1[var5];
         var6 = var0 + var6;
         CustomColormap var7 = computeCustomColormap(var6, var2, var3);
         if (var7 != null) {
            return var7;
         }

         ++var5;
      }

      return null;
   }

   public static CustomColormap computeCustomColormap(String var0, int var1, int var2) {
      try {
         ResourceLocation var4 = new ResourceLocation(var0);
         if (!Config.hasResource(var4)) {
            return null;
         } else {
            logInfo("Colormap " + var0);
            OrderedProperties var5 = new OrderedProperties();
            String var6 = StringPathUtils.replaceSuffix(var0, ".png", ".properties");
            ResourceLocation var7 = new ResourceLocation(var6);
            if (Config.hasResource(var7)) {
               InputStream var8 = Config.getResourceStream(var7);
               ((Properties)var5).load(var8);
               var8.close();
               logInfo("Colormap properties: " + var6);
            }

            ((Properties)var5).put("format", paletteFormat);
            ((Properties)var5).put("source", var0);
            CustomColormap var10 = new CustomColormap(var5, var0, var1, var2, paletteFormat);
            return !var10.initPalette(var0) ? null : var10;
         }
      } catch (Exception var9) {
         var9.printStackTrace();
         return null;
      }
   }

   public static void updateColorBlending() {
      useDefaultColors = customColormap_3 == null && customColormap_2 == null && customColormap_5 == null && customColormap_4 == null && Config.isSwampColors() && Config.isSmoothBiomes();
   }

   public static int getQuadColor(BakedQuad var0, IBlockState var1, IBlockAccess var2, BlockPos var3, BlockRenderContext var4) {
      Block var6 = var1.getBlock();
      IBlockState var7 = var4.getIBlockState();
      if (customColormapMatrix != null) {
         if (!var0.hasTintIndex()) {
            if (var6 == Blocks.grass) {
               var7 = iBlockState;
            }

            if (var6 == Blocks.redstone_wire) {
               return -1;
            }
         }

         if (var6 == Blocks.double_plant && var4.getBlockMetadata() >= 8) {
            var3 = var3.down();
            var7 = var2.getBlockState(var3);
         }

         CustomColormap var8 = getCustomColormapForIBlockState(var7);
         if (var8 != null) {
            if (Config.isSmoothBiomes() && !var8.isUsingDefaultColor()) {
               return getAverageColor(var1, var2, var3, var8, var4.getCachedBlockPos());
            }

            return var8.getColorAtPosition(var2, var3);
         }
      }

      if (!var0.hasTintIndex()) {
         return -1;
      } else if (var6 == Blocks.waterlily) {
         return getLilyPadColor(var2, var3);
      } else if (var6 == Blocks.redstone_wire) {
         return getIntForIBlockState(var4.getIBlockState());
      } else if (var6 instanceof BlockStem) {
         return getStemColor(var6, var2, var3, var4);
      } else if (useDefaultColors) {
         return -1;
      } else {
         int var10 = var4.getBlockMetadata();
         BlockColorizer var9;
         if (var6 != Blocks.grass && var6 != Blocks.tallgrass && var6 != Blocks.double_plant) {
            if (var6 == Blocks.double_plant) {
               var9 = blockColorizer;
               if (var10 >= 8) {
                  var3 = var3.down();
               }
            } else if (var6 == Blocks.leaves) {
               switch (var10 & 3) {
                  case 0 -> var9 = blockColorizer_2;
                  case 1 -> var9 = blockColorizer_3;
                  case 2 -> var9 = blockColorizer_4;
                  default -> var9 = blockColorizer_2;
               }
            } else if (var6 == Blocks.leaves2) {
               var9 = blockColorizer_2;
            } else {
               if (var6 != Blocks.vine) {
                  return -1;
               }

               var9 = blockColorizer_2;
            }
         } else {
            var9 = blockColorizer;
         }

         return Config.isSmoothBiomes() && !var9.isUsingDefaultColor() ? getAverageColor(var1, var2, var3, var9, var4.getCachedBlockPos()) : var9.getColorAtPos(var7, var2, var3);
      }
   }

   public static BiomeGenBase computeBiomeGenBase(IBlockAccess var0, BlockPos var1) {
      BiomeGenBase var2 = var0.getBiomeGenForCoords(var1);
      if (var2 == BiomeGenBase.swampland && !Config.isSwampColors()) {
         var2 = BiomeGenBase.plains;
      }

      return var2;
   }

   public static CustomColormap getCustomColormapForIBlockState(IBlockState var0) {
      if (customColormapMatrix == null) {
         return null;
      } else if (!(var0 instanceof BlockStateBase)) {
         return null;
      } else {
         BlockStateBase var2 = (BlockStateBase)var0;
         int var3 = var2.k();
         if (var3 >= 0 && var3 < customColormapMatrix.length) {
            CustomColormap[] var4 = customColormapMatrix[var3];
            if (var4 == null) {
               return null;
            } else {
               for(int var5 = 0; var5 < var4.length; ++var5) {
                  CustomColormap var6 = var4[var5];
                  if (var6.isBlockStateBase(var2)) {
                     return var6;
                  }
               }

               return null;
            }
         } else {
            return null;
         }
      }
   }

   public static int getAverageColor(IBlockState var0, IBlockAccess var1, BlockPos var2, BlockColorizer var3, CachedBlockPos var4) {
      int var6 = 0;
      int var7 = 0;
      int var8 = 0;
      int var9 = var2.getX();
      int var10 = var2.getY();
      int var11 = var2.getZ();
      int var13 = var9 - 1;
      if (var13 <= var9 + 1) {
         int var14 = var11 - 1;
         if (var14 <= var11 + 1) {
            var4.setPosition(var13, var10, var14);
            int var15 = var3.getColorAtPos(var0, var1, var4);
            var6 += var15 >> 16 & 255;
            var7 += var15 >> 8 & 255;
            var8 += var15 & 255;
            ++var14;
         }

         ++var13;
      }

      var13 = var6 / 9;
      int var19 = var7 / 9;
      int var20 = var8 / 9;
      return var13 << 16 | var19 << 8 | var20;
   }

   public static int getBlockColor(IBlockAccess var0, IBlockState var1, BlockPos var2, BlockRenderContext var3) {
      Block var4 = var1.getBlock();
      Object var5 = getCustomColormapForIBlockState(var1);
      if (var5 == null && var1.getBlock().getMaterial() == Material.water) {
         var5 = blockColorizer_5;
      }

      return var5 == null ? var4.colorMultiplier(var0, var2, 0) : (Config.isSmoothBiomes() && !((BlockColorizer)var5).isUsingDefaultColor() ? getAverageColor(var1, var0, var2, (BlockColorizer)var5, var3.getCachedBlockPos()) : ((BlockColorizer)var5).getColorAtPos(var1, var0, var2));
   }

   public static void processEntityFX(EntityFX var0) {
      if (portalParticleColor >= 0) {
         int var1 = portalParticleColor;
         int var2 = var1 >> 16 & 255;
         int var3 = var1 >> 8 & 255;
         int var4 = var1 & 255;
         float var5 = (float)var2 / 255.0F;
         float var6 = (float)var3 / 255.0F;
         float var7 = (float)var4 / 255.0F;
         var0.setRBGColorF(var5, var6, var7);
      }

   }

   public static void processEntityFX_2(EntityFX var0) {
      if (customColormap_16 != null) {
         int var1 = customColormap_16.getRandomColor();
         int var2 = var1 >> 16 & 255;
         int var3 = var1 >> 8 & 255;
         int var4 = var1 & 255;
         float var5 = (float)var2 / 255.0F;
         float var6 = (float)var3 / 255.0F;
         float var7 = (float)var4 / 255.0F;
         var0.setRBGColorF(var5, var6, var7);
      }

   }

   public static int getIntForIBlockState(IBlockState var0) {
      if (customColormap_10 == null) {
         return -1;
      } else {
         int var1 = getRedstonePower(var0, 15);
         int var2 = customColormap_10.getColorAtIndex(var1);
         return var2;
      }
   }

   public static void updateRedstoneParticleColor(EntityFX var0, IBlockAccess var1, double var2, double var4, double var6) {
      if (customColormap_10 != null) {
         IBlockState var8 = var1.getBlockState(new BlockPos(var2, var4, var6));
         int var9 = getRedstonePower(var8, 15);
         int var10 = customColormap_10.getColorAtIndex(var9);
         int var11 = var10 >> 16 & 255;
         int var12 = var10 >> 8 & 255;
         int var13 = var10 & 255;
         float var14 = (float)var11 / 255.0F;
         float var15 = (float)var12 / 255.0F;
         float var16 = (float)var13 / 255.0F;
         var0.setRBGColorF(var14, var15, var16);
      }

   }

   public static int getRedstonePower(IBlockState var0, int var1) {
      Block var2 = var0.getBlock();
      if (!(var2 instanceof BlockRedstoneWire)) {
         return var1;
      } else {
         Comparable var3 = var0.getValue(BlockRedstoneWire.POWER);
         if (!(var3 instanceof Integer)) {
            return var1;
         } else {
            Integer var4 = (Integer)var3;
            return var4;
         }
      }
   }

   public static float scaleXpOrbAngle(float var0) {
      if (xpOrbTime <= 0) {
         return var0;
      } else {
         float var1 = 628.0F / (float)xpOrbTime;
         return var0 * var1;
      }
   }

   public static int getXpOrbColor(float var0) {
      if (customColormap_11 == null) {
         return -1;
      } else {
         int var1 = (int)Math.round((double)((MathHelper.sin(var0) + 1.0F) * (float)(customColormap_11.getColorCount() - 1)) / (double)2.0F);
         int var2 = customColormap_11.getColorAtIndex(var1);
         return var2;
      }
   }

   public static int getDurabilityColor(int var0) {
      if (customColormap_12 == null) {
         return -1;
      } else {
         int var1 = var0 * customColormap_12.getColorCount() / 255;
         int var2 = customColormap_12.getColorAtIndex(var1);
         return var2;
      }
   }

   public static void updateWaterParticleColor(EntityFX var0, IBlockAccess var1, double var2, double var4, double var6, BlockRenderContext var8) {
      if (customColormap != null || customColormapMatrix != null || waterParticleColor >= 0) {
         BlockPos var9 = new BlockPos(var2, var4, var6);
         var8.reset(iBlockState_2, var9);
         int var10 = getBlockColor(var1, iBlockState_2, var9, var8);
         int var11 = var10 >> 16 & 255;
         int var12 = var10 >> 8 & 255;
         int var13 = var10 & 255;
         float var14 = (float)var11 / 255.0F;
         float var15 = (float)var12 / 255.0F;
         float var16 = (float)var13 / 255.0F;
         if (waterParticleColor >= 0) {
            int var17 = waterParticleColor >> 16 & 255;
            int var18 = waterParticleColor >> 8 & 255;
            int var19 = waterParticleColor & 255;
            var14 *= (float)var17 / 255.0F;
            var15 *= (float)var18 / 255.0F;
            var16 *= (float)var19 / 255.0F;
         }

         var0.setRBGColorF(var14, var15, var16);
      }

   }

   public static int getLilyPadColor(IBlockAccess var0, BlockPos var1) {
      return lilyPadColor < 0 ? Blocks.waterlily.colorMultiplier(var0, var1) : lilyPadColor;
   }

   public static Vec3 getVec3ForVec3(Vec3 var0) {
      return vec3 == null ? var0 : vec3;
   }

   public static Vec3 getVec3ForVec3_2(Vec3 var0) {
      return vec3_2 == null ? var0 : vec3_2;
   }

   public static Vec3 getVec3ForVec3_3(Vec3 var0) {
      return vec3_3 == null ? var0 : vec3_3;
   }

   public static Vec3 computeVec3(Vec3 var0, IBlockAccess var1, double var2, double var4, double var6) {
      if (customColormap_6 == null) {
         return var0;
      } else {
         int var8 = customColormap_6.getAverageColor(var1, var2, var4, var6, 3);
         int var9 = var8 >> 16 & 255;
         int var10 = var8 >> 8 & 255;
         int var11 = var8 & 255;
         float var12 = (float)var9 / 255.0F;
         float var13 = (float)var10 / 255.0F;
         float var14 = (float)var11 / 255.0F;
         float var15 = (float)var0.xCoord / 0.5F;
         float var16 = (float)var0.yCoord / 0.66275F;
         float var17 = (float)var0.zCoord;
         var12 *= var15;
         var13 *= var16;
         var14 *= var17;
         Vec3 var18 = positionInterpolator.computeVec3((double)var12, (double)var13, (double)var14);
         return var18;
      }
   }

   public static Vec3 computeVec3_2(Vec3 var0, IBlockAccess var1, double var2, double var4, double var6) {
      if (customColormap_7 == null) {
         return var0;
      } else {
         int var8 = customColormap_7.getAverageColor(var1, var2, var4, var6, 3);
         int var9 = var8 >> 16 & 255;
         int var10 = var8 >> 8 & 255;
         int var11 = var8 & 255;
         float var12 = (float)var9 / 255.0F;
         float var13 = (float)var10 / 255.0F;
         float var14 = (float)var11 / 255.0F;
         float var15 = (float)var0.xCoord / 0.753F;
         float var16 = (float)var0.yCoord / 0.8471F;
         float var17 = (float)var0.zCoord;
         var12 *= var15;
         var13 *= var16;
         var14 *= var17;
         Vec3 var18 = positionInterpolator_2.computeVec3((double)var12, (double)var13, (double)var14);
         return var18;
      }
   }

   public static Vec3 computeVec3(IBlockAccess var0, double var1, double var3, double var5) {
      return computeVec3(var0, var1, var3, var5, customColormap_8, positionInterpolator_3);
   }

   public static Vec3 computeVec3_2(IBlockAccess var0, double var1, double var3, double var5) {
      return computeVec3(var0, var1, var3, var5, customColormap_9, positionInterpolator_4);
   }

   public static Vec3 computeVec3(IBlockAccess var0, double var1, double var3, double var5, CustomColormap var7, PositionInterpolator var8) {
      if (var7 == null) {
         return null;
      } else {
         int var9 = var7.getAverageColor(var0, var1, var3, var5, 3);
         int var10 = var9 >> 16 & 255;
         int var11 = var9 >> 8 & 255;
         int var12 = var9 & 255;
         float var13 = (float)var10 / 255.0F;
         float var14 = (float)var11 / 255.0F;
         float var15 = (float)var12 / 255.0F;
         Vec3 var16 = var8.computeVec3((double)var13, (double)var14, (double)var15);
         return var16;
      }
   }

   public static int getStemColor(Block var0, IBlockAccess var1, BlockPos var2, BlockRenderContext var3) {
      CustomColormap var4 = customColormap_13;
      if (var0 == Blocks.pumpkin_stem && customColormap_15 != null) {
         var4 = customColormap_15;
      }

      if (var0 == Blocks.melon_stem && customColormap_14 != null) {
         var4 = customColormap_14;
      }

      if (var4 == null) {
         return -1;
      } else {
         int var5 = var3.getBlockMetadata();
         return var4.getColorAtIndex(var5);
      }
   }

   public static boolean isWorld(World var0, float var1, int[] var2, boolean var3, float var4) {
      if (var0 == null) {
         return false;
      } else if (lightmapBlenderArray == null) {
         return false;
      } else {
         int var5 = var0.provider.getDimensionId();
         int var6 = var5 - minLightmapDimension;
         if (var6 >= 0 && var6 < lightmapBlenderArray.length) {
            LightmapBlender var7 = lightmapBlenderArray[var6];
            return var7 != null && var7.isWorld(var0, var1, var2, var3, var4);
         } else {
            return false;
         }
      }
   }

   public static Vec3 computeVec3(Vec3 var0, World var1, Entity var2, float var3) {
      int var5 = var1.provider.getDimensionId();
      switch (var5) {
         case -1:
            var0 = getVec3ForVec3(var0);
         case 0:
            Minecraft var6 = Minecraft.getMinecraft();
            var0 = computeVec3_2(var0, var6.theWorld, var2.posX, var2.posY + (double)1.0F, var2.posZ);
         case 1:
            var0 = getVec3ForVec3_2(var0);
         default:
            return var0;
      }
   }

   public static Vec3 computeVec3_2(Vec3 var0, World var1, Entity var2, float var3) {
      int var5 = var1.provider.getDimensionId();
      switch (var5) {
         case 0:
            Minecraft var6 = Minecraft.getMinecraft();
            var0 = computeVec3(var0, var6.theWorld, var2.posX, var2.posY + (double)1.0F, var2.posZ);
         case 1:
            var0 = getVec3ForVec3_3(var0);
         default:
            return var0;
      }
   }

   public static int[] computeValueArray(Properties var0, String var1, String var2, String var3) {
      ArrayList var5 = new ArrayList();
      Set var6 = var0.keySet();
      int var7 = 0;

      for(Object var9 : var6) {
         String var10 = (String)var9;
         String var11 = var0.getProperty(var10);
         if (var10.startsWith(var2)) {
            String var12 = StringPathUtils.removePrefix(var10, var2);
            int var13 = EntityRegistryMap.getIdForName(var12);
            if (var13 < 0) {
               logError("Invalid spawn egg name: " + var10);
            } else {
               int var14 = parseColor(var11);
               if (var14 < 0) {
                  logError("Invalid spawn egg color: " + var10 + " = " + var11);
               } else {
                  while(var5.size() <= var13) {
                     var5.add(-1);
                  }

                  var5.set(var13, var14);
                  ++var7;
               }
            }
         }
      }

      if (var7 <= 0) {
         return null;
      } else {
         logInfo(var3 + " colors: " + var7);
         int[] var15 = new int[var5.size()];

         for(int var16 = 0; var16 < var15.length; ++var16) {
            var15[var16] = (Integer)var5.get(var16);
         }

         return var15;
      }
   }

   public static int getSpawnEggColor(ItemMonsterPlacer var0, ItemStack var1, int var2, int var3) {
      int var4 = var1.getMetadata();
      int[] var5 = var2 == 0 ? valueArray : valueArray_2;
      if (var5 == null) {
         return var3;
      } else if (var4 >= 0 && var4 < var5.length) {
         int var6 = var5[var4];
         return var6 < 0 ? var3 : var6;
      } else {
         return var3;
      }
   }

   public static int getSpawnEggColorForItem(ItemStack var0, int var1, int var2) {
      if (var0 == null) {
         return var2;
      } else {
         Item var3 = var0.getItem();
         return var3 == null ? var2 : (var3 instanceof ItemMonsterPlacer ? getSpawnEggColor((ItemMonsterPlacer)var3, var0, var1, var2) : var2);
      }
   }

   public static float[][] computeAmountMatrix(Properties var0, String var1, String var2, String var3) {
      EnumDyeColor[] var5 = EnumDyeColor.values();
      HashMap var6 = new HashMap();

      for(int var7 = 0; var7 < var5.length; ++var7) {
         EnumDyeColor var8 = var5[var7];
         var6.put(var8.getName(), var8);
      }

      float[][] var17 = new float[var5.length][];
      int var18 = 0;

      for(Object var10 : var0.keySet()) {
         String var11 = (String)var10;
         String var12 = var0.getProperty(var11);
         if (var11.startsWith(var2)) {
            String var13 = StringPathUtils.removePrefix(var11, var2);
            if (var13.equals("lightBlue")) {
               var13 = "light_blue";
            }

            EnumDyeColor var14 = (EnumDyeColor)var6.get(var13);
            int var15 = parseColor(var12);
            if (var14 != null && var15 >= 0) {
               float[] var16 = new float[]{(float)(var15 >> 16 & 255) / 255.0F, (float)(var15 >> 8 & 255) / 255.0F, (float)(var15 & 255) / 255.0F};
               var17[var14.ordinal()] = var16;
               ++var18;
            } else {
               logError("Invalid color: " + var11 + " = " + var12);
            }
         }
      }

      if (var18 <= 0) {
         return null;
      } else {
         logInfo(var3 + " colors: " + var18);
         return var17;
      }
   }

   public static float[] computeAmountArray(EnumDyeColor var0, float[][] var1, float[] var2) {
      if (var1 == null) {
         return var2;
      } else if (var0 == null) {
         return var2;
      } else {
         float[] var3 = var1[var0.ordinal()];
         return var3 == null ? var2 : var3;
      }
   }

   public static float[] computeAmountArray(EnumDyeColor var0, float[] var1) {
      return computeAmountArray(var0, amountMatrix, var1);
   }

   public static float[] computeAmountArray_2(EnumDyeColor var0, float[] var1) {
      return computeAmountArray(var0, amountMatrix_2, var1);
   }

   public static int[] computeValueArray_2(Properties var0, String var1, String var2, String var3) {
      int[] var5 = new int[32];
      Arrays.fill(var5, -1);
      int var6 = 0;

      for(Object var8 : var0.keySet()) {
         String var9 = (String)var8;
         String var10 = var0.getProperty(var9);
         if (var9.startsWith(var2)) {
            String var11 = StringPathUtils.removePrefix(var9, var2);
            int var12 = Config.parseInt(var11, -1);
            int var13 = parseColor(var10);
            if (var12 >= 0 && var12 < var5.length && var13 >= 0) {
               var5[var12] = var13;
               ++var6;
            } else {
               logError("Invalid color: " + var9 + " = " + var10);
            }
         }
      }

      if (var6 <= 0) {
         return null;
      } else {
         logInfo(var3 + " colors: " + var6);
         return var5;
      }
   }

   public static int getTextColor(int var0, int var1) {
      if (valueArray_3 == null) {
         return var1;
      } else if (var0 >= 0 && var0 < valueArray_3.length) {
         int var2 = valueArray_3[var0];
         return var2 < 0 ? var1 : var2;
      } else {
         return var1;
      }
   }

   public static int[] computeValueArray_3(Properties var0, String var1, String var2, String var3) {
      int[] var5 = new int[MapColor.mapColorArray.length];
      Arrays.fill(var5, -1);
      int var6 = 0;

      for(Object var8 : var0.keySet()) {
         String var9 = (String)var8;
         String var10 = var0.getProperty(var9);
         if (var9.startsWith(var2)) {
            String var11 = StringPathUtils.removePrefix(var9, var2);
            int var12 = getMapColorIndex(var11);
            int var13 = parseColor(var10);
            if (var12 >= 0 && var12 < var5.length && var13 >= 0) {
               var5[var12] = var13;
               ++var6;
            } else {
               logError("Invalid color: " + var9 + " = " + var10);
            }
         }
      }

      if (var6 <= 0) {
         return null;
      } else {
         logInfo(var3 + " colors: " + var6);
         return var5;
      }
   }

   public static int[] computeValueArray_4(Properties var0, String var1, String var2, String var3) {
      int[] var5 = new int[Potion.potionTypes.length];
      Arrays.fill(var5, -1);
      int var6 = 0;

      for(Object var8 : var0.keySet()) {
         String var9 = (String)var8;
         String var10 = var0.getProperty(var9);
         if (var9.startsWith(var2)) {
            int var11 = getPotionId(var9);
            int var12 = parseColor(var10);
            if (var11 >= 0 && var11 < var5.length && var12 >= 0) {
               var5[var11] = var12;
               ++var6;
            } else {
               logError("Invalid color: " + var9 + " = " + var10);
            }
         }
      }

      if (var6 <= 0) {
         return null;
      } else {
         logInfo(var3 + " colors: " + var6);
         return var5;
      }
   }

   public static int getPotionId(String var0) {
      if (var0.equals("potion.water")) {
         return 0;
      } else {
         Potion[] var2 = Potion.potionTypes;

         for(int var3 = 0; var3 < var2.length; ++var3) {
            Potion var4 = var2[var3];
            if (var4 != null && var4.getName().equals(var0)) {
               return var4.getId();
            }
         }

         return -1;
      }
   }

   public static int getPotionColor(int var0, int var1) {
      if (valueArray_5 == null) {
         return var1;
      } else if (var0 >= 0 && var0 < valueArray_5.length) {
         int var2 = valueArray_5[var0];
         return var2 < 0 ? var1 : var2;
      } else {
         return var1;
      }
   }

   public static int getMapColorIndex(String var0) {
      return var0 == null ? -1 : (var0.equals("air") ? MapColor.airColor.colorIndex : (var0.equals("grass") ? MapColor.grassColor.colorIndex : (var0.equals("sand") ? MapColor.sandColor.colorIndex : (var0.equals("cloth") ? MapColor.v.colorIndex : (var0.equals("tnt") ? MapColor.tntColor.colorIndex : (var0.equals("ice") ? MapColor.P.colorIndex : (var0.equals("iron") ? MapColor.G.colorIndex : (var0.equals("foliage") ? MapColor.o.colorIndex : (var0.equals("clay") ? MapColor.l.colorIndex : (var0.equals("dirt") ? MapColor.dirtColor.colorIndex : (var0.equals("stone") ? MapColor.stoneColor.colorIndex : (var0.equals("water") ? MapColor.d.colorIndex : (var0.equals("wood") ? MapColor.woodColor.colorIndex : (var0.equals("quartz") ? MapColor.quartzColor.colorIndex : (var0.equals("gold") ? MapColor.u.colorIndex : (var0.equals("diamond") ? MapColor.diamondColor.colorIndex : (var0.equals("lapis") ? MapColor.r.colorIndex : (var0.equals("emerald") ? MapColor.b.colorIndex : (var0.equals("podzol") ? MapColor.obsidianColor.colorIndex : (var0.equals("netherrack") ? MapColor.J.colorIndex : (!var0.equals("snow") && !var0.equals("white") ? (!var0.equals("adobe") && !var0.equals("orange") ? (var0.equals("magenta") ? MapColor.Q.colorIndex : (!var0.equals("light_blue") && !var0.equals("lightBlue") ? (var0.equals("yellow") ? MapColor.yellowColor.colorIndex : (var0.equals("lime") ? MapColor.limeColor.colorIndex : (var0.equals("pink") ? MapColor.a.colorIndex : (var0.equals("gray") ? MapColor.U.colorIndex : (var0.equals("silver") ? MapColor.L.colorIndex : (var0.equals("cyan") ? MapColor.y.colorIndex : (var0.equals("purple") ? MapColor.purpleColor.colorIndex : (var0.equals("blue") ? MapColor.s.colorIndex : (var0.equals("brown") ? MapColor.brownColor.colorIndex : (var0.equals("green") ? MapColor.greenColor.colorIndex : (var0.equals("red") ? MapColor.redColor.colorIndex : (var0.equals("black") ? MapColor.blackColor.colorIndex : -1)))))))))))) : MapColor.H.colorIndex)) : MapColor.adobeColor.colorIndex) : MapColor.p.colorIndex)))))))))))))))))))));
   }

   public static int[] getValueArray() {
      MapColor[] var1 = MapColor.mapColorArray;
      int[] var2 = new int[var1.length];
      Arrays.fill(var2, -1);
      int var3 = 0;
      if (var3 < var1.length && var3 < var2.length) {
         MapColor var4 = var1[var3];
         if (var4 != null) {
            var2[var3] = var4.colorValue;
         }

         ++var3;
      }

      return var2;
   }

   public static void updateMapColors(int[] var0) {
      if (var0 != null) {
         MapColor[] var2 = MapColor.mapColorArray;
         boolean var3 = false;
         int var4 = 0;
         if (var4 < var2.length && var4 < var0.length) {
            MapColor var5 = var2[var4];
            if (var5 != null) {
               int var6 = var0[var4];
               if (var6 >= 0 && var5.colorValue != var6) {
                  var5.colorValue = var6;
                  var3 = true;
               }
            }

            ++var4;
         }

         if (var3) {
            Minecraft.getMinecraft().getTextureManager().V();
         }
      }

   }

   public static void logInfo(String var0) {
      Config.info("CustomColors: " + var0);
   }

   public static void logError(String var0) {
      Config.warn("CustomColors: " + var0);
   }

   public static int getXpBarTextColor(int var0) {
      return xpBarTextColor < 0 ? var0 : xpBarTextColor;
   }

   public static int getBossTextColor(int var0) {
      return bossTextColor < 0 ? var0 : bossTextColor;
   }

   public static int getSignTextColor(int var0) {
      return signTextColor < 0 ? var0 : signTextColor;
   }

   static {
      iBlockState = Blocks.dirt.getDefaultState();
      iBlockState_2 = Blocks.water.getDefaultState();
      random = new Random();
      blockColorizer = new BiomeColorProvider();
      blockColorizer_2 = new GrassColorizer();
      blockColorizer_3 = new BlockColorResolver();
      blockColorizer_4 = new BlockColorProvider();
      blockColorizer_5 = new FoliageColorizer();
   }
}
