package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockWall$EnumType;

public class Item$14 implements Function {
   public String apply(ItemStack var1) {
      return BlockWall$EnumType.byMetadata(var1.getMetadata()).C();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
