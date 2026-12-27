package net.minecraft.world.gen.structure;

import java.util.concurrent.Callable;
import net.minecraft.world.ChunkCoordIntPair;

public class MapGenStructure$2 implements Callable {
   final int val$chunkX;
   final int val$chunkZ;

   MapGenStructure$2(MapGenStructure var1, int var2, int var3) {
      this.val$chunkX = var2;
      this.val$chunkZ = var3;
   }

   public String call() throws Exception {
      return String.valueOf(ChunkCoordIntPair.chunkXZ2Int(this.val$chunkX, this.val$chunkZ));
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
