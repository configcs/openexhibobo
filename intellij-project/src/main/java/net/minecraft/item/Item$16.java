package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockPrismarine$EnumType;

public class Item$16 implements Function {
   public String apply(ItemStack var1) {
      return BlockPrismarine$EnumType.byMetadata(var1.getMetadata()).m();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
