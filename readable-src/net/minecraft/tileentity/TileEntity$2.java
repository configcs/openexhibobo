package net.minecraft.tileentity;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

public class TileEntity$2 implements Callable {
   final TileEntity this$0;

   TileEntity$2(TileEntity var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      int var1 = Block.getIdFromBlock(this.this$0.worldObj.getBlockState(this.this$0.pos).getBlock());

      try {
         return String.format("ID #%d (%s // %s)", var1, Block.getBlockById(var1).getUnlocalizedName(), Block.getBlockById(var1).getClass().getCanonicalName());
      } catch (Throwable var3) {
         return "ID #" + var1;
      }
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
