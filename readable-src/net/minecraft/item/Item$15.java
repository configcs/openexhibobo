package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockDoublePlant$EnumPlantType;

public class Item$15 implements Function {
   public String apply(ItemStack var1) {
      return BlockDoublePlant$EnumPlantType.byMetadata(var1.getMetadata()).z();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
