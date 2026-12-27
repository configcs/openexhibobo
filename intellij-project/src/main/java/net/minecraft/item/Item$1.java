package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockStone$EnumType;

public class Item$1 implements Function {
   public String apply(ItemStack var1) {
      return BlockStone$EnumType.byMetadata(var1.getMetadata()).i();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
