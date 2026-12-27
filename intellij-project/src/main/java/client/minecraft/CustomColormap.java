package client.minecraft;

import client.minecraft.optifine.CustomTextureManager;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;

public class CustomColormap implements BlockColorizer {
   public String blockName = null;
   public String basePath = null;
   public int format = -1;
   public MatchBlock[] matchBlockArray = null;
   public String source = null;
   public int fixedColor = -1;
   public int yVariance = 0;
   public int yOffset = 0;
   public int width = 0;
   public int height = 0;
   public int[] valueArray = null;
   public float[][] amountMatrix = null;
   public static final int FORMAT_INVALID = -1;
   public static final int FORMAT_VANILLA = 0;
   public static final int FORMAT_GRID = 1;
   public static final int FORMAT_FIXED = 2;
   public static final String VANILLA = "vanilla";
   public static final String GRID = "grid";
   public static final String FIXED = "fixed";
   public static final String[] textArray = new String[]{"vanilla", "grid", "fixed"};
   public static final String FORMAT = "format";
   public static final String BLOCKS = "blocks";
   public static final String SOURCE = "source";
   public static final String COLOR = "color";
   public static final String YVARIANCE = "yVariance";
   public static final String YOFFSET = "yOffset";
   public static final Integer[] intValArray = new Integer[]{null, null, 2};

   public CustomColormap(Properties var1, String var2, int var3, int var4, String var5) {
      ConnectedParser var6 = new ConnectedParser("Colormap");
      this.blockName = var6.getBaseName(var2);
      this.basePath = var6.getDirectory(var2);
      this.format = this.parseFormat(var1.getProperty("format", var5));
      this.matchBlockArray = var6.computeMatchBlockArray(var1.getProperty("blocks"));
      this.source = resolveSourcePath(var1.getProperty("source"), var2, this.basePath);
      this.fixedColor = ConnectedParser.parseHexInt(var1.getProperty("color"), -1);
      this.yVariance = var6.parseInt(var1.getProperty("yVariance"), 0);
      this.yOffset = var6.parseInt(var1.getProperty("yOffset"), 0);
      this.width = var3;
      this.height = var4;
   }

   public int parseFormat(String var1) {
      if (var1 == null) {
         return 0;
      } else {
         var1 = var1.trim();
         if (var1.equals("vanilla")) {
            return 0;
         } else if (var1.equals("grid")) {
            return 1;
         } else if (var1.equals("fixed")) {
            return 2;
         } else {
            logError("Unknown format: " + var1);
            return -1;
         }
      }
   }

   public boolean initPalette(String var1) {
      if (this.format != 0 && this.format != 1) {
         if (this.format != 2) {
            return false;
         }

         if (this.fixedColor >= 0) {
            return true;
         }

         this.fixedColor = 16777215;
      }

      if (this.source == null) {
         logError("Source not defined: " + var1);
         return false;
      } else {
         this.loadPalette();
         if (this.valueArray == null) {
            return false;
         } else {
            if (this.fixedColor < 0) {
               if (this.format == 0) {
                  this.fixedColor = this.getColorAt(127, 127);
               }

               if (this.format == 1) {
                  this.fixedColor = this.getGridColor(BiomeGenBase.plains, new BlockPos(0, 64, 0));
               }
            }

            return true;
         }
      }
   }

   public boolean validateBlocks(String var1) {
      if (this.matchBlockArray == null) {
         this.matchBlockArray = this.getMatchBlockArray();
         if (this.matchBlockArray == null) {
            logError("Match blocks not defined: " + var1);
            return false;
         }
      }

      return true;
   }

   public MatchBlock[] getMatchBlockArray() {
      Block var1 = Block.getBlockFromName(this.blockName);
      if (var1 != null) {
         return new MatchBlock[]{new MatchBlock(Block.getIdFromBlock(var1))};
      } else {
         Pattern var2 = Pattern.compile("^block([0-9]+).*$");
         Matcher var3 = var2.matcher(this.blockName);
         if (var3.matches()) {
            String var4 = var3.group(1);
            int var5 = Config.parseInt(var4, -1);
            if (var5 >= 0) {
               return new MatchBlock[]{new MatchBlock(var5)};
            }
         }

         ConnectedParser var6 = new ConnectedParser("Colormap");
         MatchBlock[] var7 = var6.computeMatchBlockArray_2(this.blockName);
         return var7;
      }
   }

   public void loadPalette() {
      try {
         this.valueArray = null;
         if (this.source == null) {
            return;
         }

         String var1 = this.source + ".png";
         ResourceLocation var2 = new ResourceLocation(var1);
         InputStream var3 = Config.getResourceStream(var2);
         if (var3 == null) {
            return;
         }

         BufferedImage var4 = net.minecraft.client.renderer.texture.TextureUtil.readBufferedImage(var3);
         if (var4 == null) {
            return;
         }

         int var5 = var4.getWidth();
         int var6 = var4.getHeight();
         boolean var7 = this.width < 0 || this.width == var5;
         boolean var8 = this.height < 0 || this.height == var6;
         if (!var7 || !var8) {
            int var10 = this.height;
            int var11 = this.width;
            logInfo("Non-standard palette size: " + var5 + "x" + var6 + ", should be: " + var11 + "x" + var10 + ", path: " + var1);
         }

         this.width = var5;
         this.height = var6;
         if (this.width <= 0 || this.height <= 0) {
            logError("Invalid palette size: " + var5 + "x" + var6 + ", path: " + var1);
            return;
         }

         this.valueArray = new int[var5 * var6];
         var4.getRGB(0, 0, var5, var6, this.valueArray, 0, var5);
      } catch (IOException var17) {
         var17.printStackTrace();
      }

   }

   public static void logInfo(String var0) {
      Config.info("CustomColors: " + var0);
   }

   public static void logError(String var0) {
      Config.warn("CustomColors: " + var0);
   }

   public static String resolveSourcePath(String var0, String var1, String var2) {
      if (var0 != null) {
         var0 = var0.trim();
         String var9 = ".png";
         if (var0.endsWith(var9)) {
            var0 = var0.substring(0, var0.length() - var9.length());
         }

         var0 = normalizeSourcePath(var0, var2);
         return var0;
      } else {
         String var3 = var1;
         int var4 = var1.lastIndexOf(47);
         if (var4 >= 0) {
            var3 = var1.substring(var4 + 1);
         }

         int var5 = var3.lastIndexOf(46);
         if (var5 >= 0) {
            var3 = var3.substring(0, var5);
         }

         var3 = normalizeSourcePath(var3, var2);
         return var3;
      }
   }

   public static String normalizeSourcePath(String var0, String var1) {
      var0 = CustomTextureManager.normalizeResourcePath(var0, var1);
      if (!var0.startsWith(var1) && !var0.startsWith("textures/") && !var0.startsWith("mcpatcher/")) {
         var0 = var1 + "/" + var0;
      }

      if (var0.endsWith(".png")) {
         var0 = var0.substring(0, var0.length() - 4);
      }

      String var2 = "textures/blocks/";
      if (var0.startsWith(var2)) {
         var0 = var0.substring(var2.length());
      }

      if (var0.startsWith("/")) {
         var0 = var0.substring(1);
      }

      return var0;
   }

   public boolean isBlockStateBase(BlockStateBase var1) {
      return MatchUtils.isBlockStateBase(var1, this.matchBlockArray);
   }

   public int getRandomColor() {
      if (this.format == 2) {
         return this.fixedColor;
      } else {
         int var1 = CustomColors.random.nextInt(this.valueArray.length);
         return this.valueArray[var1];
      }
   }

   public int getColorAtIndex(int var1) {
      var1 = Config.clamp(var1, 0, this.valueArray.length - 1);
      return this.valueArray[var1] & 16777215;
   }

   public int getColorAt(int var1, int var2) {
      var1 = Config.clamp(var1, 0, this.width - 1);
      var2 = Config.clamp(var2, 0, this.height - 1);
      return this.valueArray[var2 * this.width + var1] & 16777215;
   }

   public float[][] getAmountMatrix() {
      if (this.amountMatrix == null) {
         this.amountMatrix = computeAmountMatrix(this.valueArray);
      }

      return this.amountMatrix;
   }

   public int getColorAtPos(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return this.getColorAtPosition(var2, var3);
   }

   public int getColorAtPosition(IBlockAccess var1, BlockPos var2) {
      BiomeGenBase var3 = CustomColors.computeBiomeGenBase(var1, var2);
      return this.getColorForBiome(var3, var2);
   }

   public boolean isUsingDefaultColor() {
      return this.format == 2;
   }

   public int getColorForBiome(BiomeGenBase var1, BlockPos var2) {
      return this.format == 0 ? this.getVanillaColor(var1, var2) : (this.format == 1 ? this.getGridColor(var1, var2) : this.fixedColor);
   }

   public int getAverageColor(IBlockAccess var1, double var2, double var4, double var6, int var8) {
      if (this.format == 2) {
         return this.fixedColor;
      } else {
         int var10 = MathHelper.floorDouble(var2);
         int var11 = MathHelper.floorDouble(var4);
         int var12 = MathHelper.floorDouble(var6);
         int var13 = 0;
         int var14 = 0;
         int var15 = 0;
         int var16 = 0;
         CachedBlockPos var17 = new CachedBlockPos(0, 0, 0);

         for(int var18 = var10 - var8; var18 <= var10 + var8; ++var18) {
            for(int var19 = var12 - var8; var19 <= var12 + var8; ++var19) {
               var17.setPosition(var18, var11, var19);
               int var20 = this.getColorAtPosition(var1, var17);
               var13 += var20 >> 16 & 255;
               var14 += var20 >> 8 & 255;
               var15 += var20 & 255;
               ++var16;
            }
         }

         int var21 = var13 / var16;
         int var22 = var14 / var16;
         int var23 = var15 / var16;
         return var21 << 16 | var22 << 8 | var23;
      }
   }

   public int getVanillaColor(BiomeGenBase var1, BlockPos var2) {
      double var3 = (double)MathHelper.clamp_float(var1.getFloatTemperature(var2), 0.0F, 1.0F);
      double var5 = (double)MathHelper.clamp_float(var1.getFloatRainfall(), 0.0F, 1.0F);
      var5 *= var3;
      int var7 = (int)(((double)1.0F - var3) * (double)(this.width - 1));
      int var8 = (int)(((double)1.0F - var5) * (double)(this.height - 1));
      return this.getColorAt(var7, var8);
   }

   public int getGridColor(BiomeGenBase var1, BlockPos var2) {
      int var3 = var1.biomeID;
      int var4 = var2.getY() - this.yOffset;
      if (this.yVariance > 0) {
         int var5 = var2.getX() << 16 + var2.getZ();
         int var6 = Config.hash(var5);
         int var7 = this.yVariance * 2 + 1;
         int var8 = (var6 & 255) % var7 - this.yVariance;
         var4 += var8;
      }

      return this.getColorAt(var3, var4);
   }

   public int getColorCount() {
      return this.format == 2 ? 1 : this.valueArray.length;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public static float[][] computeAmountMatrix(int[] var0) {
      float[][] var2 = new float[var0.length][3];

      for(int var3 = 0; var3 < var0.length; ++var3) {
         int var4 = var0[var3];
         float var5 = (float)(var4 >> 16 & 255) / 255.0F;
         float var6 = (float)(var4 >> 8 & 255) / 255.0F;
         float var7 = (float)(var4 & 255) / 255.0F;
         float[] var8 = var2[var3];
         var8[0] = var5;
         var8[1] = var6;
         var8[2] = var7;
      }

      return var2;
   }

   public void processMatchBlock(MatchBlock var1) {
      if (this.matchBlockArray == null) {
         this.matchBlockArray = new MatchBlock[0];
      }

      this.matchBlockArray = (MatchBlock[])Config.append(this.matchBlockArray, var1);
   }

   public void updateBlock(int var1, int var2) {
      MatchBlock var4 = this.computeMatchBlock(var1);
      if (var4 != null) {
         if (var2 >= 0) {
            var4.addMetadata(var2);
         }
      } else {
         this.processMatchBlock(new MatchBlock(var1, var2));
      }

   }

   public MatchBlock computeMatchBlock(int var1) {
      if (this.matchBlockArray == null) {
         return null;
      } else {
         int var3 = 0;
         if (var3 < this.matchBlockArray.length) {
            MatchBlock var4 = this.matchBlockArray[var3];
            if (var4.getBlockId() == var1) {
               return var4;
            }

            ++var3;
         }

         return null;
      }
   }

   public int[] getValueArray() {
      if (this.matchBlockArray == null) {
         return null;
      } else {
         HashSet var2 = new HashSet();

         for(int var3 = 0; var3 < this.matchBlockArray.length; ++var3) {
            MatchBlock var4 = this.matchBlockArray[var3];
            if (var4.getBlockId() >= 0) {
               var2.add(var4.getBlockId());
            }
         }

         Integer[] var6 = (Integer[])var2.toArray(new Integer[var2.size()]);
         int[] var7 = new int[var6.length];

         for(int var5 = 0; var5 < var6.length; ++var5) {
            var7[var5] = var6[var5];
         }

         return var7;
      }
   }

   public String toString() {
      String var10000 = this.basePath;
      String var10001 = this.blockName;
      String var10002 = Config.join((Object[])this.matchBlockArray);
      String var1 = this.source;
      String var2 = var10002;
      String var3 = var10001;
      return var10000 + "/" + var3 + ", blocks: " + var2 + ", source: " + var1;
   }
}
