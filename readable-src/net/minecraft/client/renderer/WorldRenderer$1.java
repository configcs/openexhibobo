package net.minecraft.client.renderer;

import com.google.common.primitives.Floats;
import java.util.Comparator;

public class WorldRenderer$1 implements Comparator {
   final float[] val$afloat;

   WorldRenderer$1(WorldRenderer var1, float[] var2) {
      this.val$afloat = var2;
   }

   public int compare(Integer var1, Integer var2) {
      return Floats.compare(this.val$afloat[var2], this.val$afloat[var1]);
   }

   public int compare(Object var1, Object var2) {
      return this.compare((Integer)var1, (Integer)var2);
   }
}
