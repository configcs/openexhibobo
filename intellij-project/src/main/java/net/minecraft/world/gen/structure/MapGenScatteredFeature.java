package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase$SpawnListEntry;

public class MapGenScatteredFeature extends MapGenStructure {
   public static final List biomelist;
   public List scatteredFeatureSpawnList;
   public int maxDistanceBetweenScatteredFeatures;
   public int minDistanceBetweenScatteredFeatures;

   public MapGenScatteredFeature() {
      this.scatteredFeatureSpawnList = Lists.newArrayList();
      this.maxDistanceBetweenScatteredFeatures = 32;
      this.minDistanceBetweenScatteredFeatures = 8;
      this.scatteredFeatureSpawnList.add(new BiomeGenBase$SpawnListEntry(EntityWitch.class, 1, 1, 1));
   }

   public MapGenScatteredFeature(Map var1) {
      this();

      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var1.entrySet())) {
         if (((String)var4.getKey()).equals("distance")) {
            this.maxDistanceBetweenScatteredFeatures = MathHelper.parseIntWithDefaultAndMax((String)var4.getValue(), this.maxDistanceBetweenScatteredFeatures, this.minDistanceBetweenScatteredFeatures + 1);
         }
      }

   }

   public String getStructureName() {
      return "Temple";
   }

   public boolean canSpawnStructureAtCoords(int var1, int var2) {
      int var4 = var1;
      int var5 = var2;
      if (var1 < 0) {
         var1 -= this.maxDistanceBetweenScatteredFeatures - 1;
      }

      if (var2 < 0) {
         var2 -= this.maxDistanceBetweenScatteredFeatures - 1;
      }

      int var6 = var1 / this.maxDistanceBetweenScatteredFeatures;
      int var7 = var2 / this.maxDistanceBetweenScatteredFeatures;
      Random var8 = this.worldObj.setRandomSeed(var6, var7, 14357617);
      var6 *= this.maxDistanceBetweenScatteredFeatures;
      var7 *= this.maxDistanceBetweenScatteredFeatures;
      var6 += var8.nextInt(this.maxDistanceBetweenScatteredFeatures - this.minDistanceBetweenScatteredFeatures);
      var7 += var8.nextInt(this.maxDistanceBetweenScatteredFeatures - this.minDistanceBetweenScatteredFeatures);
      if (var4 == var6 && var5 == var7) {
         BiomeGenBase var9 = this.worldObj.getWorldChunkManager().getBiomeGenerator(new BlockPos(var4 * 16 + 8, 0, var5 * 16 + 8));
         if (var9 == null) {
            return false;
         }

         for(BiomeGenBase var11 : client.util.DecompilerRuntime.<BiomeGenBase>asIterable(biomelist)) {
            if (var9 == var11) {
               return true;
            }
         }
      }

      return false;
   }

   public StructureStart getStructureStart(int var1, int var2) {
      return new MapGenScatteredFeature$Start(this.worldObj, this.rand, var1, var2);
   }

   public boolean o(BlockPos var1) {
      StructureStart var2 = this.f(var1);
      if (var2 != null && var2 instanceof MapGenScatteredFeature$Start && !var2.components.isEmpty()) {
         StructureComponent var3 = (StructureComponent)var2.components.getFirst();
         return var3 instanceof ComponentScatteredFeaturePieces$SwampHut;
      } else {
         return false;
      }
   }

   public List getScatteredFeatureSpawnList() {
      return this.scatteredFeatureSpawnList;
   }

   static {
      biomelist = Arrays.asList(BiomeGenBase.desert, BiomeGenBase.desertHills, BiomeGenBase.jungle, BiomeGenBase.jungleHills, BiomeGenBase.swampland);
   }
}
