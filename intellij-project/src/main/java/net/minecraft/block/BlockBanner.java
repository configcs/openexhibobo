package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockBanner extends BlockContainer {
   public static final PropertyDirection FACING;
   public static final PropertyInteger ROTATION;

   public BlockBanner() {
      super(Material.wood);
      float var1 = 0.25F;
      float var2 = 1.0F;
      this.setBlockBounds(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
   }

   public String getLocalizedName() {
      return StatCollector.translateToLocal("item.banner.white.name");
   }

   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return null;
   }

   public AxisAlignedBB getSelectedBoundingBox(World var1, BlockPos var2) {
      this.setBlockBoundsBasedOnState(var1, var2);
      return super.getSelectedBoundingBox(var1, var2);
   }

   public boolean isFullCube() {
      return false;
   }

   public boolean isPassable(IBlockAccess var1, BlockPos var2) {
      return true;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean canSpawnInBlock() {
      return true;
   }

   public TileEntity createNewTileEntity(World var1, int var2) {
      return new TileEntityBanner();
   }

   public Item getItemDropped(IBlockState var1, Random var2, int var3) {
      return Items.banner;
   }

   public Item getItem(World var1, BlockPos var2) {
      return Items.banner;
   }

   public void dropBlockAsItemWithChance(World var1, BlockPos var2, IBlockState var3, float var4, int var5) {
      TileEntity var7 = var1.getTileEntity(var2);
      if (var7 instanceof TileEntityBanner) {
         ItemStack var8 = new ItemStack(Items.banner, 1, ((TileEntityBanner)var7).getBaseColor());
         NBTTagCompound var9 = new NBTTagCompound();
         var7.writeToNBT(var9);
         var9.removeTag("x");
         var9.removeTag("y");
         var9.removeTag("z");
         var9.removeTag("id");
         var8.setTagInfo("BlockEntityTag", var9);
         spawnAsEntity(var1, var2, var8);
      } else {
         super.dropBlockAsItemWithChance(var1, var2, var3, var4, var5);
      }

   }

   public boolean canPlaceBlockAt(World var1, BlockPos var2) {
      return !this.hasInvalidNeighbor(var1, var2) && super.canPlaceBlockAt(var1, var2);
   }

   public void harvestBlock(World var1, EntityPlayer var2, BlockPos var3, IBlockState var4, TileEntity var5) {
      if (var5 instanceof TileEntityBanner var7) {
         ItemStack var8 = new ItemStack(Items.banner, 1, ((TileEntityBanner)var5).getBaseColor());
         NBTTagCompound var9 = new NBTTagCompound();
         TileEntityBanner.setBaseColorAndPatterns(var9, var7.getBaseColor(), var7.getPatterns());
         var8.setTagInfo("BlockEntityTag", var9);
         spawnAsEntity(var1, var3, var8);
      } else {
         super.harvestBlock(var1, var2, var3, var4, (TileEntity)null);
      }

   }

   static {
      FACING = PropertyDirection.create("facing", (Predicate)EnumFacing$Plane.HORIZONTAL);
      ROTATION = PropertyInteger.create("rotation", 0, 15);
   }
}
