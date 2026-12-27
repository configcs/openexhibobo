package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCocoa extends BlockDirectional implements IGrowable {
   public static final PropertyInteger AGE;

   public BlockCocoa() {
      super(Material.plants);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(AGE, 0));
      this.setTickRandomly(true);
   }

   @Override
   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (!this.canBlockStay(var1, var2, var3)) {
         this.dropBlock(var1, var2, var3);
      } else if (var1.rand.nextInt(5) == 0) {
         int var6 = (Integer)var3.getValue(AGE);
         if (var6 < 2) {
            var1.setBlockState(var2, var3.withProperty(AGE, var6 + 1), 2);
         }
      }
   }

   public boolean canBlockStay(World var1, BlockPos var2, IBlockState var3) {
      var2 = var2.offset((EnumFacing)var3.getValue(FACING));
      IBlockState var4 = var1.getBlockState(var2);
      return var4.getBlock() == Blocks.log && var4.getValue(BlockPlanks.VARIANT) == BlockPlanks$EnumType.JUNGLE;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      this.setBlockBoundsBasedOnState(var1, var2);
      return super.getCollisionBoundingBox(var1, var2, var3);
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBox(World var1, BlockPos var2) {
      this.setBlockBoundsBasedOnState(var1, var2);
      return super.getSelectedBoundingBox(var1, var2);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      EnumFacing var5 = (EnumFacing)var4.getValue(FACING);
      int var6 = (Integer)var4.getValue(AGE);
      int var7 = 4 + var6 * 2;
      int var8 = 5 + var6 * 2;
      float var9 = var7 / 2.0F;
      switch (BlockCocoa$1.$SwitchMap$net$minecraft$util$EnumFacing[var5.ordinal()]) {
         case 1:
            this.setBlockBounds((8.0F - var9) / 16.0F, (12.0F - var8) / 16.0F, (15.0F - var7) / 16.0F, (8.0F + var9) / 16.0F, 0.75F, 0.9375F);
            break;
         case 2:
            this.setBlockBounds((8.0F - var9) / 16.0F, (12.0F - var8) / 16.0F, 0.0625F, (8.0F + var9) / 16.0F, 0.75F, (1.0F + var7) / 16.0F);
            break;
         case 3:
            this.setBlockBounds(0.0625F, (12.0F - var8) / 16.0F, (8.0F - var9) / 16.0F, (1.0F + var7) / 16.0F, 0.75F, (8.0F + var9) / 16.0F);
            break;
         case 4:
            this.setBlockBounds((15.0F - var7) / 16.0F, (12.0F - var8) / 16.0F, (8.0F - var9) / 16.0F, 0.9375F, 0.75F, (8.0F + var9) / 16.0F);
      }
   }

   @Override
   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
      EnumFacing var6 = EnumFacing.fromAngle(var4.rotationYaw);
      var1.setBlockState(var2, var3.withProperty(FACING, var6), 2);
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      if (!var3.getAxis().h()) {
         var3 = EnumFacing.NORTH;
      }

      return this.getDefaultState().withProperty(FACING, var3.getOpposite()).withProperty(AGE, 0);
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (!this.canBlockStay(var1, var2, var3)) {
         this.dropBlock(var1, var2, var3);
      }
   }

   public void dropBlock(World var1, BlockPos var2, IBlockState var3) {
      var1.setBlockState(var2, Blocks.air.getDefaultState(), 3);
      this.dropBlockAsItem(var1, var2, var3, 0);
   }

   @Override
   public void dropBlockAsItemWithChance(World var1, BlockPos var2, IBlockState var3, float var4, int var5) {
      int var7 = (Integer)var3.getValue(AGE);
      byte var8 = 1;
      if (var7 >= 2) {
         var8 = 3;
      }

      for (int var9 = 0; var9 < var8; var9++) {
         spawnAsEntity(var1, var2, new ItemStack(Items.dye, 1, EnumDyeColor.BROWN.k()));
      }
   }

   @Override
   public Item getItem(World var1, BlockPos var2) {
      return Items.dye;
   }

   @Override
   public int getDamageValue(World var1, BlockPos var2) {
      return EnumDyeColor.BROWN.k();
   }

   @Override
   public boolean canGrow(World var1, BlockPos var2, IBlockState var3, boolean var4) {
      return (Integer)var3.getValue(AGE) < 2;
   }

   @Override
   public boolean canUseBonemeal(World var1, Random var2, BlockPos var3, IBlockState var4) {
      return true;
   }

   @Override
   public void grow(World var1, Random var2, BlockPos var3, IBlockState var4) {
      var1.setBlockState(var3, var4.withProperty(AGE, (Integer)var4.getValue(AGE) + 1), 2);
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(var1)).withProperty(AGE, (var1 & 15) >> 2);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      var2 |= ((EnumFacing)var1.getValue(FACING)).getHorizontalIndex();
      return var2 | (Integer)var1.getValue(AGE) << 2;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, AGE});
   }

   static {
      String var0 = "age";
      AGE = PropertyInteger.create(var0, 0, 2);
   }
}
