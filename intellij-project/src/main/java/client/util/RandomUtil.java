package client.util;

import java.util.Random;

public class RandomUtil {
   public static final Random RANDOM = new Random();

   public static long randomLong(long var0, long var2) {
      return (long)randomDouble((double)var0, (double)(var2 + 1L));
   }

   public static float randomFloat(float var0, float var1) {
      return RANDOM.nextFloat() * (var1 - var0) + var0;
   }

   public static double randomDouble(double var0, double var2) {
      return RANDOM.nextDouble() * (var2 - var0) + var0;
   }
}
