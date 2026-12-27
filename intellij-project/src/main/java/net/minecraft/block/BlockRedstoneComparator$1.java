package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;

public class BlockRedstoneComparator$1 implements Predicate {
   final EnumFacing val$facing;

   BlockRedstoneComparator$1(BlockRedstoneComparator var1, EnumFacing var2) {
      this.val$facing = var2;
   }

   public boolean apply(Entity var1) {
      return var1 != null && var1.getHorizontalFacing() == this.val$facing;
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
