package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.RegistryDefaulted;
import net.minecraft.world.World;

public class BlockDispenser extends BlockContainer {
   public static final PropertyDirection FACING = PropertyDirection.create("facing");
   public static final PropertyBool TRIGGERED = PropertyBool.create("triggered");
   public static final RegistryDefaulted dispenseBehaviorRegistry = new RegistryDefaulted(new BehaviorDefaultDispenseItem());
   public Random rand = new Random();

   public BlockDispenser() {
      super(Material.rock);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(TRIGGERED, false));
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   public int tickRate(World var1) {
      return 4;
   }

   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      super.onBlockAdded(var1, var2, var3);
      this.setDefaultDirection(var1, var2, var3);
   }

   public void setDefaultDirection(World var1, BlockPos var2, IBlockState var3) {
      if (!var1.isRemote) {
         EnumFacing var5 = (EnumFacing)var3.getValue(FACING);
         boolean var6 = var1.getBlockState(var2.north()).getBlock().a();
         boolean var7 = var1.getBlockState(var2.south()).getBlock().a();
         if (var5 == EnumFacing.NORTH && var6 && !var7) {
            var5 = EnumFacing.SOUTH;
         } else if (var5 == EnumFacing.SOUTH && var7 && !var6) {
            var5 = EnumFacing.NORTH;
         } else {
            boolean var8 = var1.getBlockState(var2.west()).getBlock().a();
            boolean var9 = var1.getBlockState(var2.east()).getBlock().a();
            if (var5 == EnumFacing.WEST && var8 && !var9) {
               var5 = EnumFacing.EAST;
            } else if (var5 == EnumFacing.EAST && var9 && !var8) {
               var5 = EnumFacing.WEST;
            }
         }

         var1.setBlockState(var2, var3.withProperty(FACING, var5).withProperty(TRIGGERED, false), 2);
      }

   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var1.isRemote) {
         return true;
      } else {
         TileEntity var10 = var1.getTileEntity(var2);
         if (var10 instanceof TileEntityDispenser) {
            var4.displayGUIChest((TileEntityDispenser)var10);
            if (var10 instanceof TileEntityDropper) {
               var4.triggerAchievement(StatList.V);
            } else {
               var4.triggerAchievement(StatList.Od);
            }
         }

         return true;
      }
   }

   public void dispense(World var1, BlockPos var2) {
      BlockSourceImpl var4 = new BlockSourceImpl(var1, var2);
      TileEntityDispenser var5 = (TileEntityDispenser)var4.getBlockTileEntity();
      if (var5 != null) {
         int var6 = var5.getDispenseSlot();
         if (var6 < 0) {
            var1.playAuxSFX(1001, var2, 0);
         } else {
            ItemStack var7 = var5.getStackInSlot(var6);
            IBehaviorDispenseItem var8 = this.getBehavior(var7);
            if (var8 != IBehaviorDispenseItem.itemDispenseBehaviorProvider) {
               ItemStack var9 = var8.dispense(var4, var7);
               var5.setInventorySlotContents(var6, var9.stackSize <= 0 ? null : var9);
            }
         }
      }

   }

   public IBehaviorDispenseItem getBehavior(ItemStack var1) {
      return (IBehaviorDispenseItem)dispenseBehaviorRegistry.getObject(var1 == null ? null : var1.getItem());
   }

   public void onNeighborBlockChange(World var1, BlockPos var2, IBlockState var3, Block var4) {
      boolean var6 = var1.isBlockPowered(var2) || var1.isBlockPowered(var2.up());
      boolean var7 = (Boolean)var3.getValue(TRIGGERED);
      if (var6 && !var7) {
         var1.scheduleUpdate(var2, this, this.tickRate(var1));
         var1.setBlockState(var2, var3.withProperty(TRIGGERED, true), 4);
      } else if (!var6 && var7) {
         var1.setBlockState(var2, var3.withProperty(TRIGGERED, false), 4);
      }

   }

   public void updateTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (!var1.isRemote) {
         this.dispense(var1, var2);
      }

   }

   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntityDispenser();
   }

   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getDefaultState().withProperty(FACING, BlockPistonBase.getFacingFromEntity(var1, var2, var8)).withProperty(TRIGGERED, false);
   }

   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
      var1.setBlockState(var2, var3.withProperty(FACING, BlockPistonBase.getFacingFromEntity(var1, var2, var4)), 2);
      if (var5.hasDisplayName()) {
         TileEntity var6 = var1.getTileEntity(var2);
         if (var6 instanceof TileEntityDispenser) {
            ((TileEntityDispenser)var6).setCustomName(var5.getDisplayName());
         }
      }

   }

   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      TileEntity var4 = var1.getTileEntity(var2);
      if (var4 instanceof TileEntityDispenser) {
         InventoryHelper.dropInventoryItems(var1, (BlockPos)var2, (TileEntityDispenser)var4);
         var1.updateComparatorOutputLevel(var2, this);
      }

      super.breakBlock(var1, var2, var3);
   }

   public static IPosition getDispensePosition(IBlockSource var0) {
      EnumFacing var1 = getFacing(var0.getBlockMetadata());
      double var2 = var0.E() + 0.7 * (double)var1.G();
      double var4 = var0.U() + 0.7 * (double)var1.W();
      double var6 = var0.e() + 0.7 * (double)var1.m();
      return new PositionImpl(var2, var4, var6);
   }

   public static EnumFacing getFacing(int var0) {
      return EnumFacing.a(var0 & 7);
   }

   public boolean hasComparatorInputOverride() {
      return true;
   }

   public int getComparatorInputOverride(World var1, BlockPos var2) {
      return Container.calcRedstone(var1.getTileEntity(var2));
   }

   public int getRenderType() {
      return 3;
   }

   public IBlockState getStateForEntityRender(IBlockState var1) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.SOUTH);
   }

   public IBlockState getStateFromMeta(int var1) {
      return this.getDefaultState().withProperty(FACING, getFacing(var1)).withProperty(TRIGGERED, (var1 & 8) > 0);
   }

   public int getMetaFromState(IBlockState var1) {
      int var2 = 0;
      var2 |= ((EnumFacing)var1.getValue(FACING)).getIndex();
      if ((Boolean)var1.getValue(TRIGGERED)) {
         var2 |= 8;
      }

      return var2;
   }

   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING, TRIGGERED});
   }
}
