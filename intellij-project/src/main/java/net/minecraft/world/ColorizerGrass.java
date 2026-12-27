package net.minecraft.world;

public class ColorizerGrass {
   public static int[] grassBuffer = new int[65536];

   public static void setGrassBiomeColorizer(int[] var0) {
      grassBuffer = var0;
   }

   public static int getGrassColor(double var0, double var2) {
      var2 *= var0;
      int var4 = (int)(((double)1.0F - var0) * (double)255.0F);
      int var5 = (int)(((double)1.0F - var2) * (double)255.0F);
      int var6 = var5 << 8 | var4;
      return var6 > grassBuffer.length ? -65281 : grassBuffer[var6];
   }
}
