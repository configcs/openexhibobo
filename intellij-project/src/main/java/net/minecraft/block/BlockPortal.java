package net.minecraft.block;

import com.google.common.cache.LoadingCache;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.block.state.pattern.BlockPattern$PatternHelper;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumFacing$AxisDirection;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPortal extends BlockBreakable {
   public static final PropertyEnum AXIS = PropertyEnum.create("axis", EnumFacing$Axis.class, new EnumFacing$Axis[]{EnumFacing$Axis.X, EnumFacing$Axis.Z});

   public BlockPortal() {
      super(Material.portal, false);
      this.setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing$Axis.X));
      this.setTickRandomly(true);
   }

   @Override
   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      super.updateTick(var1, var2, var3, var4);
      if (var1.provider.a() && var1.getGameRules().getBoolean("doMobSpawning") && var4.nextInt(2000) < var1.getDifficulty().getDifficultyId()) {
         int var6 = var2.getY();
         BlockPos var7 = var2;

         while (!World.P(var1, var7) && var7.getY() > 0) {
            var7 = var7.down();
         }

         if (var6 > 0 && !var1.getBlockState(var7.up()).getBlock().isNormalCube()) {
            Entity var8 = ItemMonsterPlacer.h(var1, 57, var7.getX() + 0.5, var7.getY() + 1.1, var7.getZ() + 0.5);
            if (var8 != null) {
               var8.timeUntilPortal = var8.getPortalCooldown();
            }
         }
      }
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      EnumFacing$Axis var3 = (EnumFacing$Axis)var1.getBlockState(var2).getValue(AXIS);
      float var4 = 0.125F;
      float var5 = 0.125F;
      if (var3 == EnumFacing$Axis.X) {
         var4 = 0.5F;
      }

      if (var3 == EnumFacing$Axis.Z) {
         var5 = 0.5F;
      }

      this.setBlockBounds(0.5F - var4, 0.0F, 0.5F - var5, 0.5F + var4, 1.0F, 0.5F + var5);
   }

   public static int getMetaForAxis(EnumFacing$Axis var0) {
      return var0 == EnumFacing$Axis.X ? 1 : (var0 == EnumFacing$Axis.Z ? 2 : 0);
   }

   @Override
   public boolean isFullCube() {
      return false;
   }

   public boolean Y(World var1, BlockPos var2) {
      BlockPortal$Size var3 = new BlockPortal$Size(var1, var2, EnumFacing$Axis.X);
      if (var3.M() && var3.K == 0) {
         var3.w();
         return true;
      } else {
         BlockPortal$Size var4 = new BlockPortal$Size(var1, var2, EnumFacing$Axis.Z);
         if (var4.M() && var4.K == 0) {
            var4.w();
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      EnumFacing$Axis var6 = (EnumFacing$Axis)var3.getValue(AXIS);
      if (var6 == EnumFacing$Axis.X) {
         BlockPortal$Size var7 = new BlockPortal$Size(var1, var2, EnumFacing$Axis.X);
         if (!var7.M() || var7.K < var7.J * var7.C) {
            var1.setBlockState(var2, Blocks.air.getDefaultState());
         }
      } else if (var6 == EnumFacing$Axis.Z) {
         BlockPortal$Size var8 = new BlockPortal$Size(var1, var2, EnumFacing$Axis.Z);
         if (!var8.M() || var8.K < var8.J * var8.C) {
            var1.setBlockState(var2, Blocks.air.getDefaultState());
         }
      }
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      EnumFacing$Axis var4 = null;
      IBlockState var5 = var1.getBlockState(var2);
      if (var1.getBlockState(var2).getBlock() == this) {
         var4 = (EnumFacing$Axis)var5.getValue(AXIS);
         if (var4 == null) {
            return false;
         }

         if (var4 == EnumFacing$Axis.Z && var3 != EnumFacing.EAST && var3 != EnumFacing.WEST) {
            return false;
         }

         if (var4 == EnumFacing$Axis.X && var3 != EnumFacing.SOUTH && var3 != EnumFacing.NORTH) {
            return false;
         }
      }

      boolean var6 = var1.getBlockState(var2.west()).getBlock() == this && var1.getBlockState(var2.west(2)).getBlock() != this;
      boolean var7 = var1.getBlockState(var2.east()).getBlock() == this && var1.getBlockState(var2.east(2)).getBlock() != this;
      boolean var8 = var1.getBlockState(var2.north()).getBlock() == this && var1.getBlockState(var2.north(2)).getBlock() != this;
      boolean var9 = var1.getBlockState(var2.south()).getBlock() == this && var1.getBlockState(var2.south(2)).getBlock() != this;
      boolean var10 = var6 || var7 || var4 == EnumFacing$Axis.X;
      boolean var11 = var8 || var9 || var4 == EnumFacing$Axis.Z;
      return var10 && var3 == EnumFacing.WEST
         ? true
         : (var10 && var3 == EnumFacing.EAST ? true : (var11 && var3 == EnumFacing.NORTH ? true : var11 && var3 == EnumFacing.SOUTH));
   }

   @Override
   public int quantityDropped(Random var1) {
      return 0;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.TRANSLUCENT;
   }

   @Override
   public void onEntityCollidedWithBlock(World var1, BlockPos var2, IBlockState var3, Entity var4) {
      if (var4.ridingEntity == null && var4.riddenByEntity == null) {
         var4.setPortal(var2);
      }
   }

   @Override
   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (var4.nextInt(100) == 0) {
         var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "portal.portal", 0.5F, var4.nextFloat() * 0.4F + 0.8F, false);
      }

      for (int var6 = 0; var6 < 4; var6++) {
         double var7 = var2.getX() + var4.nextFloat();
         double var9 = var2.getY() + var4.nextFloat();
         double var11 = var2.getZ() + var4.nextFloat();
         double var13 = (var4.nextFloat() - 0.5) * 0.5;
         double var15 = (var4.nextFloat() - 0.5) * 0.5;
         double var17 = (var4.nextFloat() - 0.5) * 0.5;
         int var19 = var4.nextInt(2) * 2 - 1;
         if (var1.getBlockState(var2.west()).getBlock() != this && var1.getBlockState(var2.east()).getBlock() != this) {
            var7 = var2.getX() + 0.5 + 0.25 * var19;
            var13 = var4.nextFloat() * 2.0F * var19;
         } else {
            var11 = var2.getZ() + 0.5 + 0.25 * var19;
            var17 = var4.nextFloat() * 2.0F * var19;
         }

         var1.spawnParticle(EnumParticleTypes.PORTAL, var7, var9, var11, var13, var15, var17, new int[0]);
      }
   }

   @Override
   public Item getItem(World var1, BlockPos var2) {
      return null;
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(AXIS, (var1 & 3) == 2 ? EnumFacing$Axis.Z : EnumFacing$Axis.X);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      return getMetaForAxis((EnumFacing$Axis)var1.getValue(AXIS));
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{AXIS});
   }

   public BlockPattern$PatternHelper e(World var1, BlockPos var2) {
      EnumFacing$Axis var4 = EnumFacing$Axis.Z;
      BlockPortal$Size var5 = new BlockPortal$Size(var1, var2, EnumFacing$Axis.X);
      LoadingCache var6 = BlockPattern.l(var1, true);
      if (!var5.M()) {
         var4 = EnumFacing$Axis.X;
         var5 = new BlockPortal$Size(var1, var2, EnumFacing$Axis.Z);
      }

      if (!var5.M()) {
         return new BlockPattern$PatternHelper(var2, EnumFacing.NORTH, EnumFacing.UP, var6, 1, 1, 1);
      }

      int[] var7 = new int[EnumFacing$AxisDirection.values().length];
      EnumFacing var8 = var5.y.rotateYCCW();
      BlockPos var9 = var5.L.up(var5.z() - 1);

      for (EnumFacing$AxisDirection var13 : EnumFacing$AxisDirection.values()) {
         BlockPattern$PatternHelper var14 = new BlockPattern$PatternHelper(
            var8.getAxisDirection() == var13 ? var9 : var9.offset(var5.y, var5.T() - 1),
            EnumFacing.getFacingFromAxis(var13, var4),
            EnumFacing.UP,
            var6,
            var5.T(),
            var5.z(),
            1
         );

         for (int var15 = 0; var15 < var5.T(); var15++) {
            for (int var16 = 0; var16 < var5.z(); var16++) {
               BlockWorldState var17 = var14.translateOffset(var15, var16, 1);
               if (var17.getBlockState() != null && var17.getBlockState().getBlock().getMaterial() != Material.air) {
                  var7[var13.ordinal()]++;
               }
            }
         }
      }

      EnumFacing$AxisDirection var18 = EnumFacing$AxisDirection.POSITIVE;

      for (EnumFacing$AxisDirection var22 : EnumFacing$AxisDirection.values()) {
         if (var7[var22.ordinal()] < var7[var18.ordinal()]) {
            var18 = var22;
         }
      }

      return new BlockPattern$PatternHelper(
         var8.getAxisDirection() == var18 ? var9 : var9.offset(var5.y, var5.T() - 1),
         EnumFacing.getFacingFromAxis(var18, var4),
         EnumFacing.UP,
         var6,
         var5.T(),
         var5.z(),
         1
      );
   }
}
