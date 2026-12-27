package net.minecraft.block;

import com.google.common.base.Predicate;

public class BlockFlower$EnumFlowerType$1 implements Predicate {
   final BlockFlower$EnumFlowerColor O;

   BlockFlower$EnumFlowerType$1(BlockFlower$EnumFlowerColor var1) {
      this.O = var1;
   }

   public boolean apply(BlockFlower$EnumFlowerType var1) {
      return var1.getBlockType() == this.O;
   }

   public boolean apply(Object param1) {
      return this.apply((BlockFlower$EnumFlowerType)param1);
   }
}
