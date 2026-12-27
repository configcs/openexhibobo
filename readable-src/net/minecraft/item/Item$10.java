package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockFlower$EnumFlowerColor;
import net.minecraft.block.BlockFlower$EnumFlowerType;

public class Item$10 implements Function {
   public String apply(ItemStack var1) {
      return BlockFlower$EnumFlowerType.getType(BlockFlower$EnumFlowerColor.YELLOW, var1.getMetadata()).Q();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
