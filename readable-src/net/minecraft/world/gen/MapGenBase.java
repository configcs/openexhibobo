package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;

public class MapGenBase {
   public int range;
   public Random rand;
   public World worldObj;
   public static final long f = -8031875730155503608L;

   public MapGenBase() {
      this.range = (int)f;
      this.rand = new Random();
   }

   public void generate(IChunkProvider var1, World var2, int var3, int var4, ChunkPrimer var5) {
      int var7 = this.range;
      this.worldObj = var2;
      this.rand.setSeed(var2.getTotalWorldTime());
      long var8 = this.rand.nextLong();
      long var10 = this.rand.nextLong();

      for(int var12 = var3 - var7; var12 <= var3 + var7; ++var12) {
         for(int var13 = var4 - var7; var13 <= var4 + var7; ++var13) {
            long var14 = (long)var12 * var8;
            long var16 = (long)var13 * var10;
            this.rand.setSeed(var14 ^ var16 ^ var2.getTotalWorldTime());
            this.recursiveGenerate(var2, var12, var13, var3, var4, var5);
         }
      }

   }

   public void recursiveGenerate(World var1, int var2, int var3, int var4, int var5, ChunkPrimer var6) {
   }
}
