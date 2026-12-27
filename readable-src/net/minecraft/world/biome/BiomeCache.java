package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.LongHashMap;

public class BiomeCache {
   public final WorldChunkManager chunkManager;
   public long lastCleanupTime;
   public LongHashMap cacheMap = new LongHashMap();
   public List cache = Lists.newArrayList();

   public BiomeCache(WorldChunkManager var1) {
      this.chunkManager = var1;
   }

   public BiomeCache$Block getBiomeCacheBlock(int var1, int var2) {
      var1 >>= 4;
      var2 >>= 4;
      long var3 = (long)var1 & 4294967295L | ((long)var2 & 4294967295L) << 32;
      BiomeCache$Block var5 = (BiomeCache$Block)this.cacheMap.getValueByKey(var3);
      if (var5 == null) {
         var5 = new BiomeCache$Block(this, var1, var2);
         this.cacheMap.add(var3, var5);
         this.cache.add(var5);
      }

      var5.lastAccessTime = MinecraftServer.getCurrentTimeMillis();
      return var5;
   }

   public BiomeGenBase W(int var1, int var2, BiomeGenBase var3) {
      BiomeGenBase var4 = this.getBiomeCacheBlock(var1, var2).getBiomeGenAt(var1, var2);
      return var4 == null ? var3 : var4;
   }

   public void cleanupCache() {
      long var2 = MinecraftServer.getCurrentTimeMillis();
      long var4 = var2 - this.lastCleanupTime;
      if (var4 > 7500L || var4 < 0L) {
         this.lastCleanupTime = var2;

         for(int var6 = 0; var6 < this.cache.size(); ++var6) {
            BiomeCache$Block var7 = (BiomeCache$Block)this.cache.get(var6);
            long var8 = var2 - var7.lastAccessTime;
            if (var8 > 30000L || var8 < 0L) {
               this.cache.remove(var6--);
               long var10 = (long)var7.xPosition & 4294967295L | ((long)var7.zPosition & 4294967295L) << 32;
               this.cacheMap.remove(var10);
            }
         }
      }

   }

   public BiomeGenBase[] getCachedBiomes(int var1, int var2) {
      return this.getBiomeCacheBlock(var1, var2).biomes;
   }
}
