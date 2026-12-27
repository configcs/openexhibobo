package net.minecraft.world.chunk.storage;

import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.storage.IThreadedFileIO;
import net.minecraft.world.storage.ThreadedFileIOBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkLoader implements IChunkLoader, IThreadedFileIO {
   public static final Logger logger = LogManager.getLogger();
   public Map chunksToRemove = new ConcurrentHashMap();
   public Set pendingAnvilChunksCoordinates = Collections.newSetFromMap(new ConcurrentHashMap());
   public final File chunkSaveLocation;
   public boolean q = false;

   public AnvilChunkLoader(File var1) {
      this.chunkSaveLocation = var1;
   }

   public Chunk loadChunk(World var1, int var2, int var3) throws IOException {
      ChunkCoordIntPair var4 = new ChunkCoordIntPair(var2, var3);
      NBTTagCompound var5 = (NBTTagCompound)this.chunksToRemove.get(var4);
      if (var5 == null) {
         DataInputStream var6 = RegionFileCache.getChunkInputStream(this.chunkSaveLocation, var2, var3);
         if (var6 == null) {
            return null;
         }

         var5 = CompressedStreamTools.read(var6);
      }

      return this.S(var1, var2, var3, var5);
   }

   public Chunk S(World var1, int var2, int var3, NBTTagCompound var4) {
      if (!var4.hasKey("Level", 10)) {
         logger.error("Chunk file at " + var2 + "," + var3 + " is missing level data, skipping");
         return null;
      } else {
         NBTTagCompound var5 = var4.getCompoundTag("Level");
         if (!var5.hasKey("Sections", 9)) {
            logger.error("Chunk file at " + var2 + "," + var3 + " is missing block data, skipping");
            return null;
         } else {
            Chunk var6 = this.readChunkFromNBT(var1, var5);
            if (!var6.isAtLocation(var2, var3)) {
               int var7 = var6.zPosition;
               int var8 = var6.xPosition;
               logger.error("Chunk file at " + var2 + "," + var3 + " is in the wrong location; relocating. (Expected " + var2 + ", " + var3 + ", got " + var8 + ", " + var7 + ")");
               var5.setInteger("xPos", var2);
               var5.setInteger("zPos", var3);
               var6 = this.readChunkFromNBT(var1, var5);
            }

            return var6;
         }
      }
   }

   public void saveChunk(World var1, Chunk var2) throws MinecraftException, IOException {
      var1.checkSessionLock();

      try {
         NBTTagCompound var3 = new NBTTagCompound();
         NBTTagCompound var4 = new NBTTagCompound();
         var3.setTag("Level", var4);
         this.writeChunkToNBT(var2, var1, var4);
         this.addChunkToPending(var2.getChunkCoordIntPair(), var3);
      } catch (Exception var5) {
         logger.error("Failed to save chunk", var5);
      }

   }

   public void addChunkToPending(ChunkCoordIntPair var1, NBTTagCompound var2) {
      if (!this.pendingAnvilChunksCoordinates.contains(var1)) {
         this.chunksToRemove.put(var1, var2);
      }

      ThreadedFileIOBase.getThreadedIOInstance().queueIO(this);
   }

   public boolean writeNextIO() {
      if (this.chunksToRemove.isEmpty()) {
         if (this.q) {
            logger.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", new Object[]{this.chunkSaveLocation.getName()});
         }

         return false;
      } else {
         ChunkCoordIntPair var1 = (ChunkCoordIntPair)this.chunksToRemove.keySet().iterator().next();

         boolean var2;
         try {
            this.pendingAnvilChunksCoordinates.add(var1);
            NBTTagCompound var3 = (NBTTagCompound)this.chunksToRemove.remove(var1);
            if (var3 != null) {
               try {
                  this.Z(var1, var3);
               } catch (Exception var8) {
                  logger.error("Failed to save chunk", var8);
               }
            }

            var2 = true;
         } finally {
            this.pendingAnvilChunksCoordinates.remove(var1);
         }

         return var2;
      }
   }

   public void Z(ChunkCoordIntPair var1, NBTTagCompound var2) throws IOException {
      DataOutputStream var3 = RegionFileCache.getChunkOutputStream(this.chunkSaveLocation, var1.chunkXPos, var1.chunkZPos);
      CompressedStreamTools.write(var2, (DataOutput)var3);
      var3.close();
   }

   public void saveExtraChunkData(World var1, Chunk var2) throws IOException {
   }

   public void chunkTick() {
   }

   public void saveExtraData() {
      try {
         this.q = true;

         while(true) {
            if (this.writeNextIO()) {
            }
         }
      } finally {
         this.q = false;
      }
   }

   public void writeChunkToNBT(Chunk var1, World var2, NBTTagCompound var3) {
      var3.setByte("V", (byte)1);
      var3.setInteger("xPos", var1.xPosition);
      var3.setInteger("zPos", var1.zPosition);
      var3.setLong("LastUpdate", var2.j());
      var3.setIntArray("HeightMap", var1.getHeightMap());
      var3.setBoolean("TerrainPopulated", var1.isTerrainPopulated());
      var3.setBoolean("LightPopulated", var1.isLightPopulated());
      var3.setLong("InhabitedTime", var1.getInhabitedTime());
      ExtendedBlockStorage[] var5 = var1.getBlockStorageArray();
      NBTTagList var6 = new NBTTagList();
      boolean var7 = !var2.provider.T();

      for(ExtendedBlockStorage var11 : var5) {
         if (var11 != null) {
            NBTTagCompound var12 = new NBTTagCompound();
            var12.setByte("Y", (byte)(var11.getYLocation() >> 4 & 255));
            byte[] var13 = new byte[var11.getData().length];
            NibbleArray var14 = new NibbleArray();
            NibbleArray var15 = null;

            for(int var16 = 0; var16 < var11.getData().length; ++var16) {
               char var17 = var11.getData()[var16];
               int var18 = var16 & 15;
               int var19 = var16 >> 8 & 15;
               int var20 = var16 >> 4 & 15;
               if (var17 >> 12 != 0) {
                  if (var15 == null) {
                     var15 = new NibbleArray();
                  }

                  var15.set(var18, var19, var20, var17 >> 12);
               }

               var13[var16] = (byte)(var17 >> 4 & 255);
               var14.set(var18, var19, var20, var17 & 15);
            }

            var12.setByteArray("Blocks", var13);
            var12.setByteArray("Data", var14.getData());
            if (var15 != null) {
               var12.setByteArray("Add", var15.getData());
            }

            var12.setByteArray("BlockLight", var11.p().getData());
            if (var7) {
               var12.setByteArray("SkyLight", var11.a().getData());
            } else {
               var12.setByteArray("SkyLight", new byte[var11.p().getData().length]);
            }

            var6.appendTag(var12);
         }
      }

      var3.setTag("Sections", var6);
      var3.setByteArray("Biomes", var1.getBiomeArray());
      var1.setHasEntities(false);
      NBTTagList var21 = new NBTTagList();

      for(int var22 = 0; var22 < var1.getEntityLists().length; ++var22) {
         for(Entity var27 : client.util.DecompilerRuntime.<Entity>asIterable(var1.getEntityLists()[var22])) {
            NBTTagCompound var30 = new NBTTagCompound();
            if (var27.writeToNBTOptional(var30)) {
               var1.setHasEntities(true);
               var21.appendTag(var30);
            }
         }
      }

      var3.setTag("Entities", var21);
      NBTTagList var23 = new NBTTagList();

      for(TileEntity var28 : client.util.DecompilerRuntime.<TileEntity>asIterable(var1.getTileEntityMap().values())) {
         NBTTagCompound var31 = new NBTTagCompound();
         var28.writeToNBT(var31);
         var23.appendTag(var31);
      }

      var3.setTag("TileEntities", var23);
      List var26 = var2.getPendingBlockUpdates(var1, false);
      if (var26 != null) {
         long var29 = var2.j();
         NBTTagList var32 = new NBTTagList();

         for(NextTickListEntry var34 : client.util.DecompilerRuntime.<NextTickListEntry>asIterable(var26)) {
            NBTTagCompound var35 = new NBTTagCompound();
            ResourceLocation var36 = (ResourceLocation)Block.blockRegistry.getNameForObject(var34.getBlock());
            var35.setString("i", var36 == null ? "" : var36.toString());
            var35.setInteger("x", var34.position.getX());
            var35.setInteger("y", var34.position.getY());
            var35.setInteger("z", var34.position.getZ());
            var35.setInteger("t", (int)(var34.scheduledTime - var29));
            var35.setInteger("p", var34.priority);
            var32.appendTag(var35);
         }

         var3.setTag("TileTicks", var32);
      }

   }

   public Chunk readChunkFromNBT(World var1, NBTTagCompound var2) {
      int var4 = var2.getInteger("xPos");
      int var5 = var2.getInteger("zPos");
      Chunk var6 = new Chunk(var1, var4, var5);
      var6.setHeightMap(var2.getIntArray("HeightMap"));
      var6.setTerrainPopulated(var2.getBoolean("TerrainPopulated"));
      var6.setLightPopulated(var2.getBoolean("LightPopulated"));
      var6.setInhabitedTime(var2.getLong("InhabitedTime"));
      NBTTagList var7 = var2.getTagList("Sections", 10);
      byte var8 = 16;
      ExtendedBlockStorage[] var9 = new ExtendedBlockStorage[var8];
      boolean var10 = !var1.provider.T();

      for(int var11 = 0; var11 < var7.tagCount(); ++var11) {
         NBTTagCompound var12 = var7.getCompoundTagAt(var11);
         byte var13 = var12.getByte("Y");
         ExtendedBlockStorage var14 = new ExtendedBlockStorage(var13 << 4, var10);
         byte[] var15 = var12.getByteArray("Blocks");
         NibbleArray var16 = new NibbleArray(var12.getByteArray("Data"));
         NibbleArray var17 = var12.hasKey("Add", 7) ? new NibbleArray(var12.getByteArray("Add")) : null;
         char[] var18 = new char[var15.length];

         for(int var19 = 0; var19 < var18.length; ++var19) {
            int var20 = var19 & 15;
            int var21 = var19 >> 8 & 15;
            int var22 = var19 >> 4 & 15;
            int var23 = var17 != null ? var17.get(var20, var21, var22) : 0;
            var18[var19] = (char)(var23 << 12 | (var15[var19] & 255) << 4 | var16.get(var20, var21, var22));
         }

         var14.setData(var18);
         var14.A(new NibbleArray(var12.getByteArray("BlockLight")));
         if (var10) {
            var14.H(new NibbleArray(var12.getByteArray("SkyLight")));
         }

         var14.removeInvalidBlocks();
         var9[var13] = var14;
      }

      var6.setStorageArrays(var9);
      if (var2.hasKey("Biomes", 7)) {
         var6.setBiomeArray(var2.getByteArray("Biomes"));
      }

      NBTTagList var24 = var2.getTagList("Entities", 10);
      if (var24 != null) {
         for(int var25 = 0; var25 < var24.tagCount(); ++var25) {
            NBTTagCompound var27 = var24.getCompoundTagAt(var25);
            Entity var30 = EntityList.createEntityFromNBT(var27, var1);
            var6.setHasEntities(true);
            if (var30 != null) {
               var6.addEntity(var30);
               Entity var33 = var30;

               for(NBTTagCompound var36 = var27; var36.hasKey("Riding", 10); var36 = var36.getCompoundTag("Riding")) {
                  Entity var38 = EntityList.createEntityFromNBT(var36.getCompoundTag("Riding"), var1);
                  if (var38 != null) {
                     var6.addEntity(var38);
                     var33.mountEntity(var38);
                  }

                  var33 = var38;
               }
            }
         }
      }

      NBTTagList var26 = var2.getTagList("TileEntities", 10);
      if (var26 != null) {
         for(int var28 = 0; var28 < var26.tagCount(); ++var28) {
            NBTTagCompound var31 = var26.getCompoundTagAt(var28);
            TileEntity var34 = TileEntity.createAndLoadEntity(var31);
            if (var34 != null) {
               var6.addTileEntity(var34);
            }
         }
      }

      if (var2.hasKey("TileTicks", 9)) {
         NBTTagList var29 = var2.getTagList("TileTicks", 10);
         if (var29 != null) {
            for(int var32 = 0; var32 < var29.tagCount(); ++var32) {
               NBTTagCompound var35 = var29.getCompoundTagAt(var32);
               Block var37;
               if (var35.hasKey("i", 8)) {
                  var37 = Block.getBlockFromName(var35.getString("i"));
               } else {
                  var37 = Block.getBlockById(var35.getInteger("i"));
               }

               var1.scheduleBlockUpdate(new BlockPos(var35.getInteger("x"), var35.getInteger("y"), var35.getInteger("z")), var37, var35.getInteger("t"), var35.getInteger("p"));
            }
         }
      }

      return var6;
   }
}
