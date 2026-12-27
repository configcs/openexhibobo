package client.util;

import java.util.Comparator;
import net.minecraft.world.ChunkCoordIntPair;

public class BlockSearchComparator implements Comparator {
   public final int centerChunkX;
   public final int centerChunkZ;
   public final double targetAngle;
   public final double angleWeight;

   public BlockSearchComparator(int var1, int var2, double var3, double var5) {
      this.centerChunkX = var1;
      this.centerChunkZ = var2;
      this.targetAngle = var3;
      this.angleWeight = (double)1.0F - net.minecraft.util.MathHelper.clampDouble(Math.abs(var5) / (Math.PI / 2D), (double)0.0F, (double)1.0F);
   }

   public int compareChunks(ChunkCoordIntPair var1, ChunkCoordIntPair var2) {
      int var3 = this.computeScore(var1);
      int var4 = this.computeScore(var2);
      return var3 - var4;
   }

   public int computeScore(ChunkCoordIntPair var1) {
      int var2 = var1.chunkXPos - this.centerChunkX;
      int var3 = var1.chunkZPos - this.centerChunkZ;
      int var4 = var2 * var2 + var3 * var3;
      double var5 = net.minecraft.util.MathHelper.atan2((double)var3, (double)var2);
      double var7 = Math.abs(var5 - this.targetAngle);
      if (var7 > Math.PI) {
         var7 = (Math.PI * 2D) - var7;
      }

      var4 = (int)((double)var4 * (double)1000.0F * this.angleWeight * var7 * var7);
      return var4;
   }

   public int compare(Object var1, Object var2) {
      return this.compareChunks((ChunkCoordIntPair)var1, (ChunkCoordIntPair)var2);
   }
}
