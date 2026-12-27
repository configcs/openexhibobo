package net.minecraft.client.renderer.entity;

import java.util.concurrent.Callable;
import net.minecraft.item.ItemStack;

public class RenderItem$2 implements Callable {
   final ItemStack val$stack;

   RenderItem$2(RenderItem var1, ItemStack var2) {
      this.val$stack = var2;
   }

   public String call() throws Exception {
      return String.valueOf(this.val$stack.getMetadata());
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
