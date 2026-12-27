package net.minecraft.block;

import com.google.common.base.Objects;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTripWireHook extends Block {
   public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing$Plane.HORIZONTAL);
   public static final PropertyBool POWERED = PropertyBool.create("powered");
   public static final PropertyBool ATTACHED = PropertyBool.create("attached");
   public static final PropertyBool SUSPENDED = PropertyBool.create("suspended");

   public BlockTripWireHook() {
      super(Material.circuits);
      this.setDefaultState(
         this.blockState
            .getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(POWERED, false)
            .withProperty(ATTACHED, false)
            .withProperty(SUSPENDED, false)
      );
      this.setCreativeTab(CreativeTabs.tabRedstone);
      this.setTickRandomly(true);
   }

   @Override
   public IBlockState getActualState(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return var1.withProperty(SUSPENDED, !World.P(var2, var3.down()));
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

   @Override
   public boolean canPlaceBlockOnSide(World var1, BlockPos var2, EnumFacing var3) {
      return var3.getAxis().h() && var1.getBlockState(var2.offset(var3.getOpposite())).getBlock().isNormalCube();
   }

   @Override
   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      for (EnumFacing var5 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         if (var1.getBlockState(var2.offset(var5)).getBlock().isNormalCube()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      IBlockState var9 = this.getDefaultState().withProperty(POWERED, false).withProperty(ATTACHED, false).withProperty(SUSPENDED, false);
      if (var3.getAxis().h()) {
         var9 = var9.withProperty(FACING, var3);
      }

      return var9;
   }

   @Override
   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
      this.w(var1, var2, var3, false, false, -1, (IBlockState)null);
   }

   @Override
   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      if (var4 != this && this.checkForDrop(var1, var2, var3)) {
         EnumFacing var5 = (EnumFacing)var3.getValue(FACING);
         if (!var1.getBlockState(var2.offset(var5.getOpposite())).getBlock().isNormalCube()) {
            this.dropBlockAsItem(var1, var2, var3, 0);
            var1.setBlockToAir(var2);
         }
      }
   }

   public void w(World var1, BlockPos var2, IBlockState var3, boolean var4, boolean var5, int var6, IBlockState var7) {
      EnumFacing var9 = (EnumFacing)var3.getValue(FACING);
      boolean var10 = (Boolean)var3.getValue(ATTACHED);
      boolean var11 = (Boolean)var3.getValue(POWERED);
      boolean var12 = !World.P(var1, var2.down());
      boolean var13 = !var4;
      boolean var14 = false;
      int var15 = 0;
      IBlockState[] var16 = new IBlockState[42];

      for (int var17 = 1; var17 < 42; var17++) {
         BlockPos var18 = var2.offset(var9, var17);
         IBlockState var19 = var1.getBlockState(var18);
         if (var19.getBlock() == Blocks.tripwire_hook) {
            if (var19.getValue(FACING) == var9.getOpposite()) {
               var15 = var17;
            }
            break;
         }

         if (var19.getBlock() != Blocks.tripwire && var17 != var6) {
            var16[var17] = null;
            var13 = false;
         } else {
            if (var17 == var6) {
               var19 = (IBlockState)Objects.firstNonNull(var7, var19);
            }

            boolean var20 = !(Boolean)var19.getValue(BlockTripWire.DISARMED);
            boolean var21 = (Boolean)var19.getValue(BlockTripWire.POWERED);
            boolean var22 = (Boolean)var19.getValue(BlockTripWire.SUSPENDED);
            var13 &= var22 == var12;
            var14 |= var20 && var21;
            var16[var17] = var19;
            if (var17 == var6) {
               var1.scheduleUpdate(var2, this, this.tickRate(var1));
               var13 &= var20;
            }
         }
      }

      var13 &= var15 > 1;
      var14 &= var13;
      IBlockState var25 = this.getDefaultState().withProperty(ATTACHED, var13).withProperty(POWERED, var14);
      if (var15 > 0) {
         BlockPos var26 = var2.offset(var9, var15);
         EnumFacing var28 = var9.getOpposite();
         var1.setBlockState(var26, var25.withProperty(FACING, var28), 3);
         this.X(var1, var26, var28);
         this.x(var1, var26, var13, var14, var10, var11);
      }

      this.x(var1, var2, var13, var14, var10, var11);
      if (!var4) {
         var1.setBlockState(var2, var25.withProperty(FACING, var9), 3);
         if (var5) {
            this.X(var1, var2, var9);
         }
      }

      if (var10 != var13) {
         for (int var27 = 1; var27 < var15; var27++) {
            BlockPos var29 = var2.offset(var9, var27);
            IBlockState var30 = var16[var27];
            if (var30 != null && var1.getBlockState(var29).getBlock() != Blocks.air) {
               var1.setBlockState(var29, var30.withProperty(ATTACHED, var13), 3);
            }
         }
      }
   }

   @Override
   public void randomTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
   }

   @Override
   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      this.w(var1, var2, var3, false, true, -1, (IBlockState)null);
   }

   public void x(World var1, BlockPos var2, boolean var3, boolean var4, boolean var5, boolean var6) {
      if (var4 && !var6) {
         var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.6F);
      } else if (!var4 && var6) {
         var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.5F);
      } else if (var3 && !var5) {
         var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.7F);
      } else if (!var3 && var5) {
         var1.playSoundEffect(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.bowhit", 0.4F, 1.2F / (var1.rand.nextFloat() * 0.2F + 0.9F));
      }
   }

   public void X(World var1, BlockPos var2, EnumFacing var3) {
      var1.notifyNeighborsOfStateChange(var2, this);
      var1.notifyNeighborsOfStateChange(var2.offset(var3.getOpposite()), this);
   }

   public boolean checkForDrop(World var1, BlockPos var2, IBlockState var3) {
      if (!this.canPlaceBlockAt(var1, var2)) {
         this.dropBlockAsItem(var1, var2, var3, 0);
         var1.setBlockToAir(var2);
         return false;
      } else {
         return true;
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      float var4 = 0.1875F;
      switch (BlockTripWireHook$1.$SwitchMap$net$minecraft$util$EnumFacing[((EnumFacing)var1.getBlockState(var2).getValue(FACING)).ordinal()]) {
         case 1:
            this.setBlockBounds(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
            break;
         case 2:
            this.setBlockBounds(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
            break;
         case 3:
            this.setBlockBounds(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
            break;
         case 4:
            this.setBlockBounds(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
      }
   }

   @Override
   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      boolean var4 = (Boolean)var3.getValue(ATTACHED);
      boolean var5 = (Boolean)var3.getValue(POWERED);
      if (var4 || var5) {
         this.w(var1, var2, var3, true, false, -1, (IBlockState)null);
      }

      if (var5) {
         var1.notifyNeighborsOfStateChange(var2, this);
         var1.notifyNeighborsOfStateChange(var2.offset(((EnumFacing)var3.getValue(FACING)).getOpposite()), this);
      }

      super.breakBlock(var1, var2, var3);
   }

   @Override
   public int getWeakPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return ((Boolean)var3.getValue(POWERED)) ? 15 : 0;
   }

   @Override
   public int getStrongPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return !((Boolean)var3.getValue(POWERED)) ? 0 : (var3.getValue(FACING) == var4 ? 15 : 0);
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public EnumWorldBlockLayer getBlockLayer() {
      return EnumWorldBlockLayer.CUTOUT_MIPPED;
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState()
         .withProperty(FACING, EnumFacing.getHorizontal(var1 & 3))
         .withProperty(POWERED, (var1 & 8) > 0)
         .withProperty(ATTACHED, (var1 & 4) > 0);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      var2 |= ((EnumFacing)var1.getValue(FACING)).getHorizontalIndex();
      if ((Boolean)var1.getValue(POWERED)) {
         var2 |= 8;
      }

      if ((Boolean)var1.getValue(ATTACHED)) {
         var2 |= 4;
      }

      return var2;
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, POWERED, ATTACHED, SUSPENDED});
   }
}
