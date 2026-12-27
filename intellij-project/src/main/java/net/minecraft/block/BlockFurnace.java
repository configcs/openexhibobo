package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockFurnace extends BlockContainer {
   public static final PropertyDirection FACING;
   public final boolean isBurning;
   public static boolean keepInventory;

   public BlockFurnace(boolean var1) {
      super(Material.rock);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
      this.isBurning = var1;
   }

   @Override
   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Item.getItemFromBlock(Blocks.furnace);
   }

   @Override
   public void onBlockAdded(World var1, BlockPos var2, IBlockState var3) {
      this.setDefaultFacing(var1, var2, var3);
   }

   public void setDefaultFacing(World var1, BlockPos var2, IBlockState var3) {
      if (!var1.isRemote) {
         Block var5 = var1.getBlockState(var2.north()).getBlock();
         Block var6 = var1.getBlockState(var2.south()).getBlock();
         Block var7 = var1.getBlockState(var2.west()).getBlock();
         Block var8 = var1.getBlockState(var2.east()).getBlock();
         EnumFacing var9 = (EnumFacing)var3.getValue(FACING);
         if (var9 == EnumFacing.NORTH && var5.a() && !var6.a()) {
            var9 = EnumFacing.SOUTH;
         } else if (var9 == EnumFacing.SOUTH && var6.a() && !var5.a()) {
            var9 = EnumFacing.NORTH;
         } else if (var9 == EnumFacing.WEST && var7.a() && !var8.a()) {
            var9 = EnumFacing.EAST;
         } else if (var9 == EnumFacing.EAST && var8.a() && !var7.a()) {
            var9 = EnumFacing.WEST;
         }

         var1.setBlockState(var2, var3.withProperty(FACING, var9), 2);
      }
   }

   @Override
   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      if (this.isBurning) {
         EnumFacing var6 = (EnumFacing)var3.getValue(FACING);
         double var7 = var2.getX() + 0.5;
         double var9 = var2.getY() + var4.nextDouble() * 6.0 / 16.0;
         double var11 = var2.getZ() + 0.5;
         double var13 = 0.52;
         double var15 = var4.nextDouble() * 0.6 - 0.3;
         switch (BlockFurnace$1.c[var6.ordinal()]) {
            case 1:
               var1.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var7 - var13, var9, var11 + var15, 0.0, 0.0, 0.0, new int[0]);
               var1.spawnParticle(EnumParticleTypes.FLAME, var7 - var13, var9, var11 + var15, 0.0, 0.0, 0.0, new int[0]);
               break;
            case 2:
               var1.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var7 + var13, var9, var11 + var15, 0.0, 0.0, 0.0, new int[0]);
               var1.spawnParticle(EnumParticleTypes.FLAME, var7 + var13, var9, var11 + var15, 0.0, 0.0, 0.0, new int[0]);
               break;
            case 3:
               var1.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var7 + var15, var9, var11 - var13, 0.0, 0.0, 0.0, new int[0]);
               var1.spawnParticle(EnumParticleTypes.FLAME, var7 + var15, var9, var11 - var13, 0.0, 0.0, 0.0, new int[0]);
               break;
            case 4:
               var1.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var7 + var15, var9, var11 + var13, 0.0, 0.0, 0.0, new int[0]);
               var1.spawnParticle(EnumParticleTypes.FLAME, var7 + var15, var9, var11 + var13, 0.0, 0.0, 0.0, new int[0]);
         }
      }
   }

   @Override
   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var1.isRemote) {
         return true;
      }

      TileEntity var9 = var1.getTileEntity(var2);
      if (var9 instanceof TileEntityFurnace) {
         var4.displayGUIChest((TileEntityFurnace)var9);
         var4.triggerAchievement(StatList.F);
      }

      return true;
   }

   public static void setState(boolean var0, World var1, BlockPos var2) {
      IBlockState var4 = var1.getBlockState(var2);
      TileEntity var5 = var1.getTileEntity(var2);
      keepInventory = true;
      if (var0) {
         var1.setBlockState(var2, Blocks.lit_furnace.getDefaultState().withProperty(FACING, (EnumFacing)var4.getValue(FACING)), 3);
         var1.setBlockState(var2, Blocks.lit_furnace.getDefaultState().withProperty(FACING, (EnumFacing)var4.getValue(FACING)), 3);
      } else {
         var1.setBlockState(var2, Blocks.furnace.getDefaultState().withProperty(FACING, (EnumFacing)var4.getValue(FACING)), 3);
         var1.setBlockState(var2, Blocks.furnace.getDefaultState().withProperty(FACING, (EnumFacing)var4.getValue(FACING)), 3);
      }

      keepInventory = false;
      if (var5 != null) {
         var5.validate();
         var1.setTileEntity(var2, var5);
      }
   }

   @Override
   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntityFurnace();
   }

   @Override
   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getDefaultState().withProperty(FACING, var8.getHorizontalFacing().getOpposite());
   }

   @Override
   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
      var1.setBlockState(var2, var3.withProperty(FACING, var4.getHorizontalFacing().getOpposite()), 2);
      if (var5.hasDisplayName()) {
         TileEntity var6 = var1.getTileEntity(var2);
         if (var6 instanceof TileEntityFurnace) {
            ((TileEntityFurnace)var6).setCustomInventoryName(var5.getDisplayName());
         }
      }
   }

   @Override
   public void breakBlock(World var1, BlockPos var2, IBlockState var3) {
      if (!keepInventory) {
         TileEntity var4 = var1.getTileEntity(var2);
         if (var4 instanceof TileEntityFurnace) {
            InventoryHelper.dropInventoryItems(var1, var2, (TileEntityFurnace)var4);
            var1.updateComparatorOutputLevel(var2, this);
         }
      }

      super.breakBlock(var1, var2, var3);
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public int getComparatorInputOverride(World var1, BlockPos var2) {
      return Container.calcRedstone(var1.getTileEntity(var2));
   }

   @Override
   public Item getItem(World var1, BlockPos var2) {
      return Item.getItemFromBlock(Blocks.furnace);
   }

   @Override
   public int getRenderType() {
      return 3;
   }

   @Override
   public IBlockState getStateForEntityRender(IBlockState var1) {
      return this.getDefaultState().withProperty(FACING, EnumFacing.SOUTH);
   }

   @Override
   public IBlockState getStateFromMeta(int var1) {
      EnumFacing var2 = EnumFacing.a(var1);
      if (var2.getAxis() == EnumFacing$Axis.Y) {
         var2 = EnumFacing.NORTH;
      }

      return this.getDefaultState().withProperty(FACING, var2);
   }

   @Override
   public int getMetaFromState(IBlockState var1) {
      return ((EnumFacing)var1.getValue(FACING)).getIndex();
   }

   @Override
   public BlockState createBlockState() {
      return new BlockState(this, new IProperty[]{FACING});
   }

   static {
      String var0 = "facing";
      FACING = PropertyDirection.create(var0, EnumFacing$Plane.HORIZONTAL);
   }
}
