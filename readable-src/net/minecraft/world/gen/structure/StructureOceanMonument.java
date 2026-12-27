package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase$SpawnListEntry;

public class StructureOceanMonument extends MapGenStructure {
   public int l;
   public int G;
   public static final List I;
   public static final List E;

   public StructureOceanMonument() {
      this.l = 32;
      this.G = 5;
   }

   public StructureOceanMonument(Map var1) {
      this();

      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entrySet())) {
         if (((String)var4.getKey()).equals("spacing")) {
            this.l = MathHelper.parseIntWithDefaultAndMax((String)var4.getValue(), this.l, 1);
         } else if (((String)var4.getKey()).equals("separation")) {
            this.G = MathHelper.parseIntWithDefaultAndMax((String)var4.getValue(), this.G, 1);
         }
      }

   }

   public String getStructureName() {
      return "Monument";
   }

   public boolean canSpawnStructureAtCoords(int var1, int var2) {
      int var3 = var1;
      int var4 = var2;
      if (var1 < 0) {
         var1 -= this.l - 1;
      }

      if (var2 < 0) {
         var2 -= this.l - 1;
      }

      int var5 = var1 / this.l;
      int var6 = var2 / this.l;
      Random var7 = this.worldObj.setRandomSeed(var5, var6, 10387313);
      var5 *= this.l;
      var6 *= this.l;
      var5 += (var7.nextInt(this.l - this.G) + var7.nextInt(this.l - this.G)) / 2;
      var6 += (var7.nextInt(this.l - this.G) + var7.nextInt(this.l - this.G)) / 2;
      if (var3 == var5 && var4 == var6) {
         if (this.worldObj.getWorldChunkManager().getBiomeGenerator(new BlockPos(var3 * 16 + 8, 64, var4 * 16 + 8), (BiomeGenBase)null) != BiomeGenBase.deepOcean) {
            return false;
         }

         boolean var8 = this.worldObj.getWorldChunkManager().areBiomesViable(var3 * 16 + 8, var4 * 16 + 8, 29, I);
         if (var8) {
            return true;
         }
      }

      return false;
   }

   public StructureStart getStructureStart(int var1, int var2) {
      return new StructureOceanMonument$StartMonument(this.worldObj, this.rand, var1, var2);
   }

   public List getScatteredFeatureSpawnList() {
      return E;
   }

   static {
      I = Arrays.asList(BiomeGenBase.ocean, BiomeGenBase.deepOcean, BiomeGenBase.river, BiomeGenBase.X, BiomeGenBase.frozenRiver);
      E = Lists.newArrayList();
      E.add(new BiomeGenBase$SpawnListEntry(EntityGuardian.class, 1, 2, 4));
   }
}
