package net.minecraft.block;

import com.google.common.base.Predicate;

public class BlockFlower$1 implements Predicate {
   final BlockFlower G;

   BlockFlower$1(BlockFlower var1) {
      this.G = var1;
   }

   public boolean apply(BlockFlower$EnumFlowerType var1) {
      return var1.getBlockType() == this.G.getBlockType();
   }

   public boolean apply(Object var1) {
      return this.apply((BlockFlower$EnumFlowerType)var1);
   }
}
