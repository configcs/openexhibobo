package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.util.EnumFacing;

public class BlockTorch$1 implements Predicate {
   public boolean apply(EnumFacing var1) {
      return var1 != EnumFacing.DOWN;
   }

   public boolean apply(Object var1) {
      return this.apply((EnumFacing)var1);
   }
}
