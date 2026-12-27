package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class BlockTorch extends Block {
   public static final PropertyDirection FACING;

   public BlockTorch() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP));
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   public boolean canPlaceOn(World var1, BlockPos var2) {
      if (World.P(var1, var2)) {
         return true;
      }

      Block var3 = var1.getBlockState(var2).getBlock();
      return var3 instanceof BlockFence || var3 == Blocks.glass || var3 == Blocks.cobblestone_wall || var3 == Blocks.stained_glass;
   }

   @Override
   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      for (EnumFacing var5 : client.util.DecompilerRuntime.<EnumFacing>asIterable(FACING.getAllowedValues())) {
         if (this.canPlaceAt(var1, var2, var5)) {
            return true;
         }
      }

      return false;
   }

   public boolean canPlaceAt(World var1, BlockPos var2, EnumFacing var3) {
      BlockPos var4 = var2.offset(var3.getOpposite());
      boolean var5 = var3.getAxis().h();
      return var5 && var1.isBlockNormalCube(var4, true) || var3.equals(EnumFacing.UP) && this.canPlaceOn(var1, var4);
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      if (this.canPlaceAt(var1, var2, var3)) {
         return this.getDefaultState().withProperty(FACING, var3);
      }

      for (EnumFacing var11 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         if (var1.isBlockNormalCube(var2.offset(var11.getOpposite()), true)) {
            return this.getDefaultState().withProperty(FACING, var11);
         }
      }

      return this.getDefaultState();
   }

   @Override
   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      this.checkForDrop(var1, var2, var3);
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      this.onNeighborChangeInternal(var1, var2, var3);
   }

   public boolean onNeighborChangeInternal(World var1, BlockPos var2, IBlockState var3) {
      if (!this.checkForDrop(var1, var2, var3)) {
         return true;
      }

      EnumFacing var5 = (EnumFacing)var3.getValue(FACING);
      EnumFacing$Axis var6 = var5.getAxis();
      EnumFacing var7 = var5.getOpposite();
      boolean var8 = false;
      if (var6.h() && !var1.isBlockNormalCube(var2.offset(var7), true)) {
         var8 = true;
      } else if (var6.j() && !this.canPlaceOn(var1, var2.offset(var7))) {
         var8 = true;
      }

      if (var8) {
         this.dropBlockAsItem(var1, var2, var3, 0);
         var1.setBlockToAir(var2);
         return true;
      } else {
         return false;
      }
   }

   public boolean checkForDrop(World var1, BlockPos var2, IBlockState var3) {
      if (var3.getBlock() == this && this.canPlaceAt(var1, var2, (EnumFacing)var3.getValue(FACING))) {
         return true;
      }

      if (var1.getBlockState(var2).getBlock() == this) {
         this.dropBlockAsItem(var1, var2, var3, 0);
         var1.setBlockToAir(var2);
      }

      return false;
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World var1, BlockPos var2, Vec3 var3, Vec3 var4) {
      EnumFacing var6 = (EnumFacing)var1.getBlockState(var2).getValue(FACING);
      float var7 = 0.15F;
      if (var6 == EnumFacing.EAST) {
         this.setBlockBounds(0.0F, 0.2F, 0.5F - var7, var7 * 2.0F, 0.8F, 0.5F + var7);
      } else if (var6 == EnumFacing.WEST) {
         this.setBlockBounds(1.0F - var7 * 2.0F, 0.2F, 0.5F - var7, 1.0F, 0.8F, 0.5F + var7);
      } else if (var6 == EnumFacing.SOUTH) {
         this.setBlockBounds(0.5F - var7, 0.2F, 0.0F, 0.5F + var7, 0.8F, var7 * 2.0F);
      } else if (var6 == EnumFacing.NORTH) {
         this.setBlockBounds(0.5F - var7, 0.2F, 1.0F - var7 * 2.0F, 0.5F + var7, 0.8F, 1.0F);
      } else {
         var7 = 0.1F;
         this.setBlockBounds(0.5F - var7, 0.0F, 0.5F - var7, 0.5F + var7, 0.6F, 0.5F + var7);
      }

      return super.collisionRayTrace(var1, var2, var3, var4);
   }

   @Override
   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      EnumFacing var6 = (EnumFacing)var3.getValue(FACING);
      double var7 = var2.getX() + 0.5;
      double var9 = var2.getY() + 0.7;
      double var11 = var2.getZ() + 0.5;
      double var13 = 0.22;
      double var15 = 0.27;
      if (var6.getAxis().h()) {
         EnumFacing var17 = var6.getOpposite();
         var1.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var7 + var15 * var17.G(), var9 + var13, var11 + var15 * var17.m(), 0.0, 0.0, 0.0, new int[0]);
         var1.spawnParticle(EnumParticleTypes.FLAME, var7 + var15 * var17.G(), var9 + var13, var11 + var15 * var17.m(), 0.0, 0.0, 0.0, new int[0]);
      } else {
         var1.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var7, var9, var11, 0.0, 0.0, 0.0, new int[0]);
         var1.spawnParticle(EnumParticleTypes.FLAME, var7, var9, var11, 0.0, 0.0, 0.0, new int[0]);
      }
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      IBlockState var3 = this.getDefaultState();

      return switch (var1) {
         case 1 -> var3.withProperty(FACING, EnumFacing.EAST);
         case 2 -> var3.withProperty(FACING, EnumFacing.WEST);
         case 3 -> var3.withProperty(FACING, EnumFacing.SOUTH);
         case 4 -> var3.withProperty(FACING, EnumFacing.NORTH);
         default -> var3.withProperty(FACING, EnumFacing.UP);
      };
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      byte var3 = 0;

      return switch (BlockTorch$2.$SwitchMap$net$minecraft$util$EnumFacing[((EnumFacing)var1.getValue(FACING)).ordinal()]) {
         case 1 -> var3 | 1;
         case 2 -> var3 | 2;
         case 3 -> var3 | 3;
         case 4 -> var3 | 4;
         default -> var3 | 5;
      };
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING});
   }

   static {
      String var0 = "facing";
      FACING = PropertyDirection.create(var0, new BlockTorch$1());
   }
}
