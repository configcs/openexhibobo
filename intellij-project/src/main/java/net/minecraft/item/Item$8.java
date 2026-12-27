package net.minecraft.item;

import com.google.common.base.Function;

public class Item$8 implements Function {
   public String apply(ItemStack var1) {
      return (var1.getMetadata() & 1) == 1 ? "wet" : "dry";
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
