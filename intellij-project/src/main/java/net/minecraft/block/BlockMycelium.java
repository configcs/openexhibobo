package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockMycelium extends Block {
   public static final PropertyBool SNOWY;

   public BlockMycelium() {
      super(Material.grass, MapColor.purpleColor);
      this.setDefaultState(this.blockState.getBaseState().withProperty(SNOWY, false));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      Block var4 = var2.getBlockState(var3.up()).getBlock();
      return var1.withProperty(SNOWY, var4 == Blocks.snow || var4 == Blocks.snow_layer);
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (!var1.isRemote) {
         if (var1.getLightFromNeighbors(var2.up()) < 4 && var1.getBlockState(var2.up()).getBlock().getLightOpacity() > 2) {
            var1.setBlockState(var2, Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt$DirtType.DIRT));
         } else if (var1.getLightFromNeighbors(var2.up()) >= 9) {
            for(int var6 = 0; var6 < 4; ++var6) {
               BlockPos var7 = var2.add(var4.nextInt(3) - 1, var4.nextInt(5) - 3, var4.nextInt(3) - 1);
               IBlockState var8 = var1.getBlockState(var7);
               Block var9 = var1.getBlockState(var7.up()).getBlock();
               if (var8.getBlock() == Blocks.dirt && var8.getValue(BlockDirt.VARIANT) == BlockDirt$DirtType.DIRT && var1.getLightFromNeighbors(var7.up()) >= 4 && var9.getLightOpacity() <= 2) {
                  var1.setBlockState(var7, this.getDefaultState());
               }
            }
         }
      }

   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      super.randomDisplayTick(var1, var2, var3, var4);
      if (var4.nextInt(10) == 0) {
         var1.spawnParticle(EnumParticleTypes.TOWN_AURA, (double)((float)var2.getX() + var4.nextFloat()), (double)((float)var2.getY() + 1.1F), (double)((float)var2.getZ() + var4.nextFloat()), (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Blocks.dirt.getItemDropped(Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt$DirtType.DIRT), var2, var3);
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
