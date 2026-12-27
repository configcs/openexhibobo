package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

public class World$2 implements Callable {
   final Block val$blockIn;

   World$2(World var1, Block var2) {
      this.val$blockIn = var2;
   }

   public String call() throws Exception {
      try {
         return String.format("ID #%d (%s // %s)", Block.getIdFromBlock(this.val$blockIn), this.val$blockIn.getUnlocalizedName(), this.val$blockIn.getClass().getCanonicalName());
      } catch (Throwable var2) {
         return "ID #" + Block.getIdFromBlock(this.val$blockIn);
      }
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
