package client.minecraft;

import client.util.ModelLoader;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockDirt$DirtType;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockMycelium;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;

public class BetterGrass {
   public static boolean enableGrass = true;
   public static boolean enableMycelium = true;
   public static boolean enablePodzol = true;
   public static boolean enableGrassSnow = true;
   public static boolean enableMyceliumSnow = true;
   public static boolean enablePodzolSnow = true;
   public static boolean enableMultiLayerGrass = false;
   public static TextureAtlasSprite textureAtlasSprite;
   public static TextureAtlasSprite textureAtlasSprite_2;
   public static TextureAtlasSprite textureAtlasSprite_3;
   public static TextureAtlasSprite textureAtlasSprite_4;
   public static TextureAtlasSprite textureAtlasSprite_5;
   public static boolean texturesLoaded = false;
   public static IBakedModel iBakedModel;
   public static IBakedModel iBakedModel_2;
   public static IBakedModel iBakedModel_3;
   public static IBakedModel iBakedModel_4;
   public static boolean modelsBuilt = false;
   public static final String GRASS_TOP_TEXTURE = "blocks/grass_top";
   public static final String GRASS_SIDE_TEXTURE = "blocks/grass_side";
   public static final String MYCELIUM_TOP_TEXTURE = "blocks/mycelium_top";
   public static final String PODZOL_TOP_TEXTURE = "blocks/dirt_podzol_top";
   public static final String SNOW_TEXTURE = "blocks/snow";

   public static void processTextureMap(TextureMap var0) {
      texturesLoaded = false;
      modelsBuilt = false;
      processTextureMap_2(var0);
   }

   public static void buildModels() {
      if (texturesLoaded) {
         iBakedModel = ModelLoader.computeIBakedModel((TextureAtlasSprite)textureAtlasSprite, 0);
         if (enableMultiLayerGrass) {
            IBakedModel var0 = ModelLoader.computeIBakedModel((TextureAtlasSprite)textureAtlasSprite_2, -1);
            iBakedModel = ModelLoader.computeIBakedModel(var0, iBakedModel);
         }

         iBakedModel_2 = ModelLoader.computeIBakedModel((TextureAtlasSprite)textureAtlasSprite_3, -1);
         iBakedModel_3 = ModelLoader.computeIBakedModel((TextureAtlasSprite)textureAtlasSprite_4, 0);
         iBakedModel_4 = ModelLoader.computeIBakedModel((TextureAtlasSprite)textureAtlasSprite_5, -1);
         modelsBuilt = true;
      }

   }

   public static void processTextureMap_2(TextureMap var0) {
      enableGrass = true;
      enableMycelium = true;
      enablePodzol = true;
      enableGrassSnow = true;
      enableMyceliumSnow = true;
      enablePodzolSnow = true;
      textureAtlasSprite = var0.registerSprite(new ResourceLocation("blocks/grass_top"));
      textureAtlasSprite_2 = var0.registerSprite(new ResourceLocation("blocks/grass_side"));
      textureAtlasSprite_3 = var0.registerSprite(new ResourceLocation("blocks/mycelium_top"));
      textureAtlasSprite_4 = var0.registerSprite(new ResourceLocation("blocks/dirt_podzol_top"));
      textureAtlasSprite_5 = var0.registerSprite(new ResourceLocation("blocks/snow"));
      texturesLoaded = true;
      String var2 = "optifine/bettergrass.properties";

      try {
         ResourceLocation var3 = new ResourceLocation(var2);
         if (!Config.hasResource(var3)) {
            return;
         }

         InputStream var4 = Config.getResourceStream(var3);
         if (var4 == null) {
            return;
         }

         boolean var5 = Config.isResourceFromDefaultPack(var3);
         if (var5) {
            Config.info("BetterGrass: Parsing default configuration " + var2);
         }

         Config.info("BetterGrass: Parsing configuration " + var2);
         OrderedProperties var6 = new OrderedProperties();
         ((Properties)var6).load(var4);
         var4.close();
         enableGrass = isProperties(var6, "grass", true);
         enableMycelium = isProperties(var6, "mycelium", true);
         enablePodzol = isProperties(var6, "podzol", true);
         enableGrassSnow = isProperties(var6, "grass.snow", true);
         enableMyceliumSnow = isProperties(var6, "mycelium.snow", true);
         enablePodzolSnow = isProperties(var6, "podzol.snow", true);
         enableMultiLayerGrass = isProperties(var6, "grass.multilayer", false);
         textureAtlasSprite = computeTextureAtlasSprite(var6, "texture.grass", "blocks/grass_top", var0);
         textureAtlasSprite_2 = computeTextureAtlasSprite(var6, "texture.grass_side", "blocks/grass_side", var0);
         textureAtlasSprite_3 = computeTextureAtlasSprite(var6, "texture.mycelium", "blocks/mycelium_top", var0);
         textureAtlasSprite_4 = computeTextureAtlasSprite(var6, "texture.podzol", "blocks/dirt_podzol_top", var0);
         textureAtlasSprite_5 = computeTextureAtlasSprite(var6, "texture.snow", "blocks/snow", var0);
      } catch (IOException var10) {
         String var10001 = var10.getClass().getName();
         String var7 = var10.getMessage();
         String var8 = var10001;
         Config.warn("Error reading: " + var2 + ", " + var8 + ": " + var7);
      }

   }

   public static TextureAtlasSprite computeTextureAtlasSprite(Properties var0, String var1, String var2, TextureMap var3) {
      String var4 = var0.getProperty(var1);
      if (var4 == null) {
         var4 = var2;
      }

      ResourceLocation var5 = new ResourceLocation("textures/" + var4 + ".png");
      if (!Config.hasResource(var5)) {
         Config.warn("BetterGrass texture not found: " + String.valueOf(var5));
         var4 = var2;
      }

      ResourceLocation var6 = new ResourceLocation(var4);
      TextureAtlasSprite var7 = var3.registerSprite(var6);
      return var7;
   }

   public static List getFaceQuads(IBlockAccess var0, IBlockState var1, BlockPos var2, EnumFacing var3, List var4) {
      if (var3 != EnumFacing.UP && var3 != EnumFacing.DOWN) {
         if (!modelsBuilt) {
            return var4;
         } else {
            Block var5 = var1.getBlock();
            return var5 instanceof BlockMycelium ? getMyceliumFaceQuads(var0, var1, var2, var3, var4) : (var5 instanceof BlockDirt ? getPodzolFaceQuads(var0, var1, var2, var3, var4) : (var5 instanceof BlockGrass ? getGrassFaceQuads(var0, var1, var2, var3, var4) : var4));
         }
      } else {
         return var4;
      }
   }

   public static List getMyceliumFaceQuads(IBlockAccess var0, IBlockState var1, BlockPos var2, EnumFacing var3, List var4) {
      Block var5 = var0.getBlockState(var2.up()).getBlock();
      boolean var6 = var5 == Blocks.snow || var5 == Blocks.snow_layer;
      if (Config.isBetterGrassFancy()) {
         if (var6) {
            if (enableMyceliumSnow && computeBlock(var2, var3, var0) == Blocks.snow_layer) {
               return iBakedModel_4.getFaceQuads(var3);
            }
         } else if (enableMycelium && computeBlock(var2.down(), var3, var0) == Blocks.mycelium) {
            return iBakedModel_2.getFaceQuads(var3);
         }
      } else if (var6) {
         if (enableMyceliumSnow) {
            return iBakedModel_4.getFaceQuads(var3);
         }
      } else if (enableMycelium) {
         return iBakedModel_2.getFaceQuads(var3);
      }

      return var4;
   }

   public static List getPodzolFaceQuads(IBlockAccess var0, IBlockState var1, BlockPos var2, EnumFacing var3, List var4) {
      Block var6 = computeBlock(var2, EnumFacing.UP, var0);
      if (var1.getValue(BlockDirt.VARIANT) != BlockDirt$DirtType.PODZOL) {
         return var4;
      } else {
         boolean var7 = var6 == Blocks.snow || var6 == Blocks.snow_layer;
         if (Config.isBetterGrassFancy()) {
            if (var7) {
               if (enablePodzolSnow && computeBlock(var2, var3, var0) == Blocks.snow_layer) {
                  return iBakedModel_4.getFaceQuads(var3);
               }
            } else if (enablePodzol) {
               BlockPos var8 = var2.down().offset(var3);
               IBlockState var9 = var0.getBlockState(var8);
               if (var9.getBlock() == Blocks.dirt && var9.getValue(BlockDirt.VARIANT) == BlockDirt$DirtType.PODZOL) {
                  return iBakedModel_3.getFaceQuads(var3);
               }
            }
         } else if (var7) {
            if (enablePodzolSnow) {
               return iBakedModel_4.getFaceQuads(var3);
            }
         } else if (enablePodzol) {
            return iBakedModel_3.getFaceQuads(var3);
         }

         return var4;
      }
   }

   public static List getGrassFaceQuads(IBlockAccess var0, IBlockState var1, BlockPos var2, EnumFacing var3, List var4) {
      Block var5 = var0.getBlockState(var2.up()).getBlock();
      boolean var6 = var5 == Blocks.snow || var5 == Blocks.snow_layer;
      if (Config.isBetterGrassFancy()) {
         if (var6) {
            if (enableGrassSnow && computeBlock(var2, var3, var0) == Blocks.snow_layer) {
               return iBakedModel_4.getFaceQuads(var3);
            }
         } else if (enableGrass && computeBlock(var2.down(), var3, var0) == Blocks.grass) {
            return iBakedModel.getFaceQuads(var3);
         }
      } else if (var6) {
         if (enableGrassSnow) {
            return iBakedModel_4.getFaceQuads(var3);
         }
      } else if (enableGrass) {
         return iBakedModel.getFaceQuads(var3);
      }

      return var4;
   }

   public static Block computeBlock(BlockPos var0, EnumFacing var1, IBlockAccess var2) {
      BlockPos var3 = var0.offset(var1);
      Block var4 = var2.getBlockState(var3).getBlock();
      return var4;
   }

   public static boolean isProperties(Properties var0, String var1, boolean var2) {
      String var3 = var0.getProperty(var1);
      return var3 == null ? var2 : Boolean.parseBoolean(var3);
   }
}
