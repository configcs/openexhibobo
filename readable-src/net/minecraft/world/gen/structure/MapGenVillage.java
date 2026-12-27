package net.minecraft.world.gen.structure;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;

public class MapGenVillage extends MapGenStructure {
   public static final List villageSpawnBiomes;
   public int terrainType;
   public int d;
   public int b;

   public MapGenVillage() {
      this.d = 32;
      this.b = 8;
   }

   public MapGenVillage(Map var1) {
      this();

      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entrySet())) {
         if (((String)var4.getKey()).equals("size")) {
            this.terrainType = MathHelper.parseIntWithDefaultAndMax((String)var4.getValue(), this.terrainType, 0);
         } else if (((String)var4.getKey()).equals("distance")) {
            this.d = MathHelper.parseIntWithDefaultAndMax((String)var4.getValue(), this.d, this.b + 1);
         }
      }

   }

   public String getStructureName() {
      return "Village";
   }

   public boolean canSpawnStructureAtCoords(int var1, int var2) {
      int var3 = var1;
      int var4 = var2;
      if (var1 < 0) {
         var1 -= this.d - 1;
      }

      if (var2 < 0) {
         var2 -= this.d - 1;
      }

      int var5 = var1 / this.d;
      int var6 = var2 / this.d;
      Random var7 = this.worldObj.setRandomSeed(var5, var6, 10387312);
      var5 *= this.d;
      var6 *= this.d;
      var5 += var7.nextInt(this.d - this.b);
      var6 += var7.nextInt(this.d - this.b);
      if (var3 == var5 && var4 == var6) {
         boolean var8 = this.worldObj.getWorldChunkManager().areBiomesViable(var3 * 16 + 8, var4 * 16 + 8, 0, villageSpawnBiomes);
         if (var8) {
            return true;
         }
      }

      return false;
   }

   public StructureStart getStructureStart(int var1, int var2) {
      return new MapGenVillage$Start(this.worldObj, this.rand, var1, var2, this.terrainType);
   }

   static {
      villageSpawnBiomes = Arrays.asList(BiomeGenBase.plains, BiomeGenBase.desert, BiomeGenBase.F3);
   }
}
