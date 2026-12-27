package net.minecraft.util;

import com.google.common.collect.AbstractIterator;

public class BlockPos$1$1 extends AbstractIterator {
   public BlockPos lastReturned;
   final BlockPos$1 this$0;

   BlockPos$1$1(BlockPos$1 var1) {
      this.this$0 = var1;
      this.lastReturned = null;
   }

   public BlockPos computeNext() {
      if (this.lastReturned == null) {
         this.lastReturned = this.this$0.val$blockpos;
         return this.lastReturned;
      } else if (this.lastReturned.equals(this.this$0.val$blockpos1)) {
         return (BlockPos)this.endOfData();
      } else {
         int var2 = this.lastReturned.getX();
         int var3 = this.lastReturned.getY();
         int var4 = this.lastReturned.getZ();
         if (var2 < this.this$0.val$blockpos1.getX()) {
            ++var2;
         } else if (var3 < this.this$0.val$blockpos1.getY()) {
            var2 = this.this$0.val$blockpos.getX();
            ++var3;
         } else if (var4 < this.this$0.val$blockpos1.getZ()) {
            var2 = this.this$0.val$blockpos.getX();
            var3 = this.this$0.val$blockpos.getY();
            ++var4;
         }

         this.lastReturned = new BlockPos(var2, var3, var4);
         return this.lastReturned;
      }
   }

   public Object computeNext2() {
      return this.computeNext();
   }
}
