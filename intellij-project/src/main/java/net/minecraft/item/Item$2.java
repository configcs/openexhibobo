package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.BlockDirt$DirtType;

public class Item$2 implements Function {
   public String apply(ItemStack var1) {
      return BlockDirt$DirtType.byMetadata(var1.getMetadata()).I();
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
