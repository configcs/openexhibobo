package client.util;

import java.util.Iterator;
import net.minecraft.util.BlockPos;

public class BlockPositionIterable implements Iterable {
   final BlockPos blockPos;
   final BlockPos blockPos_2;

   public BlockPositionIterable(BlockPos var1, BlockPos var2) {
      this.blockPos = var1;
      this.blockPos_2 = var2;
   }

   public Iterator iterator() {
      return new BlockPosIterator(this);
   }
}
