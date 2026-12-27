package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockSilverfish$EnumType;

public class Item$12 implements Function {
   public String apply(ItemStack var1) {
      return BlockSilverfish$EnumType.byMetadata(var1.getMetadata()).Z();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
