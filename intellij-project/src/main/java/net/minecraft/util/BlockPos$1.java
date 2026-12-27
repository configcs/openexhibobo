package net.minecraft.util;

import java.util.Iterator;

public class BlockPos$1 implements Iterable {
   final BlockPos val$blockpos;
   final BlockPos val$blockpos1;

   BlockPos$1(BlockPos var1, BlockPos var2) {
      this.val$blockpos = var1;
      this.val$blockpos1 = var2;
   }

   public Iterator iterator() {
      return new BlockPos$1$1(this);
   }
}
