package net.minecraft.client.renderer;

import java.util.concurrent.Callable;
import net.minecraft.client.gui.ScaledResolution;

public class EntityRenderer$4 implements Callable {
   final ScaledResolution val$scaledresolution;
   final EntityRenderer this$0;
   public static final String a = "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d";

   EntityRenderer$4(EntityRenderer var1, ScaledResolution var2) {
      this.this$0 = var1;
      this.val$scaledresolution = var2;
   }

   public String call() throws Exception {
      return String.format("Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d", this.val$scaledresolution.getScaledWidth(), this.val$scaledresolution.getScaledHeight(), this.this$0.mc.displayWidth, this.this$0.mc.displayHeight, this.val$scaledresolution.getScaleFactor());
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
