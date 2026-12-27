package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkProviderServer implements IChunkProvider {
   public static final Logger logger = LogManager.getLogger();
   public Set droppedChunksSet = Collections.newSetFromMap(new ConcurrentHashMap());
   public Chunk dummyChunk;
   public IChunkProvider serverChunkGenerator;
   public IChunkLoader chunkLoader;
   public boolean chunkLoadOverride = true;
   public LongHashMap id2ChunkMap = new LongHashMap();
   public List loadedChunks = Lists.newArrayList();
   public WorldServer worldObj;

   public ChunkProviderServer(WorldServer var1, IChunkLoader var2, IChunkProvider var3) {
      this.dummyChunk = new EmptyChunk(var1, 0, 0);
      this.worldObj = var1;
      this.chunkLoader = var2;
      this.serverChunkGenerator = var3;
   }

   public boolean chunkExists(int var1, int var2) {
      return this.id2ChunkMap.containsItem(ChunkCoordIntPair.chunkXZ2Int(var1, var2));
   }

   public List O() {
      return this.loadedChunks;
   }

   public void dropChunk(int var1, int var2) {
      if (this.worldObj.provider.J()) {
         if (!this.worldObj.isSpawnChunk(var1, var2)) {
            this.droppedChunksSet.add(ChunkCoordIntPair.chunkXZ2Int(var1, var2));
         }
      } else {
         this.droppedChunksSet.add(ChunkCoordIntPair.chunkXZ2Int(var1, var2));
      }

   }

   public void unloadAllChunks() {
      for(Chunk var3 : client.util.DecompilerRuntime.<Chunk>asIterable(this.loadedChunks)) {
         this.dropChunk(var3.xPosition, var3.zPosition);
      }

   }

   public Chunk originalLoadChunk(int var1, int var2) {
      long var4 = ChunkCoordIntPair.chunkXZ2Int(var1, var2);
      this.droppedChunksSet.remove(var4);
      Chunk var6 = (Chunk)this.id2ChunkMap.getValueByKey(var4);
      if (var6 == null) {
         var6 = this.loadChunkFromFile(var1, var2);
         if (var6 == null) {
            if (this.serverChunkGenerator == null) {
               var6 = this.dummyChunk;
            } else {
               try {
                  var6 = this.serverChunkGenerator.provideChunk(var1, var2);
               } catch (Throwable var10) {
                  CrashReport var8 = CrashReport.makeCrashReport(var10, "Exception generating new chunk");
                  CrashReportCategory var9 = var8.makeCategory("Chunk to be generated");
                  var9.addCrashSection("Location", String.format("%d,%d", var1, var2));
                  var9.addCrashSection("Position hash", var4);
                  var9.addCrashSection("Generator", this.serverChunkGenerator.makeString());
                  throw new ReportedException(var8);
               }
            }
         }

         this.id2ChunkMap.add(var4, var6);
         this.loadedChunks.add(var6);
         var6.onChunkLoad();
         var6.populateChunk(this, this, var1, var2);
      }

      return var6;
   }

   public Chunk provideChunk(int var1, int var2) {
      Chunk var3 = (Chunk)this.id2ChunkMap.getValueByKey(ChunkCoordIntPair.chunkXZ2Int(var1, var2));
      return var3 == null ? (!this.worldObj.isFindingSpawnPoint() && !this.chunkLoadOverride ? this.dummyChunk : this.originalLoadChunk(var1, var2)) : var3;
   }

   public Chunk loadChunkFromFile(int var1, int var2) {
      if (this.chunkLoader == null) {
         return null;
      } else {
         try {
            Chunk var3 = this.chunkLoader.loadChunk(this.worldObj, var1, var2);
            if (var3 != null) {
               var3.setLastSaveTime(this.worldObj.j());
               if (this.serverChunkGenerator != null) {
                  this.serverChunkGenerator.recreateStructures(var3, var1, var2);
               }
            }

            return var3;
         } catch (Exception var4) {
            logger.error("Couldn't load chunk", var4);
            return null;
         }
      }
   }

   public void saveChunkExtraData(Chunk var1) {
      if (this.chunkLoader != null) {
         try {
            this.chunkLoader.saveExtraChunkData(this.worldObj, var1);
         } catch (Exception var3) {
            logger.error("Couldn't save entities", var3);
         }
      }

   }

   public void saveChunkData(Chunk var1) {
      if (this.chunkLoader != null) {
         try {
            var1.setLastSaveTime(this.worldObj.j());
            this.chunkLoader.saveChunk(this.worldObj, var1);
         } catch (IOException var3) {
            logger.error("Couldn't save chunk", var3);
         } catch (MinecraftException var4) {
            logger.error("Couldn't save chunk; already in use by another instance of Minecraft?", var4);
         }
      }

   }

   public void populate(IChunkProvider var1, int var2, int var3) {
      Chunk var4 = this.provideChunk(var2, var3);
      if (!var4.isTerrainPopulated()) {
         var4.r();
         if (this.serverChunkGenerator != null) {
            this.serverChunkGenerator.populate(var1, var2, var3);
            var4.setChunkModified();
         }
      }

   }

   public boolean populateChunk(IChunkProvider var1, Chunk var2, int var3, int var4) {
      if (this.serverChunkGenerator != null && this.serverChunkGenerator.populateChunk(var1, var2, var3, var4)) {
         Chunk var5 = this.provideChunk(var3, var4);
         var5.setChunkModified();
         return true;
      } else {
         return false;
      }
   }

   public boolean saveChunks(boolean var1, IProgressUpdate var2) {
      int var4 = 0;
      ArrayList var5 = Lists.newArrayList(this.loadedChunks);

      for(int var6 = 0; var6 < var5.size(); ++var6) {
         Chunk var7 = (Chunk)var5.get(var6);
         if (var1) {
            this.saveChunkExtraData(var7);
         }

         if (var7.needsSaving(var1)) {
            this.saveChunkData(var7);
            var7.setModified(false);
            ++var4;
            if (var4 == 24 && !var1) {
               return false;
            }
         }
      }

      return true;
   }

   public void saveExtraData() {
      if (this.chunkLoader != null) {
         this.chunkLoader.saveExtraData();
      }

   }

   public boolean unloadQueuedChunks() {
      if (!this.worldObj.disableLevelSaving) {
         for(int var2 = 0; var2 < 100; ++var2) {
            if (!this.droppedChunksSet.isEmpty()) {
               Long var3 = (Long)this.droppedChunksSet.iterator().next();
               Chunk var4 = (Chunk)this.id2ChunkMap.getValueByKey(var3);
               if (var4 != null) {
                  var4.onChunkUnload();
                  this.saveChunkData(var4);
                  this.saveChunkExtraData(var4);
                  this.id2ChunkMap.remove(var3);
                  this.loadedChunks.remove(var4);
               }

               this.droppedChunksSet.remove(var3);
            }
         }

         if (this.chunkLoader != null) {
            this.chunkLoader.chunkTick();
         }
      }

      return this.serverChunkGenerator.unloadQueuedChunks();
   }

   public boolean canSave() {
      return !this.worldObj.disableLevelSaving;
   }

   public String makeString() {
      return "ServerChunkCache: " + this.id2ChunkMap.getNumHashElements() + " Drop: " + this.droppedChunksSet.size();
   }

   public List getPossibleCreatures(EnumCreatureType var1, BlockPos var2) {
      return this.serverChunkGenerator.getPossibleCreatures(var1, var2);
   }

   public BlockPos getStrongholdGen(World var1, String var2, BlockPos var3) {
      return this.serverChunkGenerator.getStrongholdGen(var1, var2, var3);
   }

   public int getLoadedChunkCount() {
      return this.id2ChunkMap.getNumHashElements();
   }

   public void recreateStructures(Chunk var1, int var2, int var3) {
   }

   public Chunk provideChunk(BlockPos var1) {
      return this.provideChunk(var1.getX() >> 4, var1.getZ() >> 4);
   }
}
