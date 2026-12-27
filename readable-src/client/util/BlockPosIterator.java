package client.util;

import client.minecraft.CachedBlockPos;
import com.google.common.collect.AbstractIterator;

public class BlockPosIterator extends AbstractIterator {
   public CachedBlockPos cachedBlockPos;
   final BlockPositionIterable blockPositionIterable;

   BlockPosIterator(BlockPositionIterable var1) {
      this.blockPositionIterable = var1;
      this.cachedBlockPos = null;
   }

   public CachedBlockPos getCachedBlockPos() {
      if (this.cachedBlockPos == null) {
         this.cachedBlockPos = new CachedBlockPos(this.blockPositionIterable.blockPos.getX(), this.blockPositionIterable.blockPos.getY(), this.blockPositionIterable.blockPos.getZ(), 3);
         return this.cachedBlockPos;
      } else if (this.cachedBlockPos.equals(this.blockPositionIterable.blockPos_2)) {
         return (CachedBlockPos)this.endOfData();
      } else {
         int var2 = this.cachedBlockPos.getX();
         int var3 = this.cachedBlockPos.getY();
         int var4 = this.cachedBlockPos.getZ();
         if (var2 < this.blockPositionIterable.blockPos_2.getX()) {
            ++var2;
         }

         if (var3 < this.blockPositionIterable.blockPos_2.getY()) {
            var2 = this.blockPositionIterable.blockPos.getX();
            ++var3;
         }

         if (var4 < this.blockPositionIterable.blockPos_2.getZ()) {
            var2 = this.blockPositionIterable.blockPos.getX();
            var3 = this.blockPositionIterable.blockPos.getY();
            ++var4;
         }

         this.cachedBlockPos.setPosition(var2, var3, var4);
         return this.cachedBlockPos;
      }
   }

   public Object computeNext() {
      return this.getCachedBlockPos();
   }
}
