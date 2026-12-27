package net.minecraft.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockSourceImpl implements IBlockSource {
   public final World worldObj;
   public final BlockPos pos;

   public BlockSourceImpl(World var1, BlockPos var2) {
      this.worldObj = var1;
      this.pos = var2;
   }

   public World getWorld() {
      return this.worldObj;
   }

   public double E() {
      return (double)this.pos.getX() + (double)0.5F;
   }

   public double U() {
      return (double)this.pos.getY() + (double)0.5F;
   }

   public double e() {
      return (double)this.pos.getZ() + (double)0.5F;
   }

   public BlockPos getBlockPos() {
      return this.pos;
   }

   public int getBlockMetadata() {
      IBlockState var1 = this.worldObj.getBlockState(this.pos);
      return var1.getBlock().getMetaFromState(var1);
   }

   public TileEntity getBlockTileEntity() {
      return this.worldObj.getTileEntity(this.pos);
   }
}
