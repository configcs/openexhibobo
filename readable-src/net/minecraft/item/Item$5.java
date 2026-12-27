package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockSand$EnumType;

public class Item$5 implements Function {
   public String apply(ItemStack var1) {
      return BlockSand$EnumType.byMetadata(var1.getMetadata()).Q();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
