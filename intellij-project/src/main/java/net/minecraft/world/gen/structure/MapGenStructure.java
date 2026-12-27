package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;

public abstract class MapGenStructure extends MapGenBase {
   public MapGenStructureData structureData;
   public Map structureMap = Maps.newHashMap();

   public abstract String getStructureName();

   public final void recursiveGenerate(World var1, int var2, int var3, int var4, int var5, ChunkPrimer var6) {
      this.initializeStructureData(var1);
      if (!this.structureMap.containsKey(ChunkCoordIntPair.chunkXZ2Int(var2, var3))) {
         this.rand.nextInt();

         try {
            if (this.canSpawnStructureAtCoords(var2, var3)) {
               StructureStart var7 = this.getStructureStart(var2, var3);
               this.structureMap.put(ChunkCoordIntPair.chunkXZ2Int(var2, var3), var7);
               this.setStructureStart(var2, var3, var7);
            }
         } catch (Throwable var10) {
            CrashReport var8 = CrashReport.makeCrashReport(var10, "Exception preparing structure feature");
            CrashReportCategory var9 = var8.makeCategory("Feature being prepared");
            var9.addCrashSectionCallable("Is feature chunk", new MapGenStructure$1(this, var2, var3));
            var9.addCrashSection("Chunk location", String.format("%d,%d", var2, var3));
            var9.addCrashSectionCallable("Chunk pos hash", new MapGenStructure$2(this, var2, var3));
            var9.addCrashSectionCallable("Structure type", new MapGenStructure$3(this));
            throw new ReportedException(var8);
         }
      }

   }

   public boolean generateStructure(World var1, Random var2, ChunkCoordIntPair var3) {
      this.initializeStructureData(var1);
      int var5 = (var3.chunkXPos << 4) + 8;
      int var6 = (var3.chunkZPos << 4) + 8;
      boolean var7 = false;

      for(StructureStart var9 : client.util.DecompilerRuntime.<StructureStart>asIterable(this.structureMap.values())) {
         if (var9.isSizeableStructure() && var9.J(var3) && var9.getBoundingBox().intersectsWith(var5, var6, var5 + 15, var6 + 15)) {
            var9.generateStructure(var1, var2, new StructureBoundingBox(var5, var6, var5 + 15, var6 + 15));
            var9.k(var3);
            var7 = true;
            this.setStructureStart(var9.getChunkPosX(), var9.getChunkPosZ(), var9);
         }
      }

      return var7;
   }

   public boolean u(BlockPos var1) {
      this.initializeStructureData(this.worldObj);
      return this.f(var1) != null;
   }

   public StructureStart f(BlockPos var1) {
      for(StructureStart var4 : client.util.DecompilerRuntime.<StructureStart>asIterable(this.structureMap.values())) {
         if (var4.isSizeableStructure() && var4.getBoundingBox().isVecInside(var1)) {
            for(StructureComponent var6 : client.util.DecompilerRuntime.<StructureComponent>asIterable(var4.getComponents())) {
               if (var6.getBoundingBox().isVecInside(var1)) {
                  return var4;
               }
            }
         }
      }

      return null;
   }

   public boolean isPositionInStructure(World var1, BlockPos var2) {
      this.initializeStructureData(var1);

      for(StructureStart var5 : client.util.DecompilerRuntime.<StructureStart>asIterable(this.structureMap.values())) {
         if (var5.isSizeableStructure() && var5.getBoundingBox().isVecInside(var2)) {
            return true;
         }
      }

      return false;
   }

   public BlockPos getClosestStrongholdPos(World var1, BlockPos var2) {
      this.worldObj = var1;
      this.initializeStructureData(var1);
      this.rand.setSeed(var1.getTotalWorldTime());
      long var4 = this.rand.nextLong();
      long var6 = this.rand.nextLong();
      long var8 = (long)(var2.getX() >> 4) * var4;
      long var10 = (long)(var2.getZ() >> 4) * var6;
      this.rand.setSeed(var8 ^ var10 ^ var1.getTotalWorldTime());
      this.recursiveGenerate(var1, var2.getX() >> 4, var2.getZ() >> 4, 0, 0, (ChunkPrimer)null);
      double var12 = Double.MAX_VALUE;
      BlockPos var14 = null;

      for(StructureStart var16 : client.util.DecompilerRuntime.<StructureStart>asIterable(this.structureMap.values())) {
         if (var16.isSizeableStructure()) {
            StructureComponent var17 = (StructureComponent)var16.getComponents().get(0);
            BlockPos var18 = var17.getBoundingBoxCenter();
            double var19 = var18.distanceSq(var2);
            if (var19 < var12) {
               var12 = var19;
               var14 = var18;
            }
         }
      }

      if (var14 != null) {
         return var14;
      } else {
         List var21 = this.getCoordList();
         if (var21 != null) {
            BlockPos var22 = null;

            for(BlockPos var24 : client.util.DecompilerRuntime.<BlockPos>asIterable(var21)) {
               double var25 = var24.distanceSq(var2);
               if (var25 < var12) {
                  var12 = var25;
                  var22 = var24;
               }
            }

            return var22;
         } else {
            return null;
         }
      }
   }

   public List getCoordList() {
      return null;
   }

   public void initializeStructureData(World var1) {
      if (this.structureData == null) {
         this.structureData = (MapGenStructureData)var1.loadItemData(MapGenStructureData.class, this.getStructureName());
         if (this.structureData == null) {
            this.structureData = new MapGenStructureData(this.getStructureName());
            var1.setItemData(this.getStructureName(), this.structureData);
         } else {
            NBTTagCompound var3 = this.structureData.getTagCompound();

            for(String var5 : client.util.DecompilerRuntime.<String>asIterable(var3.getKeySet())) {
               NBTBase var6 = var3.getTag(var5);
               if (var6.getId() == 10) {
                  NBTTagCompound var7 = (NBTTagCompound)var6;
                  if (var7.hasKey("ChunkX") && var7.hasKey("ChunkZ")) {
                     int var8 = var7.getInteger("ChunkX");
                     int var9 = var7.getInteger("ChunkZ");
                     StructureStart var10 = MapGenStructureIO.getStructureStart(var7, var1);
                     if (var10 != null) {
                        this.structureMap.put(ChunkCoordIntPair.chunkXZ2Int(var8, var9), var10);
                     }
                  }
               }
            }
         }
      }

   }

   public void setStructureStart(int var1, int var2, StructureStart var3) {
      this.structureData.writeInstance(var3.writeStructureComponentsToNBT(var1, var2), var1, var2);
      this.structureData.markDirty();
   }

   public abstract boolean canSpawnStructureAtCoords(int var1, int var2);

   public abstract StructureStart getStructureStart(int var1, int var2);
}
