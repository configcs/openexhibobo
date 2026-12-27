package net.minecraft.world.chunk;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$AxisDirection;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.gen.ChunkProviderDebug;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Chunk {
   public static final Logger logger = LogManager.getLogger();
   public final ExtendedBlockStorage[] storageArrays;
   public final byte[] blockBiomeArray;
   public final int[] precipitationHeightMap;
   public final boolean[] updateSkylightColumns;
   public boolean isChunkLoaded;
   public final World worldObj;
   public final int[] heightMap;
   public final int xPosition;
   public final int zPosition;
   public boolean isGapLightingUpdated;
   public final Map chunkTileEntityMap;
   public final ClassInheritanceMultiMap[] entityLists;
   public boolean isTerrainPopulated;
   public boolean isLightPopulated;
   public boolean N;
   public boolean isModified;
   public boolean hasEntities;
   public long lastSaveTime;
   public int heightMapMinimum;
   public long inhabitedTime;
   public int queuedLightChecks;
   public ConcurrentLinkedQueue tileEntityPosQueue;

   public Chunk(World var1, int var2, int var3) {
      this.storageArrays = new ExtendedBlockStorage[16];
      this.blockBiomeArray = new byte[256];
      this.precipitationHeightMap = new int[256];
      this.updateSkylightColumns = new boolean[256];
      this.chunkTileEntityMap = Maps.newHashMap();
      this.queuedLightChecks = 4096;
      this.tileEntityPosQueue = Queues.newConcurrentLinkedQueue();
      this.entityLists = new ClassInheritanceMultiMap[16];
      this.worldObj = var1;
      this.xPosition = var2;
      this.zPosition = var3;
      this.heightMap = new int[256];

      for(int var4 = 0; var4 < this.entityLists.length; ++var4) {
         this.entityLists[var4] = new ClassInheritanceMultiMap(Entity.class);
      }

      Arrays.fill(this.precipitationHeightMap, -999);
      Arrays.fill(this.blockBiomeArray, (byte)-1);
   }

   public Chunk(World var1, ChunkPrimer var2, int var3, int var4) {
      this(var1, var3, var4);
      short var6 = 256;
      boolean var7 = !var1.provider.T();

      for(int var8 = 0; var8 < 16; ++var8) {
         for(int var9 = 0; var9 < 16; ++var9) {
            for(int var10 = 0; var10 < var6; ++var10) {
               int var11 = var8 * var6 * 16 | var9 * var6 | var10;
               IBlockState var12 = var2.getBlockState(var11);
               if (var12.getBlock().getMaterial() != Material.air) {
                  int var13 = var10 >> 4;
                  if (this.storageArrays[var13] == null) {
                     this.storageArrays[var13] = new ExtendedBlockStorage(var13 << 4, var7);
                  }

                  this.storageArrays[var13].set(var8, var10 & 15, var9, var12);
               }
            }
         }
      }

   }

   public boolean isAtLocation(int var1, int var2) {
      return var1 == this.xPosition && var2 == this.zPosition;
   }

   public int getHeight(BlockPos var1) {
      return this.getHeightValue(var1.getX() & 15, var1.getZ() & 15);
   }

   public int getHeightValue(int var1, int var2) {
      return this.heightMap[var2 << 4 | var1];
   }

   public int getTopFilledSegment() {
      for(int var2 = this.storageArrays.length - 1; var2 >= 0; --var2) {
         if (this.storageArrays[var2] != null) {
            return this.storageArrays[var2].getYLocation();
         }
      }

      return 0;
   }

   public ExtendedBlockStorage[] getBlockStorageArray() {
      return this.storageArrays;
   }

   public void generateHeightMap() {
      int var2 = this.getTopFilledSegment();
      this.heightMapMinimum = Integer.MAX_VALUE;

      for(int var3 = 0; var3 < 16; ++var3) {
         for(int var4 = 0; var4 < 16; ++var4) {
            this.precipitationHeightMap[var3 + (var4 << 4)] = -999;

            for(int var5 = var2 + 16; var5 > 0; --var5) {
               Block var6 = this.getBlock0(var3, var5 - 1, var4);
               if (var6.getLightOpacity() != 0) {
                  this.heightMap[var4 << 4 | var3] = var5;
                  if (var5 < this.heightMapMinimum) {
                     this.heightMapMinimum = var5;
                  }
                  break;
               }
            }
         }
      }

      this.isModified = true;
   }

   public void generateSkylightMap() {
      int var2 = this.getTopFilledSegment();
      this.heightMapMinimum = Integer.MAX_VALUE;

      for(int var3 = 0; var3 < 16; ++var3) {
         for(int var4 = 0; var4 < 16; ++var4) {
            this.precipitationHeightMap[var3 + (var4 << 4)] = -999;

            for(int var5 = var2 + 16; var5 > 0; --var5) {
               if (this.w(var3, var5 - 1, var4) != 0) {
                  this.heightMap[var4 << 4 | var3] = var5;
                  if (var5 < this.heightMapMinimum) {
                     this.heightMapMinimum = var5;
                  }
                  break;
               }
            }

            if (!this.worldObj.provider.T()) {
               int var9 = 15;
               int var6 = var2 + 16 - 1;

               while(true) {
                  int var7 = this.w(var3, var6, var4);
                  if (var7 == 0 && var9 != 15) {
                     var7 = 1;
                  }

                  var9 -= var7;
                  if (var9 > 0) {
                     ExtendedBlockStorage var8 = this.storageArrays[var6 >> 4];
                     if (var8 != null) {
                        var8.n(var3, var6 & 15, var4, var9);
                        this.worldObj.notifyLightSet(new BlockPos((this.xPosition << 4) + var3, var6, (this.zPosition << 4) + var4));
                     }
                  }

                  --var6;
                  if (var6 <= 0 || var9 <= 0) {
                     break;
                  }
               }
            }
         }
      }

      this.isModified = true;
   }

   public void propagateSkylightOcclusion(int var1, int var2) {
      this.updateSkylightColumns[var1 + var2 * 16] = true;
      this.isGapLightingUpdated = true;
   }

   public void recheckGaps(boolean var1) {
      this.worldObj.theProfiler.startSection("recheckGaps");
      if (this.worldObj.isAreaLoaded(new BlockPos(this.xPosition * 16 + 8, 0, this.zPosition * 16 + 8), 16)) {
         for(int var3 = 0; var3 < 16; ++var3) {
            for(int var4 = 0; var4 < 16; ++var4) {
               if (this.updateSkylightColumns[var3 + var4 * 16]) {
                  this.updateSkylightColumns[var3 + var4 * 16] = false;
                  int var5 = this.getHeightValue(var3, var4);
                  int var6 = this.xPosition * 16 + var3;
                  int var7 = this.zPosition * 16 + var4;
                  int var8 = Integer.MAX_VALUE;

                  for(EnumFacing var10 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                     var8 = Math.min(var8, this.worldObj.getChunksLowestHorizon(var6 + var10.G(), var7 + var10.m()));
                  }

                  this.checkSkylightNeighborHeight(var6, var7, var8);

                  for(EnumFacing var12 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                     this.checkSkylightNeighborHeight(var6 + var12.G(), var7 + var12.m(), var5);
                  }

                  if (var1) {
                     this.worldObj.theProfiler.endSection();
                     return;
                  }
               }
            }
         }

         this.isGapLightingUpdated = false;
      }

      this.worldObj.theProfiler.endSection();
   }

   public void checkSkylightNeighborHeight(int var1, int var2, int var3) {
      int var5 = this.worldObj.getHeight(new BlockPos(var1, 0, var2)).getY();
      if (var5 > var3) {
         this.updateSkylightNeighborHeight(var1, var2, var3, var5 + 1);
      } else if (var5 < var3) {
         this.updateSkylightNeighborHeight(var1, var2, var5, var3 + 1);
      }

   }

   public void updateSkylightNeighborHeight(int var1, int var2, int var3, int var4) {
      if (var4 > var3 && this.worldObj.isAreaLoaded(new BlockPos(var1, 0, var2), 16)) {
         for(int var6 = var3; var6 < var4; ++var6) {
            this.worldObj.checkLightFor(EnumSkyBlock.SKY, new BlockPos(var1, var6, var2));
         }

         this.isModified = true;
      }

   }

   public void relightBlock(int var1, int var2, int var3) {
      int var5 = this.heightMap[var3 << 4 | var1] & 255;
      int var6 = var5;
      if (var2 > var5) {
         var6 = var2;
      }

      while(var6 > 0 && this.w(var1, var6 - 1, var3) == 0) {
         --var6;
      }

      if (var6 != var5) {
         this.worldObj.markBlocksDirtyVertical(var1 + this.xPosition * 16, var3 + this.zPosition * 16, var6, var5);
         this.heightMap[var3 << 4 | var1] = var6;
         int var7 = this.xPosition * 16 + var1;
         int var8 = this.zPosition * 16 + var3;
         if (!this.worldObj.provider.T()) {
            if (var6 < var5) {
               for(int var9 = var6; var9 < var5; ++var9) {
                  ExtendedBlockStorage var10 = this.storageArrays[var9 >> 4];
                  if (var10 != null) {
                     var10.n(var1, var9 & 15, var3, 15);
                     this.worldObj.notifyLightSet(new BlockPos((this.xPosition << 4) + var1, var9, (this.zPosition << 4) + var3));
                  }
               }
            } else {
               for(int var14 = var5; var14 < var6; ++var14) {
                  ExtendedBlockStorage var17 = this.storageArrays[var14 >> 4];
                  if (var17 != null) {
                     var17.n(var1, var14 & 15, var3, 0);
                     this.worldObj.notifyLightSet(new BlockPos((this.xPosition << 4) + var1, var14, (this.zPosition << 4) + var3));
                  }
               }
            }

            int var15 = 15;

            while(var6 > 0 && var15 > 0) {
               --var6;
               int var18 = this.w(var1, var6, var3);
               if (var18 == 0) {
                  var18 = 1;
               }

               var15 -= var18;
               if (var15 < 0) {
                  var15 = 0;
               }

               ExtendedBlockStorage var11 = this.storageArrays[var6 >> 4];
               if (var11 != null) {
                  var11.n(var1, var6 & 15, var3, var15);
               }
            }
         }

         int var16 = this.heightMap[var3 << 4 | var1];
         int var19 = var5;
         int var20 = var16;
         if (var16 < var5) {
            var19 = var16;
            var20 = var5;
         }

         if (var16 < this.heightMapMinimum) {
            this.heightMapMinimum = var16;
         }

         if (!this.worldObj.provider.T()) {
            for(EnumFacing var13 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
               this.updateSkylightNeighborHeight(var7 + var13.G(), var8 + var13.m(), var19, var20);
            }

            this.updateSkylightNeighborHeight(var7, var8, var19, var20);
         }

         this.isModified = true;
      }

   }

   public int getBlockLightOpacity(BlockPos var1) {
      return this.getBlock(var1).getLightOpacity();
   }

   public int w(int var1, int var2, int var3) {
      return this.getBlock0(var1, var2, var3).getLightOpacity();
   }

   public Block getBlock0(int var1, int var2, int var3) {
      Block var4 = Blocks.air;
      if (var2 >= 0 && var2 >> 4 < this.storageArrays.length) {
         ExtendedBlockStorage var5 = this.storageArrays[var2 >> 4];
         if (var5 != null) {
            try {
               var4 = var5.getBlockByExtId(var1, var2 & 15, var3);
            } catch (Throwable var8) {
               CrashReport var7 = CrashReport.makeCrashReport(var8, "Getting block");
               throw new ReportedException(var7);
            }
         }
      }

      return var4;
   }

   public Block getBlock(int var1, int var2, int var3) {
      try {
         return this.getBlock0(var1 & 15, var2, var3 & 15);
      } catch (ReportedException var6) {
         CrashReportCategory var5 = var6.getCrashReport().makeCategory("Block being got");
         var5.addCrashSectionCallable("Location", new Chunk$1(this, var1, var2, var3));
         throw var6;
      }
   }

   public Block getBlock(BlockPos var1) {
      try {
         return this.getBlock0(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
      } catch (ReportedException var4) {
         CrashReportCategory var3 = var4.getCrashReport().makeCategory("Block being got");
         var3.addCrashSectionCallable("Location", new Chunk$2(this, var1));
         throw var4;
      }
   }

   public IBlockState getBlockState(BlockPos var1) {
      if (this.worldObj.getWorldType() == WorldType.DEBUG_WORLD) {
         IBlockState var7 = null;
         if (var1.getY() == 60) {
            var7 = Blocks.barrier.getDefaultState();
         }

         if (var1.getY() == 70) {
            var7 = ChunkProviderDebug.f(var1.getX(), var1.getZ());
         }

         return var7 == null ? Blocks.air.getDefaultState() : var7;
      } else {
         try {
            if (var1.getY() >= 0 && var1.getY() >> 4 < this.storageArrays.length) {
               ExtendedBlockStorage var2 = this.storageArrays[var1.getY() >> 4];
               if (var2 != null) {
                  int var8 = var1.getX() & 15;
                  int var9 = var1.getY() & 15;
                  int var5 = var1.getZ() & 15;
                  return var2.get(var8, var9, var5);
               }
            }

            return Blocks.air.getDefaultState();
         } catch (Throwable var6) {
            CrashReport var3 = CrashReport.makeCrashReport(var6, "Getting block state");
            CrashReportCategory var4 = var3.makeCategory("Block being got");
            var4.addCrashSectionCallable("Location", new Chunk$3(this, var1));
            throw new ReportedException(var3);
         }
      }
   }

   public int getBlockMetadata(int var1, int var2, int var3) {
      if (var2 >> 4 >= this.storageArrays.length) {
         return 0;
      } else {
         ExtendedBlockStorage var4 = this.storageArrays[var2 >> 4];
         return var4 != null ? var4.getExtBlockMetadata(var1, var2 & 15, var3) : 0;
      }
   }

   public int getBlockMetadata(BlockPos var1) {
      return this.getBlockMetadata(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
   }

   public IBlockState setBlockState(BlockPos var1, IBlockState var2) {
      int var4 = var1.getX() & 15;
      int var5 = var1.getY();
      int var6 = var1.getZ() & 15;
      int var7 = var6 << 4 | var4;
      if (var5 >= this.precipitationHeightMap[var7] - 1) {
         this.precipitationHeightMap[var7] = -999;
      }

      int var8 = this.heightMap[var7];
      IBlockState var9 = this.getBlockState(var1);
      if (var9 == var2) {
         return null;
      } else {
         Block var10 = var2.getBlock();
         Block var11 = var9.getBlock();
         ExtendedBlockStorage var12 = this.storageArrays[var5 >> 4];
         boolean var13 = false;
         if (var12 == null) {
            if (var10 == Blocks.air) {
               return null;
            }

            var12 = this.storageArrays[var5 >> 4] = new ExtendedBlockStorage(var5 >> 4 << 4, !this.worldObj.provider.T());
            var13 = var5 >= var8;
         }

         var12.set(var4, var5 & 15, var6, var2);
         if (var11 != var10) {
            if (!this.worldObj.isRemote) {
               var11.breakBlock(this.worldObj, var1, var9);
            } else if (var11 instanceof ITileEntityProvider) {
               this.worldObj.removeTileEntity(var1);
            }
         }

         if (var12.getBlockByExtId(var4, var5 & 15, var6) != var10) {
            return null;
         } else {
            if (var13) {
               this.generateSkylightMap();
            } else {
               int var14 = var10.getLightOpacity();
               int var15 = var11.getLightOpacity();
               if (var14 > 0) {
                  if (var5 >= var8) {
                     this.relightBlock(var4, var5 + 1, var6);
                  }
               } else if (var5 == var8 - 1) {
                  this.relightBlock(var4, var5, var6);
               }

               if (var14 != var15 && (var14 < var15 || this.getLightFor(EnumSkyBlock.SKY, var1) > 0 || this.getLightFor(EnumSkyBlock.BLOCK, var1) > 0)) {
                  this.propagateSkylightOcclusion(var4, var6);
               }
            }

            if (var11 instanceof ITileEntityProvider) {
               TileEntity var16 = this.getTileEntity(var1, Chunk$EnumCreateEntityType.CHECK);
               if (var16 != null) {
                  var16.updateContainingBlockInfo();
               }
            }

            if (!this.worldObj.isRemote && var11 != var10) {
               var10.onBlockAdded(this.worldObj, var1, var2);
            }

            if (var10 instanceof ITileEntityProvider) {
               TileEntity var17 = this.getTileEntity(var1, Chunk$EnumCreateEntityType.CHECK);
               if (var17 == null) {
                  var17 = ((ITileEntityProvider)var10).createNewTileEntity(this.worldObj, var10.getMetaFromState(var2));
                  this.worldObj.setTileEntity(var1, var17);
               }

               if (var17 != null) {
                  var17.updateContainingBlockInfo();
               }
            }

            this.isModified = true;
            return var9;
         }
      }
   }

   public int getLightFor(EnumSkyBlock var1, BlockPos var2) {
      int var3 = var2.getX() & 15;
      int var4 = var2.getY();
      int var5 = var2.getZ() & 15;
      ExtendedBlockStorage var6 = this.storageArrays[var4 >> 4];
      return var6 == null ? (this.canSeeSky(var2) ? var1.defaultLightValue : 0) : (var1 == EnumSkyBlock.SKY ? (this.worldObj.provider.T() ? 0 : var6.y(var3, var4 & 15, var5)) : (var1 == EnumSkyBlock.BLOCK ? var6.M(var3, var4 & 15, var5) : var1.defaultLightValue));
   }

   public void setLightFor(EnumSkyBlock var1, BlockPos var2, int var3) {
      int var5 = var2.getX() & 15;
      int var6 = var2.getY();
      int var7 = var2.getZ() & 15;
      ExtendedBlockStorage var8 = this.storageArrays[var6 >> 4];
      if (var8 == null) {
         var8 = this.storageArrays[var6 >> 4] = new ExtendedBlockStorage(var6 >> 4 << 4, !this.worldObj.provider.T());
         this.generateSkylightMap();
      }

      this.isModified = true;
      if (var1 == EnumSkyBlock.SKY) {
         if (!this.worldObj.provider.T()) {
            var8.n(var5, var6 & 15, var7, var3);
         }
      } else if (var1 == EnumSkyBlock.BLOCK) {
         var8.y(var5, var6 & 15, var7, var3);
      }

   }

   public int getLightSubtracted(BlockPos var1, int var2) {
      int var3 = var1.getX() & 15;
      int var4 = var1.getY();
      int var5 = var1.getZ() & 15;
      ExtendedBlockStorage var6 = this.storageArrays[var4 >> 4];
      if (var6 != null) {
         int var7 = this.worldObj.provider.T() ? 0 : var6.y(var3, var4 & 15, var5);
         var7 -= var2;
         int var8 = var6.M(var3, var4 & 15, var5);
         if (var8 > var7) {
            var7 = var8;
         }

         return var7;
      } else {
         return !this.worldObj.provider.T() && var2 < EnumSkyBlock.SKY.defaultLightValue ? EnumSkyBlock.SKY.defaultLightValue - var2 : 0;
      }
   }

   public void addEntity(Entity var1) {
      this.hasEntities = true;
      int var3 = MathHelper.floorDouble(var1.posX / (double)16.0F);
      int var4 = MathHelper.floorDouble(var1.posZ / (double)16.0F);
      if (var3 != this.xPosition || var4 != this.zPosition) {
         Logger var10000 = logger;
         int var10003 = this.xPosition;
         int var10004 = this.zPosition;
         String var6 = String.valueOf(var1);
         int var7 = var10004;
         int var8 = var10003;
         var10000.warn("Wrong location! (" + var3 + ", " + var4 + ") should be (" + var8 + ", " + var7 + "), " + var6, new Object[]{var1});
         var1.setDead();
      }

      int var5 = MathHelper.floorDouble(var1.posY / (double)16.0F);
      if (var5 < 0) {
         var5 = 0;
      }

      if (var5 >= this.entityLists.length) {
         var5 = this.entityLists.length - 1;
      }

      var1.addedToChunk = true;
      var1.chunkCoordX = this.xPosition;
      var1.chunkCoordY = var5;
      var1.chunkCoordZ = this.zPosition;
      this.entityLists[var5].add(var1);
   }

   public void removeEntity(Entity var1) {
      this.removeEntityAtIndex(var1, var1.chunkCoordY);
   }

   public void removeEntityAtIndex(Entity var1, int var2) {
      if (var2 < 0) {
         var2 = 0;
      }

      if (var2 >= this.entityLists.length) {
         var2 = this.entityLists.length - 1;
      }

      this.entityLists[var2].remove(var1);
   }

   public boolean canSeeSky(BlockPos var1) {
      int var2 = var1.getX() & 15;
      int var3 = var1.getY();
      int var4 = var1.getZ() & 15;
      return var3 >= this.heightMap[var4 << 4 | var2];
   }

   public TileEntity createNewTileEntity(BlockPos var1) {
      Block var2 = this.getBlock(var1);
      return !var2.F() ? null : ((ITileEntityProvider)var2).createNewTileEntity(this.worldObj, this.getBlockMetadata(var1));
   }

   public TileEntity getTileEntity(BlockPos var1, Chunk$EnumCreateEntityType var2) {
      TileEntity var4 = (TileEntity)this.chunkTileEntityMap.get(var1);
      if (var4 == null) {
         if (var2 == Chunk$EnumCreateEntityType.IMMEDIATE) {
            var4 = this.createNewTileEntity(var1);
            this.worldObj.setTileEntity(var1, var4);
         } else if (var2 == Chunk$EnumCreateEntityType.QUEUED) {
            this.tileEntityPosQueue.add(var1);
         }
      } else if (var4.isInvalid()) {
         this.chunkTileEntityMap.remove(var1);
         return null;
      }

      return var4;
   }

   public void addTileEntity(TileEntity var1) {
      this.addTileEntity(var1.getPos(), var1);
      if (this.isChunkLoaded) {
         this.worldObj.addTileEntity(var1);
      }

   }

   public void addTileEntity(BlockPos var1, TileEntity var2) {
      var2.setWorldObj(this.worldObj);
      var2.setPos(var1);
      if (this.getBlock(var1) instanceof ITileEntityProvider) {
         if (this.chunkTileEntityMap.containsKey(var1)) {
            ((TileEntity)this.chunkTileEntityMap.get(var1)).invalidate();
         }

         var2.validate();
         this.chunkTileEntityMap.put(var1, var2);
      }

   }

   public void removeTileEntity(BlockPos var1) {
      if (this.isChunkLoaded) {
         TileEntity var2 = (TileEntity)this.chunkTileEntityMap.remove(var1);
         if (var2 != null) {
            var2.invalidate();
         }
      }

   }

   public void onChunkLoad() {
      this.isChunkLoaded = true;
      this.worldObj.addTileEntities(this.chunkTileEntityMap.values());

      for(int var2 = 0; var2 < this.entityLists.length; ++var2) {
         for(Entity var4 : client.util.DecompilerRuntime.<Entity>asIterable(this.entityLists[var2])) {
            var4.onChunkLoad();
         }

         this.worldObj.loadEntities(this.entityLists[var2]);
      }

   }

   public void onChunkUnload() {
      this.isChunkLoaded = false;

      for(TileEntity var3 : client.util.DecompilerRuntime.<TileEntity>asIterable(this.chunkTileEntityMap.values())) {
         this.worldObj.markTileEntityForRemoval(var3);
      }

      for(int var4 = 0; var4 < this.entityLists.length; ++var4) {
         this.worldObj.unloadEntities(this.entityLists[var4]);
      }

   }

   public void setChunkModified() {
      this.isModified = true;
   }

   public void getEntitiesWithinAABBForEntity(Entity var1, AxisAlignedBB var2, List var3, Predicate var4) {
      int var6 = MathHelper.floorDouble((var2.minY - (double)2.0F) / (double)16.0F);
      int var7 = MathHelper.floorDouble((var2.maxY + (double)2.0F) / (double)16.0F);
      var6 = MathHelper.clamp_int(var6, 0, this.entityLists.length - 1);
      var7 = MathHelper.clamp_int(var7, 0, this.entityLists.length - 1);

      for(int var8 = var6; var8 <= var7; ++var8) {
         if (!this.entityLists[var8].isEmpty()) {
            for(Entity var10 : client.util.DecompilerRuntime.<Entity>asIterable(this.entityLists[var8])) {
               if (var10.getEntityBoundingBox().intersectsWith(var2) && var10 != var1) {
                  if (var4 == null || var4.apply(var10)) {
                     var3.add(var10);
                  }

                  Entity[] var11 = var10.getParts();
                  if (var11 != null) {
                     for(int var12 = 0; var12 < var11.length; ++var12) {
                        var10 = var11[var12];
                        if (var10 != var1 && var10.getEntityBoundingBox().intersectsWith(var2) && (var4 == null || var4.apply(var10))) {
                           var3.add(var10);
                        }
                     }
                  }
               }
            }
         }
      }

   }

   public void getEntitiesOfTypeWithinAAAB(Class var1, AxisAlignedBB var2, List var3, Predicate var4) {
      int var6 = MathHelper.floorDouble((var2.minY - (double)2.0F) / (double)16.0F);
      int var7 = MathHelper.floorDouble((var2.maxY + (double)2.0F) / (double)16.0F);
      var6 = MathHelper.clamp_int(var6, 0, this.entityLists.length - 1);
      var7 = MathHelper.clamp_int(var7, 0, this.entityLists.length - 1);

      for(int var8 = var6; var8 <= var7; ++var8) {
         for(Entity var10 : client.util.DecompilerRuntime.<Entity>asIterable(this.entityLists[var8].getByClass(var1))) {
            if (var10.getEntityBoundingBox().intersectsWith(var2) && (var4 == null || var4.apply(var10))) {
               var3.add(var10);
            }
         }
      }

   }

   public boolean needsSaving(boolean var1) {
      if (var1) {
         if (this.hasEntities && this.worldObj.j() != this.lastSaveTime || this.isModified) {
            return true;
         }
      } else if (this.hasEntities && this.worldObj.j() >= this.lastSaveTime + 600L) {
         return true;
      }

      return this.isModified;
   }

   public Random getRandomWithSeed(long var1) {
      return new Random(this.worldObj.getTotalWorldTime() + (long)(this.xPosition * this.xPosition * 4987142) + (long)(this.xPosition * 5947611) + (long)(this.zPosition * this.zPosition) * 4392871L + (long)(this.zPosition * 389711) ^ var1);
   }

   public boolean isEmpty() {
      return false;
   }

   public void populateChunk(IChunkProvider var1, IChunkProvider var2, int var3, int var4) {
      boolean var6 = var1.chunkExists(var3, var4 - 1);
      boolean var7 = var1.chunkExists(var3 + 1, var4);
      boolean var8 = var1.chunkExists(var3, var4 + 1);
      boolean var9 = var1.chunkExists(var3 - 1, var4);
      boolean var10 = var1.chunkExists(var3 - 1, var4 - 1);
      boolean var11 = var1.chunkExists(var3 + 1, var4 + 1);
      boolean var12 = var1.chunkExists(var3 - 1, var4 + 1);
      boolean var13 = var1.chunkExists(var3 + 1, var4 - 1);
      if (var7 && var8 && var11) {
         if (!this.isTerrainPopulated) {
            var1.populate(var2, var3, var4);
         } else {
            var1.populateChunk(var2, this, var3, var4);
         }
      }

      if (var9 && var8 && var12) {
         Chunk var14 = var1.provideChunk(var3 - 1, var4);
         if (!var14.isTerrainPopulated) {
            var1.populate(var2, var3 - 1, var4);
         } else {
            var1.populateChunk(var2, var14, var3 - 1, var4);
         }
      }

      if (var6 && var7 && var13) {
         Chunk var15 = var1.provideChunk(var3, var4 - 1);
         if (!var15.isTerrainPopulated) {
            var1.populate(var2, var3, var4 - 1);
         } else {
            var1.populateChunk(var2, var15, var3, var4 - 1);
         }
      }

      if (var10 && var6 && var9) {
         Chunk var16 = var1.provideChunk(var3 - 1, var4 - 1);
         if (!var16.isTerrainPopulated) {
            var1.populate(var2, var3 - 1, var4 - 1);
         } else {
            var1.populateChunk(var2, var16, var3 - 1, var4 - 1);
         }
      }

   }

   public BlockPos getPrecipitationHeight(BlockPos var1) {
      int var3 = var1.getX() & 15;
      int var4 = var1.getZ() & 15;
      int var5 = var3 | var4 << 4;
      BlockPos var6 = new BlockPos(var1.getX(), this.precipitationHeightMap[var5], var1.getZ());
      if (var6.getY() == -999) {
         int var7 = this.getTopFilledSegment() + 15;
         var6 = new BlockPos(var1.getX(), var7, var1.getZ());
         int var8 = -1;

         while(var6.getY() > 0 && var8 == -1) {
            Block var9 = this.getBlock(var6);
            Material var10 = var9.getMaterial();
            if (!var10.blocksMovement() && !var10.isLiquid()) {
               var6 = var6.down();
            } else {
               var8 = var6.getY() + 1;
            }
         }

         this.precipitationHeightMap[var5] = var8;
      }

      return new BlockPos(var1.getX(), this.precipitationHeightMap[var5], var1.getZ());
   }

   public void B(boolean var1) {
      if (this.isGapLightingUpdated && !this.worldObj.provider.T() && !var1) {
         this.recheckGaps(this.worldObj.isRemote);
      }

      this.N = true;
      if (!this.isLightPopulated && this.isTerrainPopulated) {
         this.r();
      }

      while(!this.tileEntityPosQueue.isEmpty()) {
         BlockPos var3 = (BlockPos)this.tileEntityPosQueue.poll();
         if (this.getTileEntity(var3, Chunk$EnumCreateEntityType.CHECK) == null && this.getBlock(var3).F()) {
            TileEntity var4 = this.createNewTileEntity(var3);
            this.worldObj.setTileEntity(var3, var4);
            this.worldObj.markBlockRangeForRenderUpdate(var3, var3);
         }
      }

   }

   public boolean isPopulated() {
      return this.N && this.isTerrainPopulated && this.isLightPopulated;
   }

   public ChunkCoordIntPair getChunkCoordIntPair() {
      return new ChunkCoordIntPair(this.xPosition, this.zPosition);
   }

   public boolean getAreLevelsEmpty(int var1, int var2) {
      if (var1 < 0) {
         var1 = 0;
      }

      if (var2 >= 256) {
         var2 = 255;
      }

      for(int var4 = var1; var4 <= var2; var4 += 16) {
         ExtendedBlockStorage var5 = this.storageArrays[var4 >> 4];
         if (var5 != null && !var5.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public void setStorageArrays(ExtendedBlockStorage[] var1) {
      if (this.storageArrays.length != var1.length) {
         logger.warn("Could not set level chunk sections, array length is " + var1.length + " instead of " + this.storageArrays.length);
      } else {
         for(int var3 = 0; var3 < this.storageArrays.length; ++var3) {
            this.storageArrays[var3] = var1[var3];
         }
      }

   }

   public void fillChunk(byte[] var1, int var2, boolean var3) {
      int var5 = 0;
      boolean var6 = !this.worldObj.provider.T();

      for(int var7 = 0; var7 < this.storageArrays.length; ++var7) {
         if ((var2 & 1 << var7) != 0) {
            if (this.storageArrays[var7] == null) {
               this.storageArrays[var7] = new ExtendedBlockStorage(var7 << 4, var6);
            }

            char[] var8 = this.storageArrays[var7].getData();

            for(int var9 = 0; var9 < var8.length; ++var9) {
               var8[var9] = (char)((var1[var5 + 1] & 255) << 8 | var1[var5] & 255);
               var5 += 2;
            }
         } else if (var3 && this.storageArrays[var7] != null) {
            this.storageArrays[var7] = null;
         }
      }

      for(int var10 = 0; var10 < this.storageArrays.length; ++var10) {
         if ((var2 & 1 << var10) != 0 && this.storageArrays[var10] != null) {
            NibbleArray var14 = this.storageArrays[var10].p();
            System.arraycopy(var1, var5, var14.getData(), 0, var14.getData().length);
            var5 += var14.getData().length;
         }
      }

      if (var6) {
         for(int var11 = 0; var11 < this.storageArrays.length; ++var11) {
            if ((var2 & 1 << var11) != 0 && this.storageArrays[var11] != null) {
               NibbleArray var15 = this.storageArrays[var11].a();
               System.arraycopy(var1, var5, var15.getData(), 0, var15.getData().length);
               var5 += var15.getData().length;
            }
         }
      }

      if (var3) {
         System.arraycopy(var1, var5, this.blockBiomeArray, 0, this.blockBiomeArray.length);
         int var10000 = var5 + this.blockBiomeArray.length;
      }

      for(int var12 = 0; var12 < this.storageArrays.length; ++var12) {
         if (this.storageArrays[var12] != null && (var2 & 1 << var12) != 0) {
            this.storageArrays[var12].removeInvalidBlocks();
         }
      }

      this.isLightPopulated = true;
      this.isTerrainPopulated = true;
      this.generateHeightMap();

      for(TileEntity var16 : client.util.DecompilerRuntime.<TileEntity>asIterable(this.chunkTileEntityMap.values())) {
         var16.updateContainingBlockInfo();
      }

   }

   public BiomeGenBase getBiome(BlockPos var1, WorldChunkManager var2) {
      int var3 = var1.getX() & 15;
      int var4 = var1.getZ() & 15;
      int var5 = this.blockBiomeArray[var4 << 4 | var3] & 255;
      if (var5 == 255) {
         BiomeGenBase var6 = var2.getBiomeGenerator(var1, BiomeGenBase.plains);
         var5 = var6.biomeID;
         this.blockBiomeArray[var4 << 4 | var3] = (byte)(var5 & 255);
      }

      BiomeGenBase var7 = BiomeGenBase.getBiome(var5);
      return var7 == null ? BiomeGenBase.plains : var7;
   }

   public byte[] getBiomeArray() {
      return this.blockBiomeArray;
   }

   public void setBiomeArray(byte[] var1) {
      if (this.blockBiomeArray.length != var1.length) {
         logger.warn("Could not set level chunk biomes, array length is " + var1.length + " instead of " + this.blockBiomeArray.length);
      } else {
         for(int var3 = 0; var3 < this.blockBiomeArray.length; ++var3) {
            this.blockBiomeArray[var3] = var1[var3];
         }
      }

   }

   public void resetRelightChecks() {
      this.queuedLightChecks = 0;
   }

   public void enqueueRelightChecks() {
      BlockPos var2 = new BlockPos(this.xPosition << 4, 0, this.zPosition << 4);

      for(int var3 = 0; var3 < 8; ++var3) {
         if (this.queuedLightChecks >= 4096) {
            return;
         }

         int var4 = this.queuedLightChecks % 16;
         int var5 = this.queuedLightChecks / 16 % 16;
         int var6 = this.queuedLightChecks / 256;
         ++this.queuedLightChecks;

         for(int var7 = 0; var7 < 16; ++var7) {
            BlockPos var8 = var2.add(var5, (var4 << 4) + var7, var6);
            boolean var9 = var7 == 0 || var7 == 15 || var5 == 0 || var5 == 15 || var6 == 0 || var6 == 15;
            if (this.storageArrays[var4] == null && var9 || this.storageArrays[var4] != null && this.storageArrays[var4].getBlockByExtId(var5, var7, var6).getMaterial() == Material.air) {
               for(EnumFacing var13 : EnumFacing.values()) {
                  BlockPos var14 = var8.offset(var13);
                  if (this.worldObj.getBlockState(var14).getBlock().getLightValue() > 0) {
                     this.worldObj.checkLight(var14);
                  }
               }

               this.worldObj.checkLight(var8);
            }
         }
      }

   }

   public void r() {
      this.isTerrainPopulated = true;
      this.isLightPopulated = true;
      BlockPos var2 = new BlockPos(this.xPosition << 4, 0, this.zPosition << 4);
      if (!this.worldObj.provider.T()) {
         if (this.worldObj.isAreaLoaded(var2.add(-1, 0, -1), var2.add(16, this.worldObj.a(), 16))) {
            label44:
            for(int var3 = 0; var3 < 16; ++var3) {
               for(int var4 = 0; var4 < 16; ++var4) {
                  if (!this.M(var3, var4)) {
                     this.isLightPopulated = false;
                     break label44;
                  }
               }
            }

            if (this.isLightPopulated) {
               for(EnumFacing var7 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
                  int var5 = var7.getAxisDirection() == EnumFacing$AxisDirection.POSITIVE ? 16 : 1;
                  this.worldObj.getChunkFromBlockCoords(var2.offset(var7, var5)).u(var7.getOpposite());
               }

               this.l();
            }
         } else {
            this.isLightPopulated = false;
         }
      }

   }

   public void l() {
      for(int var2 = 0; var2 < this.updateSkylightColumns.length; ++var2) {
         this.updateSkylightColumns[var2] = true;
      }

      this.recheckGaps(false);
   }

   public void u(EnumFacing var1) {
      if (this.isTerrainPopulated) {
         if (var1 == EnumFacing.EAST) {
            for(int var3 = 0; var3 < 16; ++var3) {
               this.M(15, var3);
            }
         } else if (var1 == EnumFacing.WEST) {
            for(int var4 = 0; var4 < 16; ++var4) {
               this.M(0, var4);
            }
         } else if (var1 == EnumFacing.SOUTH) {
            for(int var5 = 0; var5 < 16; ++var5) {
               this.M(var5, 15);
            }
         } else if (var1 == EnumFacing.NORTH) {
            for(int var6 = 0; var6 < 16; ++var6) {
               this.M(var6, 0);
            }
         }
      }

   }

   public boolean M(int var1, int var2) {
      int var4 = this.getTopFilledSegment();
      boolean var5 = false;
      boolean var6 = false;
      BlockPos$MutableBlockPos var7 = new BlockPos$MutableBlockPos((this.xPosition << 4) + var1, 0, (this.zPosition << 4) + var2);

      for(int var8 = var4 + 16 - 1; var8 > this.worldObj.a() || var8 > 0 && !var6; --var8) {
         var7.set(var7.getX(), var8, var7.getZ());
         int var9 = this.getBlockLightOpacity(var7);
         if (var9 == 255 && var7.getY() < this.worldObj.a()) {
            var6 = true;
         }

         if (!var5 && var9 > 0) {
            var5 = true;
         } else if (var5 && var9 == 0 && !this.worldObj.checkLight(var7)) {
            return false;
         }
      }

      for(int var10 = var7.getY(); var10 > 0; --var10) {
         var7.set(var7.getX(), var10, var7.getZ());
         if (this.getBlock(var7).getLightValue() > 0) {
            this.worldObj.checkLight(var7);
         }
      }

      return true;
   }

   public boolean isLoaded() {
      return this.isChunkLoaded;
   }

   public void setChunkLoaded(boolean var1) {
      this.isChunkLoaded = var1;
   }

   public World getWorld() {
      return this.worldObj;
   }

   public int[] getHeightMap() {
      return this.heightMap;
   }

   public void setHeightMap(int[] var1) {
      if (this.heightMap.length != var1.length) {
         logger.warn("Could not set level chunk heightmap, array length is " + var1.length + " instead of " + this.heightMap.length);
      } else {
         for(int var3 = 0; var3 < this.heightMap.length; ++var3) {
            this.heightMap[var3] = var1[var3];
         }
      }

   }

   public Map getTileEntityMap() {
      return this.chunkTileEntityMap;
   }

   public ClassInheritanceMultiMap[] getEntityLists() {
      return this.entityLists;
   }

   public boolean isTerrainPopulated() {
      return this.isTerrainPopulated;
   }

   public void setTerrainPopulated(boolean var1) {
      this.isTerrainPopulated = var1;
   }

   public boolean isLightPopulated() {
      return this.isLightPopulated;
   }

   public void setLightPopulated(boolean var1) {
      this.isLightPopulated = var1;
   }

   public void setModified(boolean var1) {
      this.isModified = var1;
   }

   public void setHasEntities(boolean var1) {
      this.hasEntities = var1;
   }

   public void setLastSaveTime(long var1) {
      this.lastSaveTime = var1;
   }

   public int getLowestHeight() {
      return this.heightMapMinimum;
   }

   public long getInhabitedTime() {
      return this.inhabitedTime;
   }

   public void setInhabitedTime(long var1) {
      this.inhabitedTime = var1;
   }
}
