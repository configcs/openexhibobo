package net.minecraft.block;

import com.google.common.base.Predicate;

public class BlockRailDetector$1 implements Predicate {
   public boolean apply(BlockRailBase$EnumRailDirection var1) {
      return var1 != BlockRailBase$EnumRailDirection.NORTH_EAST && var1 != BlockRailBase$EnumRailDirection.NORTH_WEST && var1 != BlockRailBase$EnumRailDirection.SOUTH_EAST && var1 != BlockRailBase$EnumRailDirection.SOUTH_WEST;
   }

   public boolean apply(Object var1) {
      return this.apply((BlockRailBase$EnumRailDirection)var1);
   }
}
