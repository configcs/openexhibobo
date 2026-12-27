package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureOceanMonument;

public class ChunkProviderFlat implements IChunkProvider {
   public World worldObj;
   public Random random;
   public final IBlockState[] cachedBlockIDs = new IBlockState[256];
   public final FlatGeneratorInfo flatWorldGenInfo;
   public final List structureGenerators = Lists.newArrayList();
   public final boolean hasDecoration;
   public final boolean hasDungeons;
   public WorldGenLakes waterLakeGenerator;
   public WorldGenLakes lavaLakeGenerator;

   public ChunkProviderFlat(World var1, long var2, boolean var4, String var5) {
      this.worldObj = var1;
      this.random = new Random(var2);
      this.flatWorldGenInfo = FlatGeneratorInfo.createFlatGeneratorFromString(var5);
      if (var4) {
         Map var7 = this.flatWorldGenInfo.getWorldFeatures();
         if (var7.containsKey("village")) {
            Map var8 = (Map)var7.get("village");
            if (!var8.containsKey("size")) {
               var8.put("size", "1");
            }

            this.structureGenerators.add(new MapGenVillage(var8));
         }

         if (var7.containsKey("biome_1")) {
            this.structureGenerators.add(new MapGenScatteredFeature((Map)var7.get("biome_1")));
         }

         if (var7.containsKey("mineshaft")) {
            this.structureGenerators.add(new MapGenMineshaft((Map)var7.get("mineshaft")));
         }

         if (var7.containsKey("stronghold")) {
            this.structureGenerators.add(new MapGenStronghold((Map)var7.get("stronghold")));
         }

         if (var7.containsKey("oceanmonument")) {
            this.structureGenerators.add(new StructureOceanMonument((Map)var7.get("oceanmonument")));
         }
      }

      if (this.flatWorldGenInfo.getWorldFeatures().containsKey("lake")) {
         this.waterLakeGenerator = new WorldGenLakes(Blocks.water);
      }

      if (this.flatWorldGenInfo.getWorldFeatures().containsKey("lava_lake")) {
         this.lavaLakeGenerator = new WorldGenLakes(Blocks.lava);
      }

      this.hasDungeons = this.flatWorldGenInfo.getWorldFeatures().containsKey("dungeon");
      int var14 = 0;
      int var15 = 0;
      boolean var9 = true;

      for(FlatLayerInfo var11 : client.util.DecompilerRuntime.<FlatLayerInfo>asIterable(this.flatWorldGenInfo.getFlatLayers())) {
         for(int var12 = var11.getMinY(); var12 < var11.getMinY() + var11.getLayerCount(); ++var12) {
            IBlockState var13 = var11.getLayerMaterial();
            if (var13.getBlock() != Blocks.air) {
               var9 = false;
               this.cachedBlockIDs[var12] = var13;
            }
         }

         if (var11.getLayerMaterial().getBlock() == Blocks.air) {
            var15 += var11.getLayerCount();
         } else {
            var14 += var11.getLayerCount() + var15;
            var15 = 0;
         }
      }

      var1.v(var14);
      this.hasDecoration = var9 ? false : this.flatWorldGenInfo.getWorldFeatures().containsKey("decoration");
   }

   public Chunk provideChunk(int var1, int var2) {
      ChunkPrimer var4 = new ChunkPrimer();

      for(int var5 = 0; var5 < this.cachedBlockIDs.length; ++var5) {
         IBlockState var6 = this.cachedBlockIDs[var5];
         if (var6 != null) {
            for(int var7 = 0; var7 < 16; ++var7) {
               for(int var8 = 0; var8 < 16; ++var8) {
                  var4.setBlockState(var7, var5, var8, var6);
               }
            }
         }
      }

      for(MapGenBase var11 : client.util.DecompilerRuntime.<MapGenBase>asIterable(this.structureGenerators)) {
         var11.generate(this, this.worldObj, var1, var2, var4);
      }

      Chunk var10 = new Chunk(this.worldObj, var4, var1, var2);
      BiomeGenBase[] var12 = this.worldObj.getWorldChunkManager().loadBlockGeneratorData((BiomeGenBase[])null, var1 * 16, var2 * 16, 16, 16);
      byte[] var13 = var10.getBiomeArray();

      for(int var14 = 0; var14 < var13.length; ++var14) {
         var13[var14] = (byte)var12[var14].biomeID;
      }

      var10.generateSkylightMap();
      return var10;
   }

   public boolean chunkExists(int var1, int var2) {
      return true;
   }

   public void populate(IChunkProvider var1, int var2, int var3) {
      int var5 = var2 * 16;
      int var6 = var3 * 16;
      BlockPos var7 = new BlockPos(var5, 0, var6);
      BiomeGenBase var8 = this.worldObj.getBiomeGenForCoords(new BlockPos(var5 + 16, 0, var6 + 16));
      boolean var9 = false;
      this.random.setSeed(this.worldObj.getTotalWorldTime());
      long var10 = this.random.nextLong() / 2L * 2L + 1L;
      long var12 = this.random.nextLong() / 2L * 2L + 1L;
      this.random.setSeed((long)var2 * var10 + (long)var3 * var12 ^ this.worldObj.getTotalWorldTime());
      ChunkCoordIntPair var14 = new ChunkCoordIntPair(var2, var3);

      for(MapGenStructure var16 : client.util.DecompilerRuntime.<MapGenStructure>asIterable(this.structureGenerators)) {
         boolean var17 = var16.generateStructure(this.worldObj, this.random, var14);
         if (var16 instanceof MapGenVillage) {
            var9 |= var17;
         }
      }

      if (this.waterLakeGenerator != null && !var9 && this.random.nextInt(4) == 0) {
         this.waterLakeGenerator.generate(this.worldObj, this.random, var7.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
      }

      if (this.lavaLakeGenerator != null && !var9 && this.random.nextInt(8) == 0) {
         BlockPos var18 = var7.add(this.random.nextInt(16) + 8, this.random.nextInt(this.random.nextInt(248) + 8), this.random.nextInt(16) + 8);
         if (var18.getY() < this.worldObj.a() || this.random.nextInt(10) == 0) {
            this.lavaLakeGenerator.generate(this.worldObj, this.random, var18);
         }
      }

      if (this.hasDungeons) {
         for(int var19 = 0; var19 < 8; ++var19) {
            (new WorldGenDungeons()).generate(this.worldObj, this.random, var7.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
         }
      }

      if (this.hasDecoration) {
         var8.decorate(this.worldObj, this.random, var7);
      }

   }

   public boolean populateChunk(IChunkProvider var1, Chunk var2, int var3, int var4) {
      return false;
   }

   public boolean saveChunks(boolean var1, IProgressUpdate var2) {
      return true;
   }

   public void saveExtraData() {
   }

   public boolean unloadQueuedChunks() {
      return false;
   }

   public boolean canSave() {
      return true;
   }

   public String makeString() {
      return "FlatLevelSource";
   }

   public List getPossibleCreatures(EnumCreatureType var1, BlockPos var2) {
      BiomeGenBase var3 = this.worldObj.getBiomeGenForCoords(var2);
      return var3.getSpawnableList(var1);
   }

   public BlockPos getStrongholdGen(World var1, String var2, BlockPos var3) {
      if ("Stronghold".equals(var2)) {
         for(MapGenStructure var6 : client.util.DecompilerRuntime.<MapGenStructure>asIterable(this.structureGenerators)) {
            if (var6 instanceof MapGenStronghold) {
               return var6.getClosestStrongholdPos(var1, var3);
            }
         }
      }

      return null;
   }

   public int getLoadedChunkCount() {
      return 0;
   }

   public void recreateStructures(Chunk var1, int var2, int var3) {
      for(MapGenStructure var6 : client.util.DecompilerRuntime.<MapGenStructure>asIterable(this.structureGenerators)) {
         var6.generate(this, this.worldObj, var2, var3, (ChunkPrimer)null);
      }

   }

   public Chunk provideChunk(BlockPos var1) {
      return this.provideChunk(var1.getX() >> 4, var1.getZ() >> 4);
   }
}
