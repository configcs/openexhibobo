package net.minecraft.block;

import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.BlockPos;

public class BlockBeacon$1$1 implements Runnable {
   final BlockPos r;
   final BlockBeacon$1 U;

   BlockBeacon$1$1(BlockBeacon$1 var1, BlockPos var2) {
      this.U = var1;
      this.r = var2;
   }

   public void run() {
      TileEntity var1 = this.U.W.getTileEntity(this.r);
      if (var1 instanceof TileEntityBeacon) {
         ((TileEntityBeacon)var1).updateBeacon();
         this.U.W.addBlockEvent(this.r, Blocks.beacon, 1, 0);
      }

   }
}
