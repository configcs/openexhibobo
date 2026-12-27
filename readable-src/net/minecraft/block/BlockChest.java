package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.World;

public class BlockChest extends BlockContainer {
   public static final PropertyDirection FACING;
   public final int chestType;

   public BlockChest(int var1) {
      super(Material.wood);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
      this.chestType = var1;
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean isFullCube() {
      return false;
   }

   public int getRenderType() {
      return 2;
   }

   public void setBlockBoundsBasedOnState(IBlockAccess var1, BlockPos var2) {
      if (var1.getBlockState(var2.north()).getBlock() == this) {
         this.setBlockBounds(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
      } else if (var1.getBlockState(var2.south()).getBlock() == this) {
         this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
      } else if (var1.getBlockState(var2.west()).getBlock() == this) {
         this.setBlockBounds(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
      } else if (var1.getBlockState(var2.east()).getBlock() == this) {
         this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
      } else {
         this.setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
      }

   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      this.checkForSurroundingChests(var1, var2, var3);

      for(EnumFacing var6 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         BlockPos var7 = var2.offset(var6);
         IBlockState var8 = var1.getBlockState(var7);
         if (var8.getBlock() == this) {
            this.checkForSurroundingChests(var1, var7, var8);
         }
      }

   }

   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getDefaultState().withProperty(FACING, var8.getHorizontalFacing());
   }

   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
      EnumFacing var7 = EnumFacing.getHorizontal(MathHelper.floorDouble((double)(var4.rotationYaw * 4.0F / 360.0F) + (double)0.5F) & 3).getOpposite();
      var3 = var3.withProperty(FACING, var7);
      BlockPos var8 = var2.north();
      BlockPos var9 = var2.south();
      BlockPos var10 = var2.west();
      BlockPos var11 = var2.east();
      boolean var12 = this == var1.getBlockState(var8).getBlock();
      boolean var13 = this == var1.getBlockState(var9).getBlock();
      boolean var14 = this == var1.getBlockState(var10).getBlock();
      boolean var15 = this == var1.getBlockState(var11).getBlock();
      if (!var12 && !var13 && !var14 && !var15) {
         var1.setBlockState(var2, var3, 3);
      } else if (var7.getAxis() != EnumFacing$Axis.X || !var12 && !var13) {
         if (var7.getAxis() == EnumFacing$Axis.Z && (var14 || var15)) {
            if (var14) {
               var1.setBlockState(var10, var3, 3);
            } else {
               var1.setBlockState(var11, var3, 3);
            }

            var1.setBlockState(var2, var3, 3);
         }
      } else {
         if (var12) {
            var1.setBlockState(var8, var3, 3);
         } else {
            var1.setBlockState(var9, var3, 3);
         }

         var1.setBlockState(var2, var3, 3);
      }

      if (var5.hasDisplayName()) {
         TileEntity var16 = var1.getTileEntity(var2);
         if (var16 instanceof TileEntityChest) {
            ((TileEntityChest)var16).setCustomName(var5.getDisplayName());
         }
      }

   }

   public IBlockState checkForSurroundingChests(World var1, BlockPos var2, IBlockState var3) {
      if (var1.isRemote) {
         return var3;
      } else {
         IBlockState var5 = var1.getBlockState(var2.north());
         IBlockState var6 = var1.getBlockState(var2.south());
         IBlockState var7 = var1.getBlockState(var2.west());
         IBlockState var8 = var1.getBlockState(var2.east());
         EnumFacing var9 = (EnumFacing)var3.getValue(FACING);
         Block var10 = var5.getBlock();
         Block var11 = var6.getBlock();
         Block var12 = var7.getBlock();
         Block var13 = var8.getBlock();
         if (var10 != this && var11 != this) {
            boolean var23 = var10.a();
            boolean var24 = var11.a();
            if (var12 == this || var13 == this) {
               BlockPos var25 = var12 == this ? var2.west() : var2.east();
               IBlockState var26 = var1.getBlockState(var25.north());
               IBlockState var27 = var1.getBlockState(var25.south());
               var9 = EnumFacing.SOUTH;
               EnumFacing var28;
               if (var12 == this) {
                  var28 = (EnumFacing)var7.getValue(FACING);
               } else {
                  var28 = (EnumFacing)var8.getValue(FACING);
               }

               if (var28 == EnumFacing.NORTH) {
                  var9 = EnumFacing.NORTH;
               }

               Block var20 = var26.getBlock();
               Block var21 = var27.getBlock();
               if ((var23 || var20.a()) && !var24 && !var21.a()) {
                  var9 = EnumFacing.SOUTH;
               }

               if ((var24 || var21.a()) && !var23 && !var20.a()) {
                  var9 = EnumFacing.NORTH;
               }
            }
         } else {
            BlockPos var14 = var10 == this ? var2.north() : var2.south();
            IBlockState var15 = var1.getBlockState(var14.west());
            IBlockState var16 = var1.getBlockState(var14.east());
            var9 = EnumFacing.EAST;
            EnumFacing var17;
            if (var10 == this) {
               var17 = (EnumFacing)var5.getValue(FACING);
            } else {
               var17 = (EnumFacing)var6.getValue(FACING);
            }

            if (var17 == EnumFacing.WEST) {
               var9 = EnumFacing.WEST;
            }

            Block var18 = var15.getBlock();
            Block var19 = var16.getBlock();
            if ((var12.a() || var18.a()) && !var13.a() && !var19.a()) {
               var9 = EnumFacing.EAST;
            }

            if ((var13.a() || var19.a()) && !var12.a() && !var18.a()) {
               var9 = EnumFacing.WEST;
            }
         }

         var3 = var3.withProperty(FACING, var9);
         var1.setBlockState(var2, var3, 3);
         return var3;
      }
   }

   public IBlockState correctFacing(World var1, BlockPos var2, IBlockState var3) {
      EnumFacing var5 = null;

      for(EnumFacing var7 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         IBlockState var8 = var1.getBlockState(var2.offset(var7));
         if (var8.getBlock() == this) {
            return var3;
         }

         if (var8.getBlock().a()) {
            if (var5 != null) {
               var5 = null;
               break;
            }

            var5 = var7;
         }
      }

      if (var5 != null) {
         return var3.withProperty(FACING, var5.getOpposite());
      } else {
         EnumFacing var9 = (EnumFacing)var3.getValue(FACING);
         if (var1.getBlockState(var2.offset(var9)).getBlock().a()) {
            var9 = var9.getOpposite();
         }

         if (var1.getBlockState(var2.offset(var9)).getBlock().a()) {
            var9 = var9.rotateY();
         }

         if (var1.getBlockState(var2.offset(var9)).getBlock().a()) {
            var9 = var9.getOpposite();
         }

         return var3.withProperty(FACING, var9);
      }
   }

   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      int var3 = 0;
      BlockPos var4 = var2.west();
      BlockPos var5 = var2.east();
      BlockPos var6 = var2.north();
      BlockPos var7 = var2.south();
      if (var1.getBlockState(var4).getBlock() == this) {
         if (this.isDoubleChest(var1, var4)) {
            return false;
         }

         ++var3;
      }

      if (var1.getBlockState(var5).getBlock() == this) {
         if (this.isDoubleChest(var1, var5)) {
            return false;
         }

         ++var3;
      }

      if (var1.getBlockState(var6).getBlock() == this) {
         if (this.isDoubleChest(var1, var6)) {
            return false;
         }

         ++var3;
      }

      if (var1.getBlockState(var7).getBlock() == this) {
         if (this.isDoubleChest(var1, var7)) {
            return false;
         }

         ++var3;
      }

      return var3 <= 1;
   }

   public boolean isDoubleChest(World var1, BlockPos var2) {
      if (var1.getBlockState(var2).getBlock() != this) {
         return false;
      } else {
         for(EnumFacing var5 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            if (var1.getBlockState(var2.offset(var5)).getBlock() == this) {
               return true;
            }
         }

         return false;
      }
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      super.onNeighborBlockChange(var1, var2, var3, var4);
      TileEntity var5 = var1.getTileEntity(var2);
      if (var5 instanceof TileEntityChest) {
         var5.updateContainingBlockInfo();
      }

   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      TileEntity var4 = var1.getTileEntity(var2);
      if (var4 instanceof IInventory) {
         InventoryHelper.dropInventoryItems(var1, var2, (IInventory)var4);
         var1.updateComparatorOutputLevel(var2, this);
      }

      super.breakBlock(var1, var2, var3);
   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var1.isRemote) {
         return true;
      } else {
         ILockableContainer var10 = this.getLockableContainer(var1, var2);
         if (var10 != null) {
            var4.displayGUIChest(var10);
            if (this.chestType == 0) {
               var4.triggerAchievement(StatList.D);
            } else if (this.chestType == 1) {
               var4.triggerAchievement(StatList.OM);
            }
         }

         return true;
      }
   }

   public ILockableContainer getLockableContainer(World var1, BlockPos var2) {
      TileEntity var4 = var1.getTileEntity(var2);
      if (!(var4 instanceof ILockableContainer)) {
         return null;
      }

      ILockableContainer var5 = (ILockableContainer)var4;
      if (this.isBlocked(var1, var2)) {
         return null;
      } else {
         for(EnumFacing var7 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
            BlockPos var8 = var2.offset(var7);
            Block var9 = var1.getBlockState(var8).getBlock();
            if (var9 == this) {
               if (this.isBlocked(var1, var8)) {
                  return null;
               }

               TileEntity var10 = var1.getTileEntity(var8);
               if (var10 instanceof TileEntityChest) {
                  if (var7 != EnumFacing.WEST && var7 != EnumFacing.NORTH) {
                     var5 = new InventoryLargeChest("container.chestDouble", (ILockableContainer)var5, (TileEntityChest)var10);
                  } else {
                     var5 = new InventoryLargeChest("container.chestDouble", (TileEntityChest)var10, (ILockableContainer)var5);
                  }
               }
            }
         }

         return (ILockableContainer)var5;
      }
   }

   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntityChest();
   }

   public boolean canProvidePower() {
      return this.chestType == 1;
   }

   public int getWeakPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      if (!this.canProvidePower()) {
         return 0;
      } else {
         int var5 = 0;
         TileEntity var6 = var1.getTileEntity(var2);
         if (var6 instanceof TileEntityChest) {
            var5 = ((TileEntityChest)var6).numPlayersUsing;
         }

         return MathHelper.clamp_int(var5, 0, 15);
      }
   }

   public int getStrongPower(IBlockAccess var1, BlockPos var2, IBlockState var3, EnumFacing var4) {
      return var4 == EnumFacing.UP ? this.getWeakPower(var1, var2, var3, var4) : 0;
   }

   public boolean isBlocked(World var1, BlockPos var2) {
      return this.isBelowSolidBlock(var1, var2) || this.isOcelotSittingOnChest(var1, var2);
   }

   public boolean isBelowSolidBlock(World var1, BlockPos var2) {
      return var1.getBlockState(var2.up()).getBlock().isNormalCube();
   }

   public boolean isOcelotSittingOnChest(World var1, BlockPos var2) {
      for(Entity var5 : client.util.DecompilerRuntime.<Entity>asIterable(var1.getEntitiesWithinAABB(EntityOcelot.class, new AxisAlignedBB((double)var2.getX(), (double)(var2.getY() + 1), (double)var2.getZ(), (double)(var2.getX() + 1), (double)(var2.getY() + 2), (double)(var2.getZ() + 1))))) {
         EntityOcelot var6 = (EntityOcelot)var5;
         if (var6._w()) {
            return true;
         }
      }

      return false;
   }

   public boolean hasComparatorInputOverride() {
      return true;
   }

   public int getComparatorInputOverride(World var1, BlockPos var2) {
      return Container.calcRedstoneFromInventory(this.getLockableContainer(var1, var2));
   }

   public IBlockState getStateFromMeta(int var1) {
      EnumFacing var2 = EnumFacing.a(var1);
      if (var2.getAxis() == EnumFacing$Axis.Y) {
         var2 = EnumFacing.NORTH;
      }

      return this.getDefaultState().withProperty(FACING, var2);
   }

   public int getMetaFromState(IBlockState var1) {
      return ((EnumFacing)var1.getValue(FACING)).getIndex();
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING});
   }

   static {
      FACING = PropertyDirection.create("facing", (Predicate)EnumFacing$Plane.HORIZONTAL);
   }
}
