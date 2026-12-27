package net.minecraft.dispenser;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;

public interface IBlockSource extends ILocatableSource {
   double E();

   double U();

   double e();

   BlockPos getBlockPos();

   int getBlockMetadata();

   TileEntity getBlockTileEntity();
}
