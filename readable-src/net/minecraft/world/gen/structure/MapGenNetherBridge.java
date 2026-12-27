package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.world.biome.BiomeGenBase$SpawnListEntry;

public class MapGenNetherBridge extends MapGenStructure {
   public List spawnList = Lists.newArrayList();
   public static final String b = "Fortress";

   public MapGenNetherBridge() {
      this.spawnList.add(new BiomeGenBase$SpawnListEntry(EntityBlaze.class, 10, 2, 3));
      this.spawnList.add(new BiomeGenBase$SpawnListEntry(EntityPigZombie.class, 5, 4, 4));
      this.spawnList.add(new BiomeGenBase$SpawnListEntry(EntitySkeleton.class, 10, 4, 4));
      this.spawnList.add(new BiomeGenBase$SpawnListEntry(EntityMagmaCube.class, 3, 4, 4));
   }

   public String getStructureName() {
      return "Fortress";
   }

   public List getSpawnList() {
      return this.spawnList;
   }

   public boolean canSpawnStructureAtCoords(int var1, int var2) {
      int var3 = var1 >> 4;
      int var4 = var2 >> 4;
      this.rand.setSeed((long)(var3 ^ var4 << 4) ^ this.worldObj.getTotalWorldTime());
      this.rand.nextInt();
      return this.rand.nextInt(3) != 0 ? false : (var1 != (var3 << 4) + 4 + this.rand.nextInt(8) ? false : var2 == (var4 << 4) + 4 + this.rand.nextInt(8));
   }

   public StructureStart getStructureStart(int var1, int var2) {
      return new MapGenNetherBridge$Start(this.worldObj, this.rand, var1, var2);
   }
}
