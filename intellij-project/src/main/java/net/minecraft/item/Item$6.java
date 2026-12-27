package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockPlanks$EnumType;

public class Item$6 implements Function {
   public String apply(ItemStack var1) {
      return BlockPlanks$EnumType.byMetadata(var1.getMetadata()).q();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
