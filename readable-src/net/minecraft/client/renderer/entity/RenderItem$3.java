package net.minecraft.client.renderer.entity;

import java.util.concurrent.Callable;
import net.minecraft.item.ItemStack;

public class RenderItem$3 implements Callable {
   final ItemStack val$stack;

   RenderItem$3(RenderItem var1, ItemStack var2) {
      this.val$stack = var2;
   }

   public String call() throws Exception {
      return String.valueOf(this.val$stack.getTagCompound());
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
