package net.minecraft.world.biome;

import net.minecraft.util.WeightedRandom$Item;

public class BiomeGenBase$SpawnListEntry extends WeightedRandom$Item {
   public Class entityClass;
   public int minGroupCount;
   public int maxGroupCount;

   public BiomeGenBase$SpawnListEntry(Class var1, int var2, int var3, int var4) {
      super(var2);
      this.entityClass = var1;
      this.minGroupCount = var3;
      this.maxGroupCount = var4;
   }

   public String toString() {
      String var10000 = this.entityClass.getSimpleName();
      int var1 = this.itemWeight;
      int var2 = this.maxGroupCount;
      int var3 = this.minGroupCount;
      return var10000 + "*(" + var3 + "-" + var2 + "):" + var1;
   }
}
