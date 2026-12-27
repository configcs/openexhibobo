package net.minecraft.block.state;

import com.google.common.base.Predicate;

public class BlockWorldState$1 implements Predicate {
   final Predicate S;

   BlockWorldState$1(Predicate var1) {
      this.S = var1;
   }

   public boolean apply(BlockWorldState var1) {
      return var1 != null && this.S.apply(var1.getBlockState());
   }

   public boolean apply(Object var1) {
      return this.apply((BlockWorldState)var1);
   }
}
