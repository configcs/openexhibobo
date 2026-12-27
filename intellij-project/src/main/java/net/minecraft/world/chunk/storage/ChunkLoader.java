package net.minecraft.world.chunk.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.NibbleArray;

public class ChunkLoader {
   public static ChunkLoader$AnvilConverterData load(NBTTagCompound var0) {
      int var1 = var0.getInteger("xPos");
      int var2 = var0.getInteger("zPos");
      ChunkLoader$AnvilConverterData var3 = new ChunkLoader$AnvilConverterData(var1, var2);
      var3.blocks = var0.getByteArray("Blocks");
      var3.data = new NibbleArrayReader(var0.getByteArray("Data"), 7);
      var3.skyLight = new NibbleArrayReader(var0.getByteArray("SkyLight"), 7);
      var3.blockLight = new NibbleArrayReader(var0.getByteArray("BlockLight"), 7);
      var3.heightmap = var0.getByteArray("HeightMap");
      var3.terrainPopulated = var0.getBoolean("TerrainPopulated");
      var3.entities = var0.getTagList("Entities", 10);
      var3.tileEntities = var0.getTagList("TileEntities", 10);
      var3.tileTicks = var0.getTagList("TileTicks", 10);

      try {
         var3.lastUpdated = var0.getLong("LastUpdate");
      } catch (ClassCastException var5) {
         var3.lastUpdated = (long)var0.getInteger("LastUpdate");
      }

      return var3;
   }

   public static void convertToAnvilFormat(ChunkLoader$AnvilConverterData var0, NBTTagCompound var1, WorldChunkManager var2) {
      var1.setInteger("xPos", var0.x);
      var1.setInteger("zPos", var0.z);
      var1.setLong("LastUpdate", var0.lastUpdated);
      int[] var4 = new int[var0.heightmap.length];

      for(int var5 = 0; var5 < var0.heightmap.length; ++var5) {
         var4[var5] = var0.heightmap[var5];
      }

      var1.setIntArray("HeightMap", var4);
      var1.setBoolean("TerrainPopulated", var0.terrainPopulated);
      NBTTagList var17 = new NBTTagList();

      for(int var6 = 0; var6 < 8; ++var6) {
         boolean var7 = true;

         for(int var8 = 0; var8 < 16 && var7; ++var8) {
            for(int var9 = 0; var9 < 16 && var7; ++var9) {
               for(int var10 = 0; var10 < 16; ++var10) {
                  int var11 = var8 << 11 | var10 << 7 | var9 + (var6 << 4);
                  byte var12 = var0.blocks[var11];
                  if (var12 != 0) {
                     var7 = false;
                     break;
                  }
               }
            }
         }

         if (!var7) {
            byte[] var20 = new byte[4096];
            NibbleArray var22 = new NibbleArray();
            NibbleArray var24 = new NibbleArray();
            NibbleArray var25 = new NibbleArray();

            for(int var26 = 0; var26 < 16; ++var26) {
               for(int var13 = 0; var13 < 16; ++var13) {
                  for(int var14 = 0; var14 < 16; ++var14) {
                     int var15 = var26 << 11 | var14 << 7 | var13 + (var6 << 4);
                     byte var16 = var0.blocks[var15];
                     var20[var13 << 8 | var14 << 4 | var26] = (byte)(var16 & 255);
                     var22.set(var26, var13, var14, var0.data.get(var26, var13 + (var6 << 4), var14));
                     var24.set(var26, var13, var14, var0.skyLight.get(var26, var13 + (var6 << 4), var14));
                     var25.set(var26, var13, var14, var0.blockLight.get(var26, var13 + (var6 << 4), var14));
                  }
               }
            }

            NBTTagCompound var27 = new NBTTagCompound();
            var27.setByte("Y", (byte)(var6 & 255));
            var27.setByteArray("Blocks", var20);
            var27.setByteArray("Data", var22.getData());
            var27.setByteArray("SkyLight", var24.getData());
            var27.setByteArray("BlockLight", var25.getData());
            var17.appendTag(var27);
         }
      }

      var1.setTag("Sections", var17);
      byte[] var18 = new byte[256];
      BlockPos$MutableBlockPos var19 = new BlockPos$MutableBlockPos();

      for(int var21 = 0; var21 < 16; ++var21) {
         for(int var23 = 0; var23 < 16; ++var23) {
            var19.set(var0.x << 4 | var21, 0, var0.z << 4 | var23);
            var18[var23 << 4 | var21] = (byte)(var2.getBiomeGenerator(var19, BiomeGenBase.u).biomeID & 255);
         }
      }

      var1.setByteArray("Biomes", var18);
      var1.setTag("Entities", var0.entities);
      var1.setTag("TileEntities", var0.tileEntities);
      if (var0.tileTicks != null) {
         var1.setTag("TileTicks", var0.tileTicks);
      }

   }
}
