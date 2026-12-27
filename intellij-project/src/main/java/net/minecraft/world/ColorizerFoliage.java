package net.minecraft.world;

public class ColorizerFoliage {
   public static int[] foliageBuffer = new int[65536];

   public static void setFoliageBiomeColorizer(int[] var0) {
      foliageBuffer = var0;
   }

   public static int getFoliageColor(double var0, double var2) {
      var2 *= var0;
      int var4 = (int)(((double)1.0F - var0) * (double)255.0F);
      int var5 = (int)(((double)1.0F - var2) * (double)255.0F);
      return foliageBuffer[var5 << 8 | var4];
   }

   public static int getFoliageColorPine() {
      return 6396257;
   }

   public static int getFoliageColorBirch() {
      return 8431445;
   }

   public static int getFoliageColorBasic() {
      return 4764952;
   }
}
