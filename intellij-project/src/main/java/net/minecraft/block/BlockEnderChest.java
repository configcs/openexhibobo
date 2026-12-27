package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class BlockEnderChest extends BlockContainer {
   public static final PropertyDirection FACING;

   public BlockEnderChest() {
      super(Material.rock);
      this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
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

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Item.getItemFromBlock(Blocks.obsidian);
   }

   public int quantityDropped(Random var1) {
      return 8;
   }

   public boolean canSilkHarvest() {
      return true;
   }

   public IBlockState onBlockPlaced(World var1, BlockPos var2, EnumFacing var3, float var4, float var5, float var6, int var7, EntityLivingBase var8) {
      return this.getDefaultState().withProperty(FACING, var8.getHorizontalFacing().getOpposite());
   }

   public void onBlockPlacedBy(World var1, BlockPos var2, IBlockState var3, EntityLivingBase var4, ItemStack var5) {
      var1.setBlockState(var2, var3.withProperty(FACING, var4.getHorizontalFacing().getOpposite()), 2);
   }

   public boolean onBlockActivated(World var1, BlockPos var2, IBlockState var3, EntityPlayer var4, EnumFacing var5, float var6, float var7, float var8) {
      InventoryEnderChest var9 = var4.getInventoryEnderChest();
      TileEntity var10 = var1.getTileEntity(var2);
      if (var9 != null && var10 instanceof TileEntityEnderChest) {
         if (var1.getBlockState(var2.up()).getBlock().isNormalCube()) {
            return true;
         } else if (var1.isRemote) {
            return true;
         } else {
            var9.setChestTileEntity((TileEntityEnderChest)var10);
            var4.displayGUIChest(var9);
            var4.triggerAchievement(StatList.t);
            return true;
         }
      } else {
         return true;
      }
   }

   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntityEnderChest();
   }

   public void randomDisplayTick(World var1, BlockPos var2, IBlockState var3, Random var4) {
      for(int var6 = 0; var6 < 3; ++var6) {
         int var7 = var4.nextInt(2) * 2 - 1;
         int var8 = var4.nextInt(2) * 2 - 1;
         double var9 = (double)var2.getX() + (double)0.5F + (double)0.25F * (double)var7;
         double var11 = (double)((float)var2.getY() + var4.nextFloat());
         double var13 = (double)var2.getZ() + (double)0.5F + (double)0.25F * (double)var8;
         double var15 = (double)(var4.nextFloat() * (float)var7);
         double var17 = ((double)var4.nextFloat() - (double)0.5F) * (double)0.125F;
         double var19 = (double)(var4.nextFloat() * (float)var8);
         var1.spawnParticle(EnumParticleTypes.PORTAL, var9, var11, var13, var15, var17, var19, new int[0]);
      }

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
      String var0 = "facing";
      FACING = PropertyDirection.create(var0, (Predicate)EnumFacing$Plane.HORIZONTAL);
   }
}
