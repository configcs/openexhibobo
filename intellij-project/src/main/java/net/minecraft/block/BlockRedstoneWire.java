package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneWire extends Block {
   public static final PropertyEnum NORTH = PropertyEnum.create("north", BlockRedstoneWire$EnumAttachPosition.class);
   public static final PropertyEnum EAST = PropertyEnum.create("east", BlockRedstoneWire$EnumAttachPosition.class);
   public static final PropertyEnum SOUTH = PropertyEnum.create("south", BlockRedstoneWire$EnumAttachPosition.class);
   public static final PropertyEnum WEST = PropertyEnum.create("west", BlockRedstoneWire$EnumAttachPosition.class);
   public static final PropertyInteger POWER = PropertyInteger.create("power", 0, 15);
   public boolean canProvidePower = true;
   public final Set blocksNeedingUpdate = Sets.newHashSet();
   public static final long b = -1387730184194490368L;

   public BlockRedstoneWire() {
      super(Material.circuits);
      this.setDefaultState(this.blockState.getBaseState().withProperty(NORTH, BlockRedstoneWire$EnumAttachPosition.NONE).withProperty(EAST, BlockRedstoneWire$EnumAttachPosition.NONE).withProperty(SOUTH, BlockRedstoneWire$EnumAttachPosition.NONE).withProperty(WEST, BlockRedstoneWire$EnumAttachPosition.NONE).withProperty(POWER, 0));
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
   }

   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      var1 = var1.withProperty(WEST, this.getAttachPosition(var2, var3, EnumFacing.WEST));
      var1 = var1.withProperty(EAST, this.getAttachPosition(var2, var3, EnumFacing.EAST));
      var1 = var1.withProperty(NORTH, this.getAttachPosition(var2, var3, EnumFacing.NORTH));
      var1 = var1.withProperty(SOUTH, this.getAttachPosition(var2, var3, EnumFacing.SOUTH));
      return var1;
   }

   public BlockRedstoneWire$EnumAttachPosition getAttachPosition(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      BlockPos var4 = var2.offset(var3);
      Block var5 = var1.getBlockState(var2.offset(var3)).getBlock();
      if (!r(var1.getBlockState(var4), var3) && (var5.h() || !j(var1.getBlockState(var4.down())))) {
         Block var6 = var1.getBlockState(var2.up()).getBlock();
         return !var6.h() && var5.h() && j(var1.getBlockState(var4.up())) ? BlockRedstoneWire$EnumAttachPosition.UP : BlockRedstoneWire$EnumAttachPosition.NONE;
      } else {
         return BlockRedstoneWire$EnumAttachPosition.SIDE;
      }
   }

   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean isFullCube() {
      return false;
   }

   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      IBlockState var4 = var1.getBlockState(var2);
      return var4.getBlock() != this ? super.colorMultiplier(var1, var2, var3) : this.colorMultiplier((Integer)var4.getValue(POWER));
   }

   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      return World.P(var1, var2.down()) || var1.getBlockState(var2.down()).getBlock() == Blocks.glowstone;
   }

   public IBlockState updateSurroundingRedstone(World var1, BlockPos var2, IBlockState var3) {
      var3 = this.calculateCurrentChanges(var1, var2, var2, var3);
      ArrayList var5 = Lists.newArrayList(this.blocksNeedingUpdate);
      this.blocksNeedingUpdate.clear();

      for(BlockPos var7 : client.util.DecompilerRuntime.<BlockPos>asIterable(var5)) {
         var1.notifyNeighborsOfStateChange(var7, this);
      }

      return var3;
   }

   public IBlockState calculateCurrentChanges(World var1, BlockPos var2, BlockPos var3, IBlockState var4) {
      IBlockState var6 = var4;
      int var7 = (Integer)var4.getValue(POWER);
      int var8 = 0;
      var8 = this.getMaxCurrentStrength(var1, var3, var8);
      this.canProvidePower = false;
      int var9 = var1.isBlockIndirectlyGettingPowered(var2);
      this.canProvidePower = true;
      if (var9 > 0 && var9 > var8 - 1) {
         var8 = var9;
      }

      int var10 = 0;

      for(EnumFacing var12 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         BlockPos var13 = var2.offset(var12);
         boolean var14 = var13.getX() != var3.getX() || var13.getZ() != var3.getZ();
         if (var14) {
            var10 = this.getMaxCurrentStrength(var1, var13, var10);
         }

         if (var1.getBlockState(var13).getBlock().isNormalCube() && !var1.getBlockState(var2.up()).getBlock().isNormalCube()) {
            if (var14 && var2.getY() >= var3.getY()) {
               var10 = this.getMaxCurrentStrength(var1, var13.up(), var10);
            }
         } else if (!var1.getBlockState(var13).getBlock().isNormalCube() && var14 && var2.getY() <= var3.getY()) {
            var10 = this.getMaxCurrentStrength(var1, var13.down(), var10);
         }
      }

      if (var10 > var8) {
         var8 = var10 - 1;
      } else if (var8 > 0) {
         --var8;
      } else {
         var8 = 0;
      }

      if (var9 > var8 - 1) {
         var8 = var9;
      }

      if (var7 != var8) {
         var4 = var4.withProperty(POWER, var8);
         if (var1.getBlockState(var2) == var6) {
            var1.setBlockState(var2, var4, 2);
         }

         this.blocksNeedingUpdate.add(var2);

         for(EnumFacing var20 : EnumFacing.values()) {
            this.blocksNeedingUpdate.add(var2.offset(var20));
         }
      }

      return var4;
   }

   public void notifyWireNeighborsOfStateChange(World var1, BlockPos var2) {
      if (var1.getBlockState(var2).getBlock() == this) {
         var1.notifyNeighborsOfStateChange(var2, this);

         for(EnumFacing var7 : EnumFacing.values()) {
            var1.notifyNeighborsOfStateChange(var2.offset(var7), this);
         }
      }

   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      if (!var1.isRemote) {
         this.updateSurroundingRedstone(var1, var2, var3);

         for(EnumFacing var6 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.VERTICAL)) {
            var1.notifyNeighborsOfStateChange(var2.offset(var6), this);
         }

         for(EnumFacing var10 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            this.notifyWireNeighborsOfStateChange(var1, var2.offset(var10));
         }

         for(EnumFacing var11 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            BlockPos var7 = var2.offset(var11);
            if (var1.getBlockState(var7).getBlock().isNormalCube()) {
               this.notifyWireNeighborsOfStateChange(var1, var7.up());
            } else {
               this.notifyWireNeighborsOfStateChange(var1, var7.down());
            }
         }
      }

   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      super.breakBlock(var1, var2, var3);
      if (!var1.isRemote) {
         for(EnumFacing var8 : EnumFacing.values()) {
            var1.notifyNeighborsOfStateChange(var2.offset(var8), this);
         }

         this.updateSurroundingRedstone(var1, var2, var3);

         for(EnumFacing var11 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            this.notifyWireNeighborsOfStateChange(var1, var2.offset(var11));
         }

         for(EnumFacing var12 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            BlockPos var13 = var2.offset(var12);
            if (var1.getBlockState(var13).getBlock().isNormalCube()) {
               this.notifyWireNeighborsOfStateChange(var1, var13.up());
            } else {
               this.notifyWireNeighborsOfStateChange(var1, var13.down());
            }
         }
      }

   }

   public int getMaxCurrentStrength(World var1, BlockPos var2, int var3) {
      if (var1.getBlockState(var2).getBlock() != this) {
         return var3;
      } else {
         int var4 = (Integer)var1.getBlockState(var2).getValue(POWER);
         return var4 > var3 ? var4 : var3;
      }
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (!var1.isRemote) {
         if (this.canPlaceBlockAt(var1, var2)) {
            this.updateSurroundingRedstone(var1, var2, var3);
         } else {
            this.dropBlockAsItem(var1, var2, var3, 0);
            var1.setBlockToAir(var2);
         }
      }

   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Items.redstone;
   }

   public int getStrongPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return !this.canProvidePower ? 0 : this.getWeakPower(var1, var2, var3, var4);
   }

   public int getWeakPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      if (!this.canProvidePower) {
         return 0;
      } else {
         int var6 = (Integer)var3.getValue(POWER);
         if (var6 == 0) {
            return 0;
         } else if (var4 == EnumFacing.UP) {
            return var6;
         } else {
            EnumSet var7 = EnumSet.noneOf(EnumFacing.class);

            for(EnumFacing var9 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
               if (this.F(var1, var2, var9)) {
                  var7.add(var9);
               }
            }

            if (var4.getAxis().h() && var7.isEmpty()) {
               return var6;
            } else if (var7.contains(var4) && !var7.contains(var4.rotateYCCW()) && !var7.contains(var4.rotateY())) {
               return var6;
            } else {
               return 0;
            }
         }
      }
   }

   public boolean F(IBlockAccess var1, BlockPos var2, EnumFacing var3) {
      BlockPos var4 = var2.offset(var3);
      IBlockState var5 = var1.getBlockState(var4);
      Block var6 = var5.getBlock();
      boolean var7 = var6.isNormalCube();
      boolean var8 = var1.getBlockState(var2.up()).getBlock().isNormalCube();
      return !var8 && var7 && c(var1, var4.up()) ? true : (r(var5, var3) ? true : (var6 == Blocks.powered_repeater && var5.getValue(BlockRedstoneDiode.FACING) == var3 ? true : !var7 && c(var1, var4.down())));
   }

   public static boolean c(IBlockAccess var0, BlockPos var1) {
      return j(var0.getBlockState(var1));
   }

   public static boolean j(IBlockState var0) {
      return r(var0, (EnumFacing)null);
   }

   public static boolean r(IBlockState var0, EnumFacing var1) {
      Block var2 = var0.getBlock();
      if (var2 == Blocks.redstone_wire) {
         return true;
      } else if (Blocks.unpowered_repeater.isAssociated(var2)) {
         EnumFacing var3 = (EnumFacing)var0.getValue(BlockRedstoneRepeater.FACING);
         return var3 == var1 || var3.getOpposite() == var1;
      } else {
         return var2.canProvidePower() && var1 != null;
      }
   }

   public boolean canProvidePower() {
      return this.canProvidePower;
   }

   public int colorMultiplier(int var1) {
      float var2 = (float)var1 / 15.0F;
      float var3 = var2 * 0.6F + 0.4F;
      if (var1 == 0) {
         var3 = 0.3F;
      }

      float var4 = var2 * var2 * 0.7F - 0.5F;
      float var5 = var2 * var2 * 0.6F - 0.7F;
      if (var4 < 0.0F) {
         var4 = 0.0F;
      }

      if (var5 < 0.0F) {
         var5 = 0.0F;
      }

      int var6 = MathHelper.clamp_int((int)(var3 * 255.0F), 0, 255);
      int var7 = MathHelper.clamp_int((int)(var4 * 255.0F), 0, 255);
      int var8 = MathHelper.clamp_int((int)(var5 * 255.0F), 0, 255);
      return (int)b | var6 << 16 | var7 << 8 | var8;
   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      int var5 = (Integer)var3.getValue(POWER);
      if (var5 != 0) {
         double var6 = (double)var2.getX() + (double)0.5F + ((double)var4.nextFloat() - (double)0.5F) * 0.2;
         double var8 = (double)((float)var2.getY() + 0.0625F);
         double var10 = (double)var2.getZ() + (double)0.5F + ((double)var4.nextFloat() - (double)0.5F) * 0.2;
         float var12 = (float)var5 / 15.0F;
         float var13 = var12 * 0.6F + 0.4F;
         float var14 = Math.max(0.0F, var12 * var12 * 0.7F - 0.5F);
         float var15 = Math.max(0.0F, var12 * var12 * 0.6F - 0.7F);
         var1.spawnParticle(EnumParticleTypes.REDSTONE, var6, var8, var10, (double)var13, (double)var14, (double)var15, new int[0]);
      }

   }

   public Item getItem(World var1, BlockPos var2) {
      return Items.redstone;
   }

   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT;
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(POWER, var1);
   }

   public int getMetaFromState(IBlockState var1) {
      return (Integer)var1.getValue(POWER);
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{NORTH, EAST, SOUTH, WEST, POWER});
   }
}
