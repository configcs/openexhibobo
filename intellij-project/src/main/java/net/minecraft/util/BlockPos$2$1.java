package net.minecraft.util;

import com.google.common.collect.AbstractIterator;

public class BlockPos$2$1 extends AbstractIterator {
   public BlockPos$MutableBlockPos theBlockPos;
   final BlockPos$2 this$0;

   BlockPos$2$1(BlockPos$2 var1) {
      this.this$0 = var1;
      this.theBlockPos = null;
   }

   public BlockPos$MutableBlockPos computeNext() {
      if (this.theBlockPos == null) {
         this.theBlockPos = new BlockPos$MutableBlockPos(this.this$0.h.getX(), this.this$0.h.getY(), this.this$0.h.getZ());
         return this.theBlockPos;
      } else if (this.theBlockPos.equals(this.this$0.U)) {
         return (BlockPos$MutableBlockPos)this.endOfData();
      } else {
         int var2 = this.theBlockPos.getX();
         int var3 = this.theBlockPos.getY();
         int var4 = this.theBlockPos.getZ();
         if (var2 < this.this$0.U.getX()) {
            ++var2;
         } else if (var3 < this.this$0.U.getY()) {
            var2 = this.this$0.h.getX();
            ++var3;
         } else if (var4 < this.this$0.U.getZ()) {
            var2 = this.this$0.h.getX();
            var3 = this.this$0.h.getY();
            ++var4;
         }

         this.theBlockPos.x = var2;
         this.theBlockPos.y = var3;
         this.theBlockPos.z = var4;
         return this.theBlockPos;
      }
   }

   public Object computeNext2() {
      return this.computeNext();
   }
}
