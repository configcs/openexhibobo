package net.minecraft.util;

import java.util.Collection;
import java.util.Random;

public class WeightedRandom {
   public static int getTotalWeight(Collection var0) {
      int var2 = 0;

      for(WeightedRandom$Item var4 : client.util.DecompilerRuntime.<WeightedRandom$Item>asIterable(var0)) {
         var2 += var4.itemWeight;
      }

      return var2;
   }

   public static WeightedRandom$Item getRandomItem(Random var0, Collection var1, int var2) {
      if (var2 <= 0) {
         throw new IllegalArgumentException();
      } else {
         int var3 = var0.nextInt(var2);
         return getRandomItem(var1, var3);
      }
   }

   public static WeightedRandom$Item getRandomItem(Collection var0, int var1) {
      for(WeightedRandom$Item var4 : client.util.DecompilerRuntime.<WeightedRandom$Item>asIterable(var0)) {
         var1 -= var4.itemWeight;
         if (var1 < 0) {
            return var4;
         }
      }

      return (WeightedRandom$Item)null;
   }

   public static WeightedRandom$Item getRandomItem(Random var0, Collection var1) {
      return getRandomItem(var0, var1, getTotalWeight(var1));
   }
}
