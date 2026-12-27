package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockStoneBrick$EnumType;

public class Item$13 implements Function {
   public String apply(ItemStack var1) {
      return BlockStoneBrick$EnumType.byMetadata(var1.getMetadata()).R();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
