package net.minecraft.world.biome;

import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.world.IBlockAccess;

public class BiomeColorHelper {
   public static final BiomeColorHelper$ColorResolver g = new BiomeColorHelper$1();
   public static final BiomeColorHelper$ColorResolver d = new BiomeColorHelper$2();
   public static final BiomeColorHelper$ColorResolver a = new BiomeColorHelper$3();

   public static int getColorAtPos(IBlockAccess var0, BlockPos var1, BiomeColorHelper$ColorResolver var2) {
      int var4 = 0;
      int var5 = 0;
      int var6 = 0;

      for(BlockPos$MutableBlockPos var8 : client.util.DecompilerRuntime.<BlockPos$MutableBlockPos>asIterable(BlockPos.getAllInBoxMutable(var1.add(-1, 0, -1), var1.add(1, 0, 1)))) {
         int var9 = var2.getColorAtPos(var0.getBiomeGenForCoords(var8), var8);
         var4 += (var9 & 16711680) >> 16;
         var5 += (var9 & '\uff00') >> 8;
         var6 += var9 & 255;
      }

      return (var4 / 9 & 255) << 16 | (var5 / 9 & 255) << 8 | var6 / 9 & 255;
   }

   public static int f(IBlockAccess var0, BlockPos var1) {
      return getColorAtPos(var0, var1, g);
   }

   public static int H(IBlockAccess var0, BlockPos var1) {
      return getColorAtPos(var0, var1, d);
   }

   public static int c(IBlockAccess var0, BlockPos var1) {
      return getColorAtPos(var0, var1, a);
   }
}
