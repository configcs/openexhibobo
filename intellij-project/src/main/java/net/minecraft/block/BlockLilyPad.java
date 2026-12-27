package net.minecraft.block;

import client.minecraft.ViaLoadingBase;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockLilyPad extends BlockBush {
   public BlockLilyPad() {
      float var1 = 0.5F;
      float var2 = 0.015625F;
      this.setBlockBounds(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   public void addCollisionBoxesToList(World var1, BlockPos var2, IBlockState var3, AxisAlignedBB var4, List var5, Entity var6) {
      if (var6 == null || !(var6 instanceof EntityBoat)) {
         super.addCollisionBoxesToList(var1, var2, var3, var4, var5, var6);
      }

   }

   public AxisAlignedBB getCollisionBoundingBox(World var1, BlockPos var2, IBlockState var3) {
      return ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() <= 47 ? new AxisAlignedBB((double)var2.getX() + this.minX, (double)var2.getY() + this.minY, (double)var2.getZ() + this.minZ, (double)var2.getX() + this.maxX, (double)var2.getY() + this.maxY, (double)var2.getZ() + this.maxZ) : new AxisAlignedBB((double)var2.getX() + (double)0.0625F, (double)var2.getY(), (double)var2.getZ() + (double)0.0625F, (double)var2.getX() + (double)0.9375F, (double)var2.getY() + (double)0.09375F, (double)var2.getZ() + (double)0.9375F);
   }

   public int getBlockColor() {
      return 7455580;
   }

   public int getRenderColor(IBlockState var1) {
      return 7455580;
   }

   public int colorMultiplier(IBlockAccess var1, BlockPos var2, int var3) {
      return 2129968;
   }

   public boolean canPlaceBlockOn(Block var1) {
      return var1 == Blocks.water;
   }

   public boolean canBlockStay(World var1, BlockPos var2, IBlockState var3) {
      if (var2.getY() >= 0 && var2.getY() < 256) {
         IBlockState var4 = var1.getBlockState(var2.down());
         return var4.getBlock().getMaterial() == Material.water && (Integer)var4.getValue(BlockLiquid.LEVEL) == 0;
      } else {
         return false;
      }
   }

   public int getMetaFromState(IBlockState var1) {
      return 0;
   }
}
