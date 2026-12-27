package client.minecraft.optifine;

import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.MathHelper;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class ChunkBrightness {
   public static int getIntForRenderChunk(RenderChunk var0) {
      ExtendedBlockStorage[] var1 = var0.F().getBlockStorageArray();
      if (var1 == null) {
         return 0;
      } else {
         int var2 = var0.getPosition().getY() >> 4;
         ExtendedBlockStorage var3 = var1[var2];
         return var3 == null ? 0 : var3.x();
      }
   }

   public static double getDoubleForRenderChunk(RenderChunk var0) {
      int var1 = getIntForRenderChunk(var0);
      double var2 = getBrightnessFactor(var1);
      return var2;
   }

   public static double getBrightnessFactor(int var0) {
      double var1 = (double)var0 / (double)4096.0F;
      var1 *= 0.995;
      double var3 = var1 * (double)2.0F - (double)1.0F;
      var3 = MathHelper.clampDouble(var3, (double)-1.0F, (double)1.0F);
      return (double)MathHelper.sqrt_double((double)1.0F - var3 * var3);
   }
}
