package net.minecraft.item;

import com.google.common.base.Function;

public class ItemMultiTexture$1 implements Function {
   final String[] X;

   ItemMultiTexture$1(String[] var1) {
      this.X = var1;
   }

   public String apply(ItemStack var1) {
      int var2 = var1.getMetadata();
      if (var2 < 0 || var2 >= this.X.length) {
         var2 = 0;
      }

      return this.X[var2];
   }

   public Object apply(Object var1) {
      return this.apply((ItemStack)var1);
   }
}
