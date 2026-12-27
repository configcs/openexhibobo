package net.minecraft.util;

import java.util.Iterator;

public class BlockPos$2 implements Iterable {
   final BlockPos h;
   final BlockPos U;

   BlockPos$2(BlockPos var1, BlockPos var2) {
      this.h = var1;
      this.U = var2;
   }

   public Iterator iterator() {
      return new BlockPos$2$1(this);
   }
}
