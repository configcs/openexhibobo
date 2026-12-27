package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockRedSandstone$EnumType;

public class Item$17 implements Function {
   public String apply(ItemStack var1) {
      return BlockRedSandstone$EnumType.byMetadata(var1.getMetadata()).u();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
