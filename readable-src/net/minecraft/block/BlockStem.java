package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockStem extends BlockBush implements IGrowable {
   public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 7);
   public static final PropertyDirection FACING = PropertyDirection.create("facing", (Predicate)(new BlockStem$1()));
   public final Block crop;

   public BlockStem(Block var1) {
      this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0).withProperty(FACING, EnumFacing.UP));
      this.crop = var1;
      this.setTickRandomly(true);
      float var2 = 0.125F;
      this.setBlockBounds(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
      this.setCreativeTab((CreativeTabs)null);
   }

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      var1 = var1.withProperty(FACING, EnumFacing.UP);

      for(EnumFacing var6 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         if (var2.getBlockState(var3.offset(var6)).getBlock() == this.crop) {
            var1 = var1.withProperty(FACING, var6);
            break;
         }
      }

      return var1;
   }

   public boolean canPlaceBlockOn(Block var1) {
      return var1 == Blocks.farmland;
   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      super.updateTick(var1, var2, var3, var4);
      if (var1.getLightFromNeighbors(var2.up()) >= 9) {
         float var6 = BlockCrops.getGrowthChance(this, var1, var2);
         if (var4.nextInt((int)(25.0F / var6) + 1) == 0) {
            int var7 = (Integer)var3.getValue(AGE);
            if (var7 < 7) {
               var3 = var3.withProperty(AGE, var7 + 1);
               var1.setBlockState(var2, var3, 2);
            } else {
               for(EnumFacing var9 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                  if (var1.getBlockState(var2.offset(var9)).getBlock() == this.crop) {
                     return;
                  }
               }

               var2 = var2.offset(EnumFacing$Plane.HORIZONTAL.random(var4));
               Block var12 = var1.getBlockState(var2.down()).getBlock();
               if (var1.getBlockState(var2).getBlock().blockMaterial == Material.air && (var12 == Blocks.farmland || var12 == Blocks.dirt || var12 == Blocks.grass)) {
                  var1.setBlockState(var2, this.crop.getDefaultState());
               }
            }
         }
      }

   }

   public void growStem(World var1, BlockPos var2, IBlockState var3) {
      int var4 = (Integer)var3.getValue(AGE) + MathHelper.getRandomIntegerInRange(var1.rand, 2, 5);
      var1.setBlockState(var2, var3.withProperty(AGE, Math.min(7, var4)), 2);
   }

   public int getRenderColor(IBlockState var1) {
      if (var1.getBlock() != this) {
         return super.getRenderColor(var1);
      } else {
         int var2 = (Integer)var1.getValue(AGE);
         int var3 = var2 * 32;
         int var4 = 255 - var2 * 8;
         int var5 = var2 * 4;
         return var3 << 16 | var4 << 8 | var5;
      }
   }

   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      return this.getRenderColor(var1.getBlockState(var2));
   }

   public void setBlockBoundsForItemRender() {
      float var1 = 0.125F;
      this.setBlockBounds(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
   }

   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      this.maxY = (double)((float)((Integer)var1.getBlockState(var2).getValue(AGE) * 2 + 2) / 16.0F);
      float var3 = 0.125F;
      this.setBlockBounds(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, (float)this.maxY, 0.5F + var3);
   }

   public void dropBlockAsItemWithChance(World var1, BlockPos var2, IBlockState var3, float var4, int var5) {
      super.dropBlockAsItemWithChance(var1, var2, var3, var4, var5);
      if (!var1.isRemote) {
         Item var7 = this.getSeedItem();
         if (var7 != null) {
            int var8 = (Integer)var3.getValue(AGE);

            for(int var9 = 0; var9 < 3; ++var9) {
               if (var1.rand.nextInt(15) <= var8) {
                  spawnAsEntity(var1, var2, new ItemStack(var7));
               }
            }
         }
      }

   }

   public Item getSeedItem() {
      return this.crop == Blocks.pumpkin ? Items.pumpkin_seeds : (this.crop == Blocks.melon_block ? Items.melon_seeds : null);
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return null;
   }

   public Item getItem(World var1, BlockPos var2) {
      Item var3 = this.getSeedItem();
      return var3 != null ? var3 : null;
   }

   public boolean canGrow(World var1, BlockPos var2, IBlockState var3, boolean var4) {
      return (Integer)var3.getValue(AGE) != 7;
   }

   public boolean canUseBonemeal(World var1, Random var2, BlockPos var3, IBlockState var4) {
      return true;
   }

   public void grow(World var1, Random var2, BlockPos var3, IBlockState var4) {
      this.growStem(var1, var3, var4);
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(AGE, var1);
   }

   public int getMetaFromState(IBlockState var1) {
      return (Integer)var1.getValue(AGE);
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{AGE, FACING});
   }
}
