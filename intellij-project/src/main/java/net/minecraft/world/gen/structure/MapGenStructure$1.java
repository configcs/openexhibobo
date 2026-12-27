package net.minecraft.world.gen.structure;

import java.util.concurrent.Callable;

public class MapGenStructure$1 implements Callable {
   final int val$chunkX;
   final int val$chunkZ;
   final MapGenStructure this$0;

   MapGenStructure$1(MapGenStructure var1, int var2, int var3) {
      this.this$0 = var1;
      this.val$chunkX = var2;
      this.val$chunkZ = var3;
   }

   public String call() throws Exception {
      return this.this$0.canSpawnStructureAtCoords(this.val$chunkX, this.val$chunkZ) ? "True" : "False";
   }

   public Object call2() throws Exception {
      return this.call();
   }
}
