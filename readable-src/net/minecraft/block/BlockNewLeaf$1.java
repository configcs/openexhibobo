package net.minecraft.block;

import com.google.common.base.Predicate;

public class BlockNewLeaf$1 implements Predicate {
   public boolean apply(BlockPlanks$EnumType var1) {
      return var1.getMetadata() >= 4;
   }

   public boolean apply(Object var1) {
      return this.apply((BlockPlanks$EnumType)var1);
   }
}
