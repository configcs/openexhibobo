package net.minecraft.tileentity;

import java.util.concurrent.Callable;
import net.minecraft.block.state.IBlockState;

public class TileEntity$3 implements Callable {
   final TileEntity this$0;

   TileEntity$3(TileEntity var1) {
      this.this$0 = var1;
   }

   public String call() throws Exception {
      IBlockState var1 = this.this$0.worldObj.getBlockState(this.this$0.pos);
      int var2 = var1.getBlock().getMetaFromState(var1);
      if (var2 < 0) {
         return "Unknown? (Got " + var2 + ")";
      } else {
         String var3 = String.format("%4s", Integer.toBinaryString(var2)).replace(" ", "0");
         return String.format("%1$d / 0x%1$X / 0b%2$s", var2, var3);
      }
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
