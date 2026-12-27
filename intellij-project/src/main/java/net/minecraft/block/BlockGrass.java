package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public class BlockGrass extends Block implements IGrowable {
   public static final PropertyBool SNOWY;

   public BlockGrass() {
      super(Material.grass);
      this.setDefaultState(this.blockState.getBaseState().withProperty(SNOWY, false));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      Block var4 = var2.getBlockState(var3.up()).getBlock();
      return var1.withProperty(SNOWY, var4 == Blocks.snow || var4 == Blocks.snow_layer);
   }

   public int getBlockColor() {
      return ColorizerGrass.getGrassColor((double)0.5F, (double)1.0F);
   }

   public int getRenderColor(IBlockState var1) {
      return this.getBlockColor();
   }

   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      return BiomeColorHelper.f(var1, var2);
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (!var1.isRemote) {
         if (var1.getLightFromNeighbors(var2.up()) < 4 && var1.getBlockState(var2.up()).getBlock().getLightOpacity() > 2) {
            var1.setBlockState(var2, Blocks.dirt.getDefaultState());
         } else if (var1.getLightFromNeighbors(var2.up()) >= 9) {
            for(int var6 = 0; var6 < 4; ++var6) {
               BlockPos var7 = var2.add(var4.nextInt(3) - 1, var4.nextInt(5) - 3, var4.nextInt(3) - 1);
               Block var8 = var1.getBlockState(var7.up()).getBlock();
               IBlockState var9 = var1.getBlockState(var7);
               if (var9.getBlock() == Blocks.dirt && var9.getValue(BlockDirt.VARIANT) == BlockDirt$DirtType.DIRT && var1.getLightFromNeighbors(var7.up()) >= 4 && var8.getLightOpacity() <= 2) {
                  var1.setBlockState(var7, Blocks.grass.getDefaultState());
               }
            }
         }
      }

   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Blocks.dirt.getItemDropped(Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt$DirtType.DIRT), var2, var3);
   }

   public boolean canGrow(World var1, BlockPos var2, IBlockState var3, boolean var4) {
      return true;
   }

   public boolean canUseBonemeal(World var1, Random var2, BlockPos var3, IBlockState var4) {
      return true;
   }

   public void grow(World var1, Random var2, BlockPos var3, IBlockState var4) {
      BlockPos var6 = var3.up();

      label36:
      for(int var7 = 0; var7 < 128; ++var7) {
         BlockPos var8 = var6;

         for(int var9 = 0; var9 < var7 / 16; ++var9) {
            var8 = var8.add(var2.nextInt(3) - 1, (var2.nextInt(3) - 1) * var2.nextInt(3) / 2, var2.nextInt(3) - 1);
            if (var1.getBlockState(var8.down()).getBlock() != Blocks.grass || var1.getBlockState(var8).getBlock().isNormalCube()) {
               continue label36;
            }
         }

         if (var1.getBlockState(var8).getBlock().blockMaterial == Material.air) {
            if (var2.nextInt(8) == 0) {
               BlockFlower$EnumFlowerType var10 = var1.getBiomeGenForCoords(var8).pickRandomFlower(var2, var8);
               BlockFlower var11 = var10.getBlockType().getBlock();
               IBlockState var12 = var11.getDefaultState().withProperty(var11.getTypeProperty(), var10);
               if (var11.canBlockStay(var1, var8, var12)) {
                  var1.setBlockState(var8, var12, 3);
               }
            } else {
               IBlockState var13 = Blocks.tallgrass.getDefaultState().withProperty(BlockTallGrass.TYPE, BlockTallGrass$EnumType.GRASS);
               if (Blocks.tallgrass.canBlockStay(var1, var8, var13)) {
                  var1.setBlockState(var8, var13, 3);
               }
            }
         }
      }

   }

   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT_MIPPED;
   }

   public int getMetaFromState(IBlockState var1) {
      return 0;
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{SNOWY});
   }

   static {
      String var0 = "snowy";
      SNOWY = PropertyBool.create(var0);
   }
}
