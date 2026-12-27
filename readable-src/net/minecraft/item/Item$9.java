package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockSandStone$EnumType;

public class Item$9 implements Function {
   public String apply(ItemStack var1) {
      return BlockSandStone$EnumType.byMetadata(var1.getMetadata()).T();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
