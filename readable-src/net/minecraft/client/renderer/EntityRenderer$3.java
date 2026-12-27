package net.minecraft.client.renderer;

import java.util.concurrent.Callable;
import org.lwjgl.input.Mouse;

public class EntityRenderer$3 implements Callable {
   final int val$k1;
   final int val$l1;
   public static final String a = "Scaled: (%d, %d). Absolute: (%d, %d)";

   EntityRenderer$3(EntityRenderer var1, int var2, int var3) {
      this.val$k1 = var2;
      this.val$l1 = var3;
   }

   public String call() throws Exception {
      return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", this.val$k1, this.val$l1, Mouse.getX(), Mouse.getY());
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
