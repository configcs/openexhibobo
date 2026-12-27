package net.minecraft.world;

import client.module.player.ViaVersionFix;
import client.util.ProtocolVersionUtil;
import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSlab$EnumBlockHalf;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockStairs$EnumHalf;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Plane;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3;
import net.minecraft.village.VillageCollection;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.Chunk$EnumCreateEntityType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldInfo;

public abstract class World implements IBlockAccess {
   public int o = 63;
   public boolean scheduledUpdatesAreImmediate;
   public final List loadedEntityList = Lists.newArrayList();
   public final List unloadedEntityList = Lists.newArrayList();
   public final List c = Lists.newArrayList();
   public final List O = Lists.newArrayList();
   public final List addedTileEntityList = Lists.newArrayList();
   public final List tileEntitiesToBeRemoved = Lists.newArrayList();
   public final List playerEntities = Lists.newArrayList();
   public final List weatherEffects = Lists.newArrayList();
   public final IntHashMap entitiesById = new IntHashMap();
   public long cloudColour = 16777215L;
   public int skylightSubtracted;
   public int updateLCG = (new Random()).nextInt();
   public final int Q = 1013904223;
   public float prevRainingStrength;
   public float rainingStrength;
   public float prevThunderingStrength;
   public float thunderingStrength;
   public int lastLightningBolt;
   public final Random rand = new Random();
   public final WorldProvider provider;
   public List worldAccesses = Lists.newArrayList();
   public IChunkProvider chunkProvider;
   public final ISaveHandler saveHandler;
   public WorldInfo worldInfo;
   public boolean findingSpawnPoint;
   public MapStorage mapStorage;
   public VillageCollection villageCollectionObj;
   public final Profiler theProfiler;
   public final Calendar theCalendar = Calendar.getInstance();
   public Scoreboard worldScoreboard = new Scoreboard();
   public final boolean isRemote;
   public Set activeChunkSet = Sets.newHashSet();
   public int ambientTickCountdown;
   public boolean f;
   public boolean p;
   public boolean processingLoadedTiles;
   public final WorldBorder worldBorder;
   int[] lightUpdateBlockList;

   public World(ISaveHandler var1, WorldInfo var2, WorldProvider var3, Profiler var4, boolean var5) {
      this.ambientTickCountdown = this.rand.nextInt(12000);
      this.f = true;
      this.p = true;
      this.lightUpdateBlockList = new int['耀'];
      this.saveHandler = var1;
      this.theProfiler = var4;
      this.worldInfo = var2;
      this.provider = var3;
      this.isRemote = var5;
      this.worldBorder = var3.getWorldBorder();
   }

   public World init() {
      return this;
   }

   public BiomeGenBase getBiomeGenForCoords(BlockPos var1) {
      if (this.isBlockLoaded(var1)) {
         Chunk var2 = this.getChunkFromBlockCoords(var1);

         try {
            return var2.getBiome(var1, this.provider.getWorldChunkManager());
         } catch (Throwable var6) {
            CrashReport var4 = CrashReport.makeCrashReport(var6, "Getting biome");
            CrashReportCategory var5 = var4.makeCategory("Coordinates of biome request");
            var5.addCrashSectionCallable("Location", new World$1(this, var1));
            throw new ReportedException(var4);
         }
      } else {
         return this.provider.getWorldChunkManager().getBiomeGenerator(var1, BiomeGenBase.plains);
      }
   }

   public WorldChunkManager getWorldChunkManager() {
      return this.provider.getWorldChunkManager();
   }

   public abstract IChunkProvider createChunkProvider();

   public void initialize(WorldSettings var1) {
      this.worldInfo.setServerInitialized(true);
   }

   public void setInitialSpawnLocation() {
      this.setSpawnPoint(new BlockPos(8, 64, 8));
   }

   public Block getGroundAboveSeaLevel(BlockPos var1) {
      BlockPos var3 = new BlockPos(var1.getX(), this.a(), var1.getZ());
      if (!this.isAirBlock(var3.up())) {
         var3 = var3.up();
      }

      return this.getBlockState(var3).getBlock();
   }

   public boolean isValid(BlockPos var1) {
      return var1.getX() >= -30000000 && var1.getZ() >= -30000000 && var1.getX() < 30000000 && var1.getZ() < 30000000 && var1.getY() >= 0 && var1.getY() < 256;
   }

   public boolean isAirBlock(BlockPos var1) {
      return this.getBlockState(var1).getBlock().getMaterial() == Material.air;
   }

   public boolean isBlockLoaded(BlockPos var1) {
      return this.isBlockLoaded(var1, true);
   }

   public boolean isBlockLoaded(BlockPos var1, boolean var2) {
      return !this.isValid(var1) ? false : this.isChunkLoaded(var1.getX() >> 4, var1.getZ() >> 4, var2);
   }

   public boolean isAreaLoaded(BlockPos var1, int var2) {
      return this.isAreaLoaded(var1, var2, true);
   }

   public boolean isAreaLoaded(BlockPos var1, int var2, boolean var3) {
      return this.isAreaLoaded(var1.getX() - var2, var1.getY() - var2, var1.getZ() - var2, var1.getX() + var2, var1.getY() + var2, var1.getZ() + var2, var3);
   }

   public boolean isAreaLoaded(BlockPos var1, BlockPos var2) {
      return this.isAreaLoaded(var1, var2, true);
   }

   public boolean isAreaLoaded(BlockPos var1, BlockPos var2, boolean var3) {
      return this.isAreaLoaded(var1.getX(), var1.getY(), var1.getZ(), var2.getX(), var2.getY(), var2.getZ(), var3);
   }

   public boolean isAreaLoaded(StructureBoundingBox var1) {
      return this.isAreaLoaded(var1, true);
   }

   public boolean isAreaLoaded(StructureBoundingBox var1, boolean var2) {
      return this.isAreaLoaded(var1.minX, var1.minY, var1.minZ, var1.maxX, var1.maxY, var1.maxZ, var2);
   }

   public boolean isAreaLoaded(int var1, int var2, int var3, int var4, int var5, int var6, boolean var7) {
      if (var5 >= 0 && var2 < 256) {
         var1 >>= 4;
         var3 >>= 4;
         var4 >>= 4;
         var6 >>= 4;

         for(int var9 = var1; var9 <= var4; ++var9) {
            for(int var10 = var3; var10 <= var6; ++var10) {
               if (!this.isChunkLoaded(var9, var10, var7)) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean isChunkLoaded(int var1, int var2, boolean var3) {
      return this.chunkProvider.chunkExists(var1, var2) && (var3 || !this.chunkProvider.provideChunk(var1, var2).isEmpty());
   }

   public Chunk getChunkFromBlockCoords(BlockPos var1) {
      return this.getChunkFromChunkCoords(var1.getX() >> 4, var1.getZ() >> 4);
   }

   public Chunk getChunkFromChunkCoords(int var1, int var2) {
      return this.chunkProvider.provideChunk(var1, var2);
   }

   public boolean setBlockState(BlockPos var1, IBlockState var2, int var3) {
      if (!this.isValid(var1)) {
         return false;
      } else if (!this.isRemote && this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
         return false;
      } else {
         Chunk var4 = this.getChunkFromBlockCoords(var1);
         Block var5 = var2.getBlock();
         IBlockState var6 = var4.setBlockState(var1, var2);
         if (var6 == null) {
            return false;
         } else {
            Block var7 = var6.getBlock();
            if (var5.getLightOpacity() != var7.getLightOpacity() || var5.getLightValue() != var7.getLightValue()) {
               this.theProfiler.startSection("checkLight");
               this.checkLight(var1);
               this.theProfiler.endSection();
            }

            if ((var3 & 2) != 0 && (!this.isRemote || (var3 & 4) == 0) && var4.isPopulated()) {
               this.markBlockForUpdate(var1);
            }

            if (!this.isRemote && (var3 & 1) != 0) {
               this.notifyNeighborsRespectDebug(var1, var6.getBlock());
               if (var5.hasComparatorInputOverride()) {
                  this.updateComparatorOutputLevel(var1, var5);
               }
            }

            return true;
         }
      }
   }

   public boolean setBlockToAir(BlockPos var1) {
      return this.setBlockState(var1, Blocks.air.getDefaultState(), 3);
   }

   public boolean destroyBlock(BlockPos var1, boolean var2) {
      IBlockState var3 = this.getBlockState(var1);
      Block var4 = var3.getBlock();
      if (var4.getMaterial() == Material.air) {
         return false;
      } else {
         this.playAuxSFX(2001, var1, Block.getStateId(var3));
         if (var2) {
            var4.dropBlockAsItem(this, var1, var3, 0);
         }

         return this.setBlockState(var1, Blocks.air.getDefaultState(), 3);
      }
   }

   public boolean setBlockState(BlockPos var1, IBlockState var2) {
      return this.setBlockState(var1, var2, 3);
   }

   public void markBlockForUpdate(BlockPos var1) {
      for(int var3 = 0; var3 < this.worldAccesses.size(); ++var3) {
         ((IWorldAccess)this.worldAccesses.get(var3)).markBlockForUpdate(var1);
      }

   }

   public void notifyNeighborsRespectDebug(BlockPos var1, Block var2) {
      if (this.worldInfo.getTerrainType() != WorldType.DEBUG_WORLD) {
         this.notifyNeighborsOfStateChange(var1, var2);
      }

   }

   public void markBlocksDirtyVertical(int var1, int var2, int var3, int var4) {
      if (var3 > var4) {
         int var6 = var4;
         var4 = var3;
         var3 = var6;
      }

      if (!this.provider.T() && var3 <= var4) {
         this.checkLightFor(EnumSkyBlock.SKY, new BlockPos(var1, var3, var2));
         int var7 = var3 + 1;
      }

      this.markBlockRangeForRenderUpdate(var1, var3, var2, var1, var4, var2);
   }

   public void markBlockRangeForRenderUpdate(BlockPos var1, BlockPos var2) {
      this.markBlockRangeForRenderUpdate(var1.getX(), var1.getY(), var1.getZ(), var2.getX(), var2.getY(), var2.getZ());
   }

   public void markBlockRangeForRenderUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
      int var8 = 0;
      if (var8 < this.worldAccesses.size()) {
         ((IWorldAccess)this.worldAccesses.get(var8)).markBlockRangeForRenderUpdate(var1, var2, var3, var4, var5, var6);
         ++var8;
      }

   }

   public void notifyNeighborsOfStateChange(BlockPos var1, Block var2) {
      this.notifyBlockOfStateChange(var1.west(), var2);
      this.notifyBlockOfStateChange(var1.east(), var2);
      this.notifyBlockOfStateChange(var1.down(), var2);
      this.notifyBlockOfStateChange(var1.up(), var2);
      this.notifyBlockOfStateChange(var1.north(), var2);
      this.notifyBlockOfStateChange(var1.south(), var2);
   }

   public void notifyNeighborsOfStateExcept(BlockPos var1, Block var2, EnumFacing var3) {
      if (var3 != EnumFacing.WEST) {
         this.notifyBlockOfStateChange(var1.west(), var2);
      }

      if (var3 != EnumFacing.EAST) {
         this.notifyBlockOfStateChange(var1.east(), var2);
      }

      if (var3 != EnumFacing.DOWN) {
         this.notifyBlockOfStateChange(var1.down(), var2);
      }

      if (var3 != EnumFacing.UP) {
         this.notifyBlockOfStateChange(var1.up(), var2);
      }

      if (var3 != EnumFacing.NORTH) {
         this.notifyBlockOfStateChange(var1.north(), var2);
      }

      if (var3 != EnumFacing.SOUTH) {
         this.notifyBlockOfStateChange(var1.south(), var2);
      }

   }

   public void notifyBlockOfStateChange(BlockPos var1, Block var2) {
      if (!this.isRemote) {
         IBlockState var3 = this.getBlockState(var1);

         try {
            var3.getBlock().onNeighborBlockChange(this, var1, var3, var2);
         } catch (Throwable var7) {
            CrashReport var5 = CrashReport.makeCrashReport(var7, "Exception while updating neighbours");
            CrashReportCategory var6 = var5.makeCategory("Block being updated");
            var6.addCrashSectionCallable("Source block type", new World$2(this, var2));
            CrashReportCategory.addBlockInfo(var6, var1, var3);
            throw new ReportedException(var5);
         }
      }

   }

   public boolean isBlockTickPending(BlockPos var1, Block var2) {
      return false;
   }

   public boolean canSeeSky(BlockPos var1) {
      return this.getChunkFromBlockCoords(var1).canSeeSky(var1);
   }

   public boolean canBlockSeeSky(BlockPos var1) {
      if (var1.getY() >= this.a()) {
         return this.canSeeSky(var1);
      } else {
         BlockPos var3 = new BlockPos(var1.getX(), this.a(), var1.getZ());
         if (!this.canSeeSky(var3)) {
            return false;
         } else {
            var3 = var3.down();
            if (var3.getY() > var1.getY()) {
               Block var4 = this.getBlockState(var3).getBlock();
               if (var4.getLightOpacity() > 0 && !var4.getMaterial().isLiquid()) {
                  return false;
               }

               var3 = var3.down();
            }

            return true;
         }
      }
   }

   public int getLight(BlockPos var1) {
      if (var1.getY() < 0) {
         return 0;
      } else {
         if (var1.getY() >= 256) {
            var1 = new BlockPos(var1.getX(), 255, var1.getZ());
         }

         return this.getChunkFromBlockCoords(var1).getLightSubtracted(var1, 0);
      }
   }

   public int getLightFromNeighbors(BlockPos var1) {
      return this.getLight(var1, true);
   }

   public int getLight(BlockPos var1, boolean var2) {
      if (var1.getX() >= -30000000 && var1.getZ() >= -30000000 && var1.getX() < 30000000 && var1.getZ() < 30000000) {
         if (var2 && this.getBlockState(var1).getBlock().getUseNeighborBrightness()) {
            int var8 = this.getLight(var1.up(), false);
            int var4 = this.getLight(var1.east(), false);
            int var5 = this.getLight(var1.west(), false);
            int var6 = this.getLight(var1.south(), false);
            int var7 = this.getLight(var1.north(), false);
            if (var4 > var8) {
               var8 = var4;
            }

            if (var5 > var8) {
               var8 = var5;
            }

            if (var6 > var8) {
               var8 = var6;
            }

            if (var7 > var8) {
               var8 = var7;
            }

            return var8;
         } else if (var1.getY() < 0) {
            return 0;
         } else {
            if (var1.getY() >= 256) {
               var1 = new BlockPos(var1.getX(), 255, var1.getZ());
            }

            Chunk var3 = this.getChunkFromBlockCoords(var1);
            return var3.getLightSubtracted(var1, this.skylightSubtracted);
         }
      } else {
         return 15;
      }
   }

   public BlockPos getHeight(BlockPos var1) {
      int var3;
      if (var1.getX() >= -30000000 && var1.getZ() >= -30000000 && var1.getX() < 30000000 && var1.getZ() < 30000000) {
         if (this.isChunkLoaded(var1.getX() >> 4, var1.getZ() >> 4, true)) {
            var3 = this.getChunkFromChunkCoords(var1.getX() >> 4, var1.getZ() >> 4).getHeightValue(var1.getX() & 15, var1.getZ() & 15);
         } else {
            var3 = 0;
         }
      } else {
         var3 = this.a() + 1;
      }

      return new BlockPos(var1.getX(), var3, var1.getZ());
   }

   public int getChunksLowestHorizon(int var1, int var2) {
      if (var1 >= -30000000 && var2 >= -30000000 && var1 < 30000000 && var2 < 30000000) {
         if (!this.isChunkLoaded(var1 >> 4, var2 >> 4, true)) {
            return 0;
         } else {
            Chunk var3 = this.getChunkFromChunkCoords(var1 >> 4, var2 >> 4);
            return var3.getLowestHeight();
         }
      } else {
         return this.a() + 1;
      }
   }

   public int getLightFromNeighborsFor(EnumSkyBlock var1, BlockPos var2) {
      if (this.provider.T() && var1 == EnumSkyBlock.SKY) {
         return 0;
      } else {
         if (var2.getY() < 0) {
            var2 = new BlockPos(var2.getX(), 0, var2.getZ());
         }

         if (!this.isValid(var2)) {
            return var1.defaultLightValue;
         } else if (!this.isBlockLoaded(var2)) {
            return var1.defaultLightValue;
         } else if (this.getBlockState(var2).getBlock().getUseNeighborBrightness()) {
            int var8 = this.getLightFor(var1, var2.up());
            int var4 = this.getLightFor(var1, var2.east());
            int var5 = this.getLightFor(var1, var2.west());
            int var6 = this.getLightFor(var1, var2.south());
            int var7 = this.getLightFor(var1, var2.north());
            if (var4 > var8) {
               var8 = var4;
            }

            if (var5 > var8) {
               var8 = var5;
            }

            if (var6 > var8) {
               var8 = var6;
            }

            if (var7 > var8) {
               var8 = var7;
            }

            return var8;
         } else {
            Chunk var3 = this.getChunkFromBlockCoords(var2);
            return var3.getLightFor(var1, var2);
         }
      }
   }

   public int getLightFor(EnumSkyBlock var1, BlockPos var2) {
      if (var2.getY() < 0) {
         var2 = new BlockPos(var2.getX(), 0, var2.getZ());
      }

      if (!this.isValid(var2)) {
         return var1.defaultLightValue;
      } else if (!this.isBlockLoaded(var2)) {
         return var1.defaultLightValue;
      } else {
         Chunk var3 = this.getChunkFromBlockCoords(var2);
         return var3.getLightFor(var1, var2);
      }
   }

   public void setLightFor(EnumSkyBlock var1, BlockPos var2, int var3) {
      if (this.isValid(var2) && this.isBlockLoaded(var2)) {
         Chunk var4 = this.getChunkFromBlockCoords(var2);
         var4.setLightFor(var1, var2, var3);
         this.notifyLightSet(var2);
      }

   }

   public void notifyLightSet(BlockPos var1) {
      int var3 = 0;
      if (var3 < this.worldAccesses.size()) {
         ((IWorldAccess)this.worldAccesses.get(var3)).notifyLightSet(var1);
         ++var3;
      }

   }

   public int getCombinedLight(BlockPos var1, int var2) {
      int var3 = this.getLightFromNeighborsFor(EnumSkyBlock.SKY, var1);
      int var4 = this.getLightFromNeighborsFor(EnumSkyBlock.BLOCK, var1);
      if (var4 < var2) {
         var4 = var2;
      }

      return var3 << 20 | var4 << 4;
   }

   public float getLightBrightness(BlockPos var1) {
      return this.provider.getLightBrightnessTable()[this.getLightFromNeighbors(var1)];
   }

   public IBlockState getBlockState(BlockPos var1) {
      if (!this.isValid(var1)) {
         return Blocks.air.getDefaultState();
      } else {
         Chunk var2 = this.getChunkFromBlockCoords(var1);
         return var2.getBlockState(var1);
      }
   }

   public boolean b() {
      return this.skylightSubtracted < 4;
   }

   public MovingObjectPosition rayTraceBlocks(Vec3 var1, Vec3 var2) {
      return this.rayTraceBlocks(var1, var2, false, false, false);
   }

   public MovingObjectPosition rayTraceBlocks(Vec3 var1, Vec3 var2, boolean var3) {
      return this.rayTraceBlocks(var1, var2, var3, false, false);
   }

   public MovingObjectPosition rayTraceBlocks(Vec3 var1, Vec3 var2, boolean var3, boolean var4, boolean var5) {
      if (!Double.isNaN(var1.xCoord) && !Double.isNaN(var1.yCoord) && !Double.isNaN(var1.zCoord)) {
         if (!Double.isNaN(var2.xCoord) && !Double.isNaN(var2.yCoord) && !Double.isNaN(var2.zCoord)) {
            int var7 = MathHelper.floorDouble(var2.xCoord);
            int var8 = MathHelper.floorDouble(var2.yCoord);
            int var9 = MathHelper.floorDouble(var2.zCoord);
            int var10 = MathHelper.floorDouble(var1.xCoord);
            int var11 = MathHelper.floorDouble(var1.yCoord);
            int var12 = MathHelper.floorDouble(var1.zCoord);
            BlockPos var13 = new BlockPos(var10, var11, var12);
            IBlockState var14 = this.getBlockState(var13);
            Block var15 = var14.getBlock();
            if ((!var4 || var15.getCollisionBoundingBox(this, var13, var14) != null) && var15.canCollideCheck(var14, var3)) {
               MovingObjectPosition var16 = var15.collisionRayTrace(this, var13, var1, var2);
               if (var16 != null) {
                  return var16;
               }
            }

            MovingObjectPosition var44 = null;
            int var17 = 200;

            while(var17-- >= 0) {
               if (Double.isNaN(var1.xCoord) || Double.isNaN(var1.yCoord) || Double.isNaN(var1.zCoord)) {
                  return null;
               }

               if (var10 == var7 && var11 == var8 && var12 == var9) {
                  return var5 ? var44 : null;
               }

               boolean var18 = true;
               boolean var19 = true;
               boolean var20 = true;
               double var21 = (double)999.0F;
               double var23 = (double)999.0F;
               double var25 = (double)999.0F;
               if (var7 > var10) {
                  var21 = (double)var10 + (double)1.0F;
               } else if (var7 < var10) {
                  var21 = (double)var10 + (double)0.0F;
               } else {
                  var18 = false;
               }

               if (var8 > var11) {
                  var23 = (double)var11 + (double)1.0F;
               } else if (var8 < var11) {
                  var23 = (double)var11 + (double)0.0F;
               } else {
                  var19 = false;
               }

               if (var9 > var12) {
                  var25 = (double)var12 + (double)1.0F;
               } else if (var9 < var12) {
                  var25 = (double)var12 + (double)0.0F;
               } else {
                  var20 = false;
               }

               double var27 = (double)999.0F;
               double var29 = (double)999.0F;
               double var31 = (double)999.0F;
               double var33 = var2.xCoord - var1.xCoord;
               double var35 = var2.yCoord - var1.yCoord;
               double var37 = var2.zCoord - var1.zCoord;
               if (var18) {
                  var27 = (var21 - var1.xCoord) / var33;
               }

               if (var19) {
                  var29 = (var23 - var1.yCoord) / var35;
               }

               if (var20) {
                  var31 = (var25 - var1.zCoord) / var37;
               }

               if (var27 == (double)-0.0F) {
                  var27 = -1.0E-4;
               }

               if (var29 == (double)-0.0F) {
                  var29 = -1.0E-4;
               }

               if (var31 == (double)-0.0F) {
                  var31 = -1.0E-4;
               }

               EnumFacing var39;
               if (var27 < var29 && var27 < var31) {
                  var39 = var7 > var10 ? EnumFacing.WEST : EnumFacing.EAST;
                  var1 = new Vec3(var21, var1.yCoord + var35 * var27, var1.zCoord + var37 * var27);
               } else if (var29 < var31) {
                  var39 = var8 > var11 ? EnumFacing.DOWN : EnumFacing.UP;
                  var1 = new Vec3(var1.xCoord + var33 * var29, var23, var1.zCoord + var37 * var29);
               } else {
                  var39 = var9 > var12 ? EnumFacing.NORTH : EnumFacing.SOUTH;
                  var1 = new Vec3(var1.xCoord + var33 * var31, var1.yCoord + var35 * var31, var25);
               }

               var10 = MathHelper.floorDouble(var1.xCoord) - (var39 == EnumFacing.EAST ? 1 : 0);
               var11 = MathHelper.floorDouble(var1.yCoord) - (var39 == EnumFacing.UP ? 1 : 0);
               var12 = MathHelper.floorDouble(var1.zCoord) - (var39 == EnumFacing.SOUTH ? 1 : 0);
               var13 = new BlockPos(var10, var11, var12);
               IBlockState var40 = this.getBlockState(var13);
               Block var41 = var40.getBlock();
               if (!var4 || var41.getCollisionBoundingBox(this, var13, var40) != null) {
                  if (var41.canCollideCheck(var40, var3)) {
                     MovingObjectPosition var42 = var41.collisionRayTrace(this, var13, var1, var2);
                     if (var42 != null) {
                        return var42;
                     }
                  } else {
                     var44 = new MovingObjectPosition(MovingObjectPosition$MovingObjectType.MISS, var1, var39, var13);
                  }
               }
            }

            return var5 ? var44 : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public MovingObjectPosition t(Vec3 var1, Vec3 var2, int var3) {
      boolean var5 = false;
      if (!Double.isNaN(var1.xCoord) && !Double.isNaN(var1.yCoord) && !Double.isNaN(var1.zCoord)) {
         if (!Double.isNaN(var2.xCoord) && !Double.isNaN(var2.yCoord) && !Double.isNaN(var2.zCoord)) {
            int var7 = MathHelper.floorDouble(var2.xCoord);
            int var8 = MathHelper.floorDouble(var2.yCoord);
            int var9 = MathHelper.floorDouble(var2.zCoord);
            int var10 = MathHelper.floorDouble(var1.xCoord);
            int var11 = MathHelper.floorDouble(var1.yCoord);
            int var12 = MathHelper.floorDouble(var1.zCoord);
            BlockPos var13 = new BlockPos(var10, var11, var12);
            IBlockState var14 = this.getBlockState(var13);
            Block var15 = var14.getBlock();
            int var16 = 0;
            if (var15.getCollisionBoundingBox(this, var13, var14) != null && var15.canCollideCheck(var14, var5)) {
               MovingObjectPosition var17 = var15.collisionRayTrace(this, var13, var1, var2);
               if (var17 != null) {
                  boolean var18 = true;
                  if (var17.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
                     Block[] var19 = new Block[]{Blocks.stained_glass_pane, Blocks.glass_pane, Blocks.iron_bars, Blocks.oak_fence, Blocks.coal_ore, Blocks.emerald_ore, Blocks.iron_ore, Blocks.diamond_ore, Blocks.barrier};
                     Block var20 = this.getBlockState(var17.getBlockPos()).getBlock();

                     for(Block var24 : var19) {
                        if (var20 == var24) {
                           var18 = false;
                           break;
                        }
                     }

                     Block[] var59 = new Block[]{Blocks.wooden_slab, Blocks.acacia_stairs, Blocks.oak_stairs, Blocks.planks, Blocks.double_wooden_slab, Blocks.birch_stairs, Blocks.dark_oak_stairs, Blocks.spruce_stairs, Blocks.jungle_stairs, Blocks.log, Blocks.log2};
                     if (var18) {
                        for(Block var25 : var59) {
                           if (var20 == var25) {
                              ++var16;
                              var18 = false;
                              break;
                           }
                        }
                     }
                  }

                  if (var18) {
                     return var17;
                  }
               }
            }

            MovingObjectPosition var53 = null;
            int var54 = 200;

            while(var54-- >= 0) {
               if (Double.isNaN(var1.xCoord) || Double.isNaN(var1.yCoord) || Double.isNaN(var1.zCoord)) {
                  return null;
               }

               if (var10 == var7 && var11 == var8 && var12 == var9) {
                  return null;
               }

               boolean var55 = true;
               boolean var57 = true;
               boolean var60 = true;
               double var63 = (double)999.0F;
               double var68 = (double)999.0F;
               double var26 = (double)999.0F;
               if (var7 > var10) {
                  var63 = (double)var10 + (double)1.0F;
               } else if (var7 < var10) {
                  var63 = (double)var10 + (double)0.0F;
               } else {
                  var55 = false;
               }

               if (var8 > var11) {
                  var68 = (double)var11 + (double)1.0F;
               } else if (var8 < var11) {
                  var68 = (double)var11 + (double)0.0F;
               } else {
                  var57 = false;
               }

               if (var9 > var12) {
                  var26 = (double)var12 + (double)1.0F;
               } else if (var9 < var12) {
                  var26 = (double)var12 + (double)0.0F;
               } else {
                  var60 = false;
               }

               double var28 = (double)999.0F;
               double var30 = (double)999.0F;
               double var32 = (double)999.0F;
               double var34 = var2.xCoord - var1.xCoord;
               double var36 = var2.yCoord - var1.yCoord;
               double var38 = var2.zCoord - var1.zCoord;
               if (var55) {
                  var28 = (var63 - var1.xCoord) / var34;
               }

               if (var57) {
                  var30 = (var68 - var1.yCoord) / var36;
               }

               if (var60) {
                  var32 = (var26 - var1.zCoord) / var38;
               }

               if (var28 == (double)-0.0F) {
                  var28 = -1.0E-4;
               }

               if (var30 == (double)-0.0F) {
                  var30 = -1.0E-4;
               }

               if (var32 == (double)-0.0F) {
                  var32 = -1.0E-4;
               }

               EnumFacing var40;
               if (var28 < var30 && var28 < var32) {
                  var40 = var7 > var10 ? EnumFacing.WEST : EnumFacing.EAST;
                  var1 = new Vec3(var63, var1.yCoord + var36 * var28, var1.zCoord + var38 * var28);
               } else if (var30 < var32) {
                  var40 = var8 > var11 ? EnumFacing.DOWN : EnumFacing.UP;
                  var1 = new Vec3(var1.xCoord + var34 * var30, var68, var1.zCoord + var38 * var30);
               } else {
                  var40 = var9 > var12 ? EnumFacing.NORTH : EnumFacing.SOUTH;
                  var1 = new Vec3(var1.xCoord + var34 * var32, var1.yCoord + var36 * var32, var26);
               }

               var10 = MathHelper.floorDouble(var1.xCoord) - (var40 == EnumFacing.EAST ? 1 : 0);
               var11 = MathHelper.floorDouble(var1.yCoord) - (var40 == EnumFacing.UP ? 1 : 0);
               var12 = MathHelper.floorDouble(var1.zCoord) - (var40 == EnumFacing.SOUTH ? 1 : 0);
               var13 = new BlockPos(var10, var11, var12);
               IBlockState var41 = this.getBlockState(var13);
               Block var42 = var41.getBlock();
               if (var42.getCollisionBoundingBox(this, var13, var41) != null) {
                  if (var42.canCollideCheck(var41, var5)) {
                     MovingObjectPosition var43 = var42.collisionRayTrace(this, var13, var1, var2);
                     boolean var44 = true;
                     if (var43 != null) {
                        if (var43.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
                           Block[] var45 = new Block[]{Blocks.stained_glass_pane, Blocks.glass_pane, Blocks.iron_bars, Blocks.oak_fence, Blocks.coal_ore, Blocks.emerald_ore, Blocks.iron_ore, Blocks.diamond_ore, Blocks.barrier};
                           Block var46 = this.getBlockState(var43.getBlockPos()).getBlock();

                           for(Block var50 : var45) {
                              if (var46 == var50) {
                                 var44 = false;
                                 break;
                              }
                           }

                           Block[] var70 = new Block[]{Blocks.wooden_slab, Blocks.acacia_stairs, Blocks.oak_stairs, Blocks.planks, Blocks.double_wooden_slab, Blocks.birch_stairs, Blocks.dark_oak_stairs, Blocks.spruce_stairs, Blocks.jungle_stairs, Blocks.log, Blocks.log2};
                           if (var44) {
                              for(Block var51 : var70) {
                                 if (var46 == var51) {
                                    ++var16;
                                    var44 = false;
                                    break;
                                 }
                              }
                           }
                        }

                        if (var44 || var16 > var3) {
                           return var43;
                        }
                     }
                  } else {
                     var53 = new MovingObjectPosition(MovingObjectPosition$MovingObjectType.MISS, var1, var40, var13);
                  }
               }
            }

            if (var53.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
               Block[] var56 = new Block[]{Blocks.stained_glass_pane, Blocks.glass_pane, Blocks.iron_bars, Blocks.oak_fence, Blocks.coal_ore, Blocks.emerald_ore, Blocks.iron_ore, Blocks.diamond_ore, Blocks.barrier};
               Block var58 = this.getBlockState(var53.getBlockPos()).getBlock();

               for(Block var69 : var56) {
                  if (var58 == var69) {
                  }
               }
            }

            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public MovingObjectPosition r(Vec3 var1, Vec3 var2, Block[] var3) {
      boolean var5 = false;
      if (!Double.isNaN(var1.xCoord) && !Double.isNaN(var1.yCoord) && !Double.isNaN(var1.zCoord)) {
         if (!Double.isNaN(var2.xCoord) && !Double.isNaN(var2.yCoord) && !Double.isNaN(var2.zCoord)) {
            int var7 = MathHelper.floorDouble(var2.xCoord);
            int var8 = MathHelper.floorDouble(var2.yCoord);
            int var9 = MathHelper.floorDouble(var2.zCoord);
            int var10 = MathHelper.floorDouble(var1.xCoord);
            int var11 = MathHelper.floorDouble(var1.yCoord);
            int var12 = MathHelper.floorDouble(var1.zCoord);
            BlockPos var13 = new BlockPos(var10, var11, var12);
            IBlockState var14 = this.getBlockState(var13);
            Block var15 = var14.getBlock();
            boolean var16 = false;
            if (var15.getCollisionBoundingBox(this, var13, var14) != null && var15.canCollideCheck(var14, var5)) {
               MovingObjectPosition var17 = var15.collisionRayTrace(this, var13, var1, var2);
               if (var17 != null) {
                  boolean var18 = true;
                  if (var17.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
                     Block var19 = this.getBlockState(var17.getBlockPos()).getBlock();
                     int var21 = var3.length;
                     int var22 = 0;
                     if (var22 < var21) {
                        Block var23 = var3[var22];
                        if (var19 == var23) {
                           var18 = false;
                        }

                        ++var22;
                     }
                  }

                  if (var18) {
                     return var17;
                  }
               }
            }

            boolean var55 = false;
            int var56 = 200;
            if (var56-- >= 0) {
               if (Double.isNaN(var1.xCoord) || Double.isNaN(var1.yCoord) || Double.isNaN(var1.zCoord)) {
                  return null;
               }

               if (var10 == var7 && var11 == var8 && var12 == var9) {
                  return null;
               }

               boolean var58 = true;
               boolean var20 = true;
               boolean var61 = true;
               double var64 = (double)999.0F;
               double var24 = (double)999.0F;
               double var26 = (double)999.0F;
               if (var7 > var10) {
                  var64 = (double)var10 + (double)1.0F;
               }

               if (var7 < var10) {
                  var64 = (double)var10 + (double)0.0F;
               }

               var58 = false;
               if (var8 > var11) {
                  var24 = (double)var11 + (double)1.0F;
               }

               if (var8 < var11) {
                  var24 = (double)var11 + (double)0.0F;
               }

               var20 = false;
               if (var9 > var12) {
                  var26 = (double)var12 + (double)1.0F;
               }

               if (var9 < var12) {
                  var26 = (double)var12 + (double)0.0F;
               }

               var61 = false;
               double var28 = (double)999.0F;
               double var30 = (double)999.0F;
               double var32 = (double)999.0F;
               double var34 = var2.xCoord - var1.xCoord;
               double var36 = var2.yCoord - var1.yCoord;
               double var38 = var2.zCoord - var1.zCoord;
               if (var58) {
                  var28 = (var64 - var1.xCoord) / var34;
               }

               if (var20) {
                  var30 = (var24 - var1.yCoord) / var36;
               }

               if (var61) {
                  var32 = (var26 - var1.zCoord) / var38;
               }

               if (var28 == (double)-0.0F) {
                  var28 = -1.0E-4;
               }

               if (var30 == (double)-0.0F) {
                  var30 = -1.0E-4;
               }

               if (var32 == (double)-0.0F) {
                  var32 = -1.0E-4;
               }

               if (var28 < var30 && var28 < var32) {
                  EnumFacing var66 = var7 > var10 ? EnumFacing.WEST : EnumFacing.EAST;
                  var1 = new Vec3(var64, var1.yCoord + var36 * var28, var1.zCoord + var38 * var28);
               }

               if (var30 < var32) {
                  EnumFacing var67 = var8 > var11 ? EnumFacing.DOWN : EnumFacing.UP;
                  var1 = new Vec3(var1.xCoord + var34 * var30, var24, var1.zCoord + var38 * var30);
               }

               EnumFacing var40 = var9 > var12 ? EnumFacing.NORTH : EnumFacing.SOUTH;
               var1 = new Vec3(var1.xCoord + var34 * var32, var1.yCoord + var36 * var32, var26);
               var10 = MathHelper.floorDouble(var1.xCoord) - (var40 == EnumFacing.EAST ? 1 : 0);
               var11 = MathHelper.floorDouble(var1.yCoord) - (var40 == EnumFacing.UP ? 1 : 0);
               var12 = MathHelper.floorDouble(var1.zCoord) - (var40 == EnumFacing.SOUTH ? 1 : 0);
               var13 = new BlockPos(var10, var11, var12);
               IBlockState var41 = this.getBlockState(var13);
               Block var42 = var41.getBlock();
               if (var42.getCollisionBoundingBox(this, var13, var41) != null) {
                  if (var42.canCollideCheck(var41, var5)) {
                     MovingObjectPosition var43 = var42.collisionRayTrace(this, var13, var1, var2);
                     boolean var44 = true;
                     if (var43 != null) {
                        if (var43.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
                           Block var45 = this.getBlockState(var43.getBlockPos()).getBlock();
                           int var47 = var3.length;
                           int var48 = 0;
                           if (var48 < var47) {
                              Block var49 = var3[var48];
                              if (var45 == var49) {
                                 var44 = false;
                              }

                              ++var48;
                           }
                        }

                        if (var44) {
                           return var43;
                        }
                     }
                  }

                  new MovingObjectPosition(MovingObjectPosition$MovingObjectType.MISS, var1, var40, var13);
               }
            }

            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public MovingObjectPosition L(Vec3 var1, Vec3 var2, BlockPos var3) {
      boolean var5 = false;
      if (!Double.isNaN(var1.xCoord) && !Double.isNaN(var1.yCoord) && !Double.isNaN(var1.zCoord)) {
         if (!Double.isNaN(var2.xCoord) && !Double.isNaN(var2.yCoord) && !Double.isNaN(var2.zCoord)) {
            int var6 = MathHelper.floorDouble(var2.xCoord);
            int var7 = MathHelper.floorDouble(var2.yCoord);
            int var8 = MathHelper.floorDouble(var2.zCoord);
            int var9 = MathHelper.floorDouble(var1.xCoord);
            int var10 = MathHelper.floorDouble(var1.yCoord);
            int var11 = MathHelper.floorDouble(var1.zCoord);
            BlockPos var12 = new BlockPos(var9, var10, var11);
            IBlockState var13 = this.getBlockState(var12);
            Block var14 = var13.getBlock();
            if (var14.canCollideCheck(var13, var5)) {
               MovingObjectPosition var15 = var14.collisionRayTrace(this, var12, var1, var2);
               if (var15 != null) {
                  boolean var16 = true;
                  if (var15.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK && !var15.getBlockPos().equals(var3)) {
                     var16 = false;
                  }

                  if (var16) {
                     return var15;
                  }
               }
            }

            int var47 = 200;
            if (var47-- >= 0) {
               if (Double.isNaN(var1.xCoord) || Double.isNaN(var1.yCoord) || Double.isNaN(var1.zCoord)) {
                  return null;
               }

               if (var9 == var6 && var10 == var7 && var11 == var8) {
                  return null;
               }

               boolean var49 = true;
               boolean var17 = true;
               boolean var18 = true;
               double var19 = (double)999.0F;
               double var21 = (double)999.0F;
               double var23 = (double)999.0F;
               if (var6 > var9) {
                  var19 = (double)var9 + (double)1.0F;
               }

               if (var6 < var9) {
                  var19 = (double)var9 + (double)0.0F;
               }

               var49 = false;
               if (var7 > var10) {
                  var21 = (double)var10 + (double)1.0F;
               }

               if (var7 < var10) {
                  var21 = (double)var10 + (double)0.0F;
               }

               var17 = false;
               if (var8 > var11) {
                  var23 = (double)var11 + (double)1.0F;
               }

               if (var8 < var11) {
                  var23 = (double)var11 + (double)0.0F;
               }

               var18 = false;
               double var25 = (double)999.0F;
               double var27 = (double)999.0F;
               double var29 = (double)999.0F;
               double var31 = var2.xCoord - var1.xCoord;
               double var33 = var2.yCoord - var1.yCoord;
               double var35 = var2.zCoord - var1.zCoord;
               if (var49) {
                  var25 = (var19 - var1.xCoord) / var31;
               }

               if (var17) {
                  var27 = (var21 - var1.yCoord) / var33;
               }

               if (var18) {
                  var29 = (var23 - var1.zCoord) / var35;
               }

               if (var25 == (double)-0.0F) {
                  var25 = -1.0E-4;
               }

               if (var27 == (double)-0.0F) {
                  var27 = -1.0E-4;
               }

               if (var29 == (double)-0.0F) {
                  var29 = -1.0E-4;
               }

               if (var25 < var27 && var25 < var29) {
                  EnumFacing var53 = var6 > var9 ? EnumFacing.WEST : EnumFacing.EAST;
                  var1 = new Vec3(var19, var1.yCoord + var33 * var25, var1.zCoord + var35 * var25);
               }

               if (var27 < var29) {
                  EnumFacing var54 = var7 > var10 ? EnumFacing.DOWN : EnumFacing.UP;
                  var1 = new Vec3(var1.xCoord + var31 * var27, var21, var1.zCoord + var35 * var27);
               }

               EnumFacing var37 = var8 > var11 ? EnumFacing.NORTH : EnumFacing.SOUTH;
               var1 = new Vec3(var1.xCoord + var31 * var29, var1.yCoord + var33 * var29, var23);
               var9 = MathHelper.floorDouble(var1.xCoord) - (var37 == EnumFacing.EAST ? 1 : 0);
               var10 = MathHelper.floorDouble(var1.yCoord) - (var37 == EnumFacing.UP ? 1 : 0);
               var11 = MathHelper.floorDouble(var1.zCoord) - (var37 == EnumFacing.SOUTH ? 1 : 0);
               var12 = new BlockPos(var9, var10, var11);
               IBlockState var38 = this.getBlockState(var12);
               Block var39 = var38.getBlock();
               if (var39.canCollideCheck(var38, var5)) {
                  MovingObjectPosition var40 = var39.collisionRayTrace(this, var12, var1, var2);
                  boolean var41 = true;
                  if (var40 != null) {
                     if (var40.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK && !var40.getBlockPos().equals(var3)) {
                        var41 = false;
                     }

                     if (var41) {
                        return var40;
                     }
                  }
               }
            }

            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public void playSoundAtEntity(Entity var1, String var2, float var3, float var4) {
      for(int var6 = 0; var6 < this.worldAccesses.size(); ++var6) {
         ((IWorldAccess)this.worldAccesses.get(var6)).playSound(var2, var1.posX, var1.posY, var1.posZ, var3, var4);
      }

   }

   public void playSoundToNearExcept(EntityPlayer var1, String var2, float var3, float var4) {
      int var6 = 0;
      if (var6 < this.worldAccesses.size()) {
         ((IWorldAccess)this.worldAccesses.get(var6)).playSoundToNearExcept(var1, var2, var1.posX, var1.posY, var1.posZ, var3, var4);
         ++var6;
      }

   }

   public void playSoundEffect(double var1, double var3, double var5, String var7, float var8, float var9) {
      for(int var11 = 0; var11 < this.worldAccesses.size(); ++var11) {
         ((IWorldAccess)this.worldAccesses.get(var11)).playSound(var7, var1, var3, var5, var8, var9);
      }

   }

   public void playSound(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10) {
   }

   public void playRecord(BlockPos var1, String var2) {
      int var4 = 0;
      if (var4 < this.worldAccesses.size()) {
         ((IWorldAccess)this.worldAccesses.get(var4)).playRecord(var2, var1);
         ++var4;
      }

   }

   public void spawnParticle(EnumParticleTypes var1, double var2, double var4, double var6, double var8, double var10, double var12, int[] var14) {
      this.spawnParticle(var1.U(), var1.getShouldIgnoreRange(), var2, var4, var6, var8, var10, var12, var14);
   }

   public void spawnParticle(EnumParticleTypes var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int[] var15) {
      this.spawnParticle(var1.U(), var1.getShouldIgnoreRange() | var2, var3, var5, var7, var9, var11, var13, var15);
   }

   public void spawnParticle(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int[] var15) {
      int var17 = 0;
      if (var17 < this.worldAccesses.size()) {
         ((IWorldAccess)this.worldAccesses.get(var17)).spawnParticle(var1, var2, var3, var5, var7, var9, var11, var13, var15);
         ++var17;
      }

   }

   public boolean addWeatherEffect(Entity var1) {
      this.weatherEffects.add(var1);
      return true;
   }

   public boolean spawnEntityInWorld(Entity var1) {
      int var2 = MathHelper.floorDouble(var1.posX / (double)16.0F);
      int var3 = MathHelper.floorDouble(var1.posZ / (double)16.0F);
      boolean var4 = var1.forceSpawn;
      if (var1 instanceof EntityPlayer) {
         var4 = true;
      }

      if (!var4 && !this.isChunkLoaded(var2, var3, true)) {
         return false;
      } else {
         if (var1 instanceof EntityPlayer) {
            EntityPlayer var5 = (EntityPlayer)var1;
            this.playerEntities.add(var5);
            this.updateAllPlayersSleepingFlag();
         }

         this.getChunkFromChunkCoords(var2, var3).addEntity(var1);
         this.loadedEntityList.add(var1);
         this.onEntityAdded(var1);
         return true;
      }
   }

   public void onEntityAdded(Entity var1) {
      int var3 = 0;
      if (var3 < this.worldAccesses.size()) {
         ((IWorldAccess)this.worldAccesses.get(var3)).onEntityAdded(var1);
         ++var3;
      }

   }

   public void onEntityRemoved(Entity var1) {
      int var3 = 0;
      if (var3 < this.worldAccesses.size()) {
         ((IWorldAccess)this.worldAccesses.get(var3)).onEntityRemoved(var1);
         ++var3;
      }

   }

   public void removeEntity(Entity var1) {
      if (var1.riddenByEntity != null) {
         var1.riddenByEntity.mountEntity((Entity)null);
      }

      if (var1.ridingEntity != null) {
         var1.mountEntity((Entity)null);
      }

      var1.setDead();
      if (var1 instanceof EntityPlayer) {
         this.playerEntities.remove(var1);
         this.updateAllPlayersSleepingFlag();
         this.onEntityRemoved(var1);
      }

   }

   public void removePlayerEntityDangerously(Entity var1) {
      var1.setDead();
      if (var1 instanceof EntityPlayer) {
         this.playerEntities.remove(var1);
         this.updateAllPlayersSleepingFlag();
      }

      int var2 = var1.chunkCoordX;
      int var3 = var1.chunkCoordZ;
      if (var1.addedToChunk && this.isChunkLoaded(var2, var3, true)) {
         this.getChunkFromChunkCoords(var2, var3).removeEntity(var1);
      }

      this.loadedEntityList.remove(var1);
      this.onEntityRemoved(var1);
   }

   public void addWorldAccess(IWorldAccess var1) {
      this.worldAccesses.add(var1);
   }

   public void removeWorldAccess(IWorldAccess var1) {
      this.worldAccesses.remove(var1);
   }

   public List getCollidingBoundingBoxes(Entity var1, AxisAlignedBB var2) {
      ArrayList var4 = Lists.newArrayList();
      int var5 = MathHelper.floorDouble(var2.minX);
      int var6 = MathHelper.floorDouble(var2.maxX + (double)1.0F);
      int var7 = MathHelper.floorDouble(var2.minY);
      int var8 = MathHelper.floorDouble(var2.maxY + (double)1.0F);
      int var9 = MathHelper.floorDouble(var2.minZ);
      int var10 = MathHelper.floorDouble(var2.maxZ + (double)1.0F);
      WorldBorder var11 = this.getWorldBorder();
      boolean var12 = var1.isOutsideBorder();
      boolean var13 = this.isInsideBorder(var11, var1);
      IBlockState var14 = Blocks.stone.getDefaultState();
      BlockPos$MutableBlockPos var15 = new BlockPos$MutableBlockPos();
      if (var5 < var6) {
         if (var9 < var10) {
            if (this.isBlockLoaded(var15.set(var5, 64, var9))) {
               int var18 = var7 - 1;
               if (var18 < var8) {
                  var15.set(var5, var18, var9);
                  if (var12 && var13) {
                     var1.setOutsideBorder(false);
                  }

                  if (!var12 && !var13) {
                     var1.setOutsideBorder(true);
                  }

                  IBlockState var19 = var14;
                  if (var11.contains((BlockPos)var15) || !var13) {
                     var19 = this.getBlockState(var15);
                  }

                  var19.getBlock().addCollisionBoxesToList(this, var15, var19, var2, var4, var1);
                  ++var18;
               }
            }

            int var17 = var9 + 1;
         }

         int var16 = var5 + 1;
      }

      double var21 = (double)0.25F;
      List var23 = this.getEntitiesWithinAABBExcludingEntity(var1, var2.p(var21, var21, var21));
      int var24 = 0;
      if (var24 < var23.size()) {
         if (var1.riddenByEntity != var23 && var1.ridingEntity != var23) {
            AxisAlignedBB var20 = ((Entity)var23.get(var24)).getCollisionBoundingBox();
            if (var20 != null && var20.intersectsWith(var2)) {
               var4.add(var20);
            }

            var20 = var1.getCollisionBox((Entity)var23.get(var24));
            if (var20 != null && var20.intersectsWith(var2)) {
               var4.add(var20);
            }
         }

         ++var24;
      }

      return var4;
   }

   public boolean isInsideBorder(WorldBorder var1, Entity var2) {
      double var4 = var1.v();
      double var6 = var1.y();
      double var8 = var1.T();
      double var10 = var1.U();
      if (var2.isOutsideBorder()) {
         ++var4;
         ++var6;
         --var8;
         --var10;
      }

      --var4;
      --var6;
      ++var8;
      ++var10;
      return var2.posX > var4 && var2.posX < var8 && var2.posZ > var6 && var2.posZ < var10;
   }

   public List getCollisionBoxes(AxisAlignedBB var1) {
      ArrayList var3 = Lists.newArrayList();
      int var4 = MathHelper.floorDouble(var1.minX);
      int var5 = MathHelper.floorDouble(var1.maxX + (double)1.0F);
      int var6 = MathHelper.floorDouble(var1.minY);
      int var7 = MathHelper.floorDouble(var1.maxY + (double)1.0F);
      int var8 = MathHelper.floorDouble(var1.minZ);
      int var9 = MathHelper.floorDouble(var1.maxZ + (double)1.0F);
      BlockPos$MutableBlockPos var10 = new BlockPos$MutableBlockPos();
      if (var4 < var5) {
         if (var8 < var9) {
            if (this.isBlockLoaded(var10.set(var4, 64, var8))) {
               int var13 = var6 - 1;
               if (var13 < var7) {
                  var10.set(var4, var13, var8);
                  if (var4 >= -30000000 && var4 < 30000000 && var8 >= -30000000 && var8 < 30000000) {
                     this.getBlockState(var10);
                  }

                  IBlockState var14 = Blocks.bedrock.getDefaultState();
                  var14.getBlock().addCollisionBoxesToList(this, var10, var14, var1, var3, (Entity)null);
                  ++var13;
               }
            }

            int var12 = var8 + 1;
         }

         int var11 = var4 + 1;
      }

      return var3;
   }

   public int r(float var1) {
      float var2 = this.getCelestialAngle(var1);
      float var3 = 1.0F - (MathHelper.cos(var2 * (float)Math.PI * 2.0F) * 2.0F + 0.5F);
      var3 = MathHelper.clamp_float(var3, 0.0F, 1.0F);
      var3 = 1.0F - var3;
      var3 = (float)((double)var3 * ((double)1.0F - (double)(this.getRainStrength(var1) * 5.0F) / (double)16.0F));
      var3 = (float)((double)var3 * ((double)1.0F - (double)(this.getThunderStrength(var1) * 5.0F) / (double)16.0F));
      var3 = 1.0F - var3;
      return (int)(var3 * 11.0F);
   }

   public float getSunBrightnessBody(float var1) {
      float var2 = this.getCelestialAngle(var1);
      float var3 = 1.0F - (MathHelper.cos(var2 * (float)Math.PI * 2.0F) * 2.0F + 0.2F);
      var3 = MathHelper.clamp_float(var3, 0.0F, 1.0F);
      var3 = 1.0F - var3;
      var3 = (float)((double)var3 * ((double)1.0F - (double)(this.getRainStrength(var1) * 5.0F) / (double)16.0F));
      var3 = (float)((double)var3 * ((double)1.0F - (double)(this.getThunderStrength(var1) * 5.0F) / (double)16.0F));
      return var3 * 0.8F + 0.2F;
   }

   public Vec3 getSkyColorBody(Entity var1, float var2) {
      float var4 = this.getCelestialAngle(var2);
      float var5 = MathHelper.cos(var4 * (float)Math.PI * 2.0F) * 2.0F + 0.5F;
      var5 = MathHelper.clamp_float(var5, 0.0F, 1.0F);
      int var6 = MathHelper.floorDouble(var1.posX);
      int var7 = MathHelper.floorDouble(var1.posY);
      int var8 = MathHelper.floorDouble(var1.posZ);
      BlockPos var9 = new BlockPos(var6, var7, var8);
      BiomeGenBase var10 = this.getBiomeGenForCoords(var9);
      float var11 = var10.getFloatTemperature(var9);
      int var12 = var10.getSkyColorByTemp(var11);
      float var13 = (float)(var12 >> 16 & 255) / 255.0F;
      float var14 = (float)(var12 >> 8 & 255) / 255.0F;
      float var15 = (float)(var12 & 255) / 255.0F;
      var13 *= var5;
      var14 *= var5;
      var15 *= var5;
      float var16 = this.getRainStrength(var2);
      if (var16 > 0.0F) {
         float var17 = (var13 * 0.3F + var14 * 0.59F + var15 * 0.11F) * 0.6F;
         float var18 = 1.0F - var16 * 0.75F;
         var13 = var13 * var18 + var17 * (1.0F - var18);
         var14 = var14 * var18 + var17 * (1.0F - var18);
         var15 = var15 * var18 + var17 * (1.0F - var18);
      }

      float var24 = this.getThunderStrength(var2);
      if (var24 > 0.0F) {
         float var25 = (var13 * 0.3F + var14 * 0.59F + var15 * 0.11F) * 0.2F;
         float var19 = 1.0F - var24 * 0.75F;
         var13 = var13 * var19 + var25 * (1.0F - var19);
         var14 = var14 * var19 + var25 * (1.0F - var19);
         var15 = var15 * var19 + var25 * (1.0F - var19);
      }

      if (this.lastLightningBolt > 0) {
         float var26 = (float)this.lastLightningBolt - var2;
         if (var26 > 1.0F) {
            var26 = 1.0F;
         }

         var26 *= 0.45F;
         var13 = var13 * (1.0F - var26) + 0.8F * var26;
         var14 = var14 * (1.0F - var26) + 0.8F * var26;
         var15 = var15 * (1.0F - var26) + 1.0F * var26;
      }

      return new Vec3((double)var13, (double)var14, (double)var15);
   }

   public float getCelestialAngle(float var1) {
      return this.provider.calculateCelestialAngle(this.worldInfo.getWorldTime(), var1);
   }

   public int getMoonPhase() {
      return this.provider.getMoonPhase(this.worldInfo.getWorldTime());
   }

   public float getCurrentMoonPhaseFactorBody() {
      return WorldProvider.moonPhaseFactors[this.provider.getMoonPhase(this.worldInfo.getWorldTime())];
   }

   public float getCelestialAngleRadians(float var1) {
      float var2 = this.getCelestialAngle(var1);
      return var2 * (float)Math.PI * 2.0F;
   }

   public Vec3 drawCloudsBody(float var1) {
      float var2 = this.getCelestialAngle(var1);
      float var3 = MathHelper.cos(var2 * (float)Math.PI * 2.0F) * 2.0F + 0.5F;
      var3 = MathHelper.clamp_float(var3, 0.0F, 1.0F);
      float var4 = (float)(this.cloudColour >> 16 & 255L) / 255.0F;
      float var5 = (float)(this.cloudColour >> 8 & 255L) / 255.0F;
      float var6 = (float)(this.cloudColour & 255L) / 255.0F;
      float var7 = this.getRainStrength(var1);
      if (var7 > 0.0F) {
         float var8 = (var4 * 0.3F + var5 * 0.59F + var6 * 0.11F) * 0.6F;
         float var9 = 1.0F - var7 * 0.95F;
         var4 = var4 * var9 + var8 * (1.0F - var9);
         var5 = var5 * var9 + var8 * (1.0F - var9);
         var6 = var6 * var9 + var8 * (1.0F - var9);
      }

      var4 *= var3 * 0.9F + 0.1F;
      var5 *= var3 * 0.9F + 0.1F;
      var6 *= var3 * 0.85F + 0.15F;
      float var15 = this.getThunderStrength(var1);
      if (var15 > 0.0F) {
         float var16 = (var4 * 0.3F + var5 * 0.59F + var6 * 0.11F) * 0.2F;
         float var10 = 1.0F - var15 * 0.95F;
         var4 = var4 * var10 + var16 * (1.0F - var10);
         var5 = var5 * var10 + var16 * (1.0F - var10);
         var6 = var6 * var10 + var16 * (1.0F - var10);
      }

      return new Vec3((double)var4, (double)var5, (double)var6);
   }

   public Vec3 getFogColor(float var1) {
      float var2 = this.getCelestialAngle(var1);
      return this.provider.getFogColor(var2, var1);
   }

   public BlockPos getPrecipitationHeight(BlockPos var1) {
      return this.getChunkFromBlockCoords(var1).getPrecipitationHeight(var1);
   }

   public BlockPos getTopSolidOrLiquidBlock(BlockPos var1) {
      Chunk var3 = this.getChunkFromBlockCoords(var1);

      BlockPos var4;
      BlockPos var5;
      for(var4 = new BlockPos(var1.getX(), var3.getTopFilledSegment() + 16, var1.getZ()); var4.getY() >= 0; var4 = var5) {
         var5 = var4.down();
         Material var6 = var3.getBlock(var5).getMaterial();
         if (var6.blocksMovement() && var6 != Material.leaves) {
            break;
         }
      }

      return var4;
   }

   public float getStarBrightnessBody(float var1) {
      float var2 = this.getCelestialAngle(var1);
      float var3 = 1.0F - (MathHelper.cos(var2 * (float)Math.PI * 2.0F) * 2.0F + 0.25F);
      var3 = MathHelper.clamp_float(var3, 0.0F, 1.0F);
      return var3 * var3 * 0.5F;
   }

   public void scheduleUpdate(BlockPos var1, Block var2, int var3) {
   }

   public void updateBlockTick(BlockPos var1, Block var2, int var3, int var4) {
   }

   public void scheduleBlockUpdate(BlockPos var1, Block var2, int var3, int var4) {
   }

   public void updateEntities() {
      this.theProfiler.startSection("entities");
      this.theProfiler.startSection("global");
      int var2 = 0;
      if (var2 < this.weatherEffects.size()) {
         Entity var3 = (Entity)this.weatherEffects.get(var2);

         try {
            ++var3.ticksExisted;
            var3.onUpdate();
         } catch (Throwable var10) {
            CrashReport var5 = CrashReport.makeCrashReport(var10, "Ticking entity");
            CrashReportCategory var6 = var5.makeCategory("Entity being ticked");
            if (var3 == null) {
               var6.addCrashSection("Entity", "~~NULL~~");
            }

            var3.addEntityCrashInfo(var6);
            throw new ReportedException(var5);
         }

         if (var3.isDead) {
            this.weatherEffects.remove(var2--);
         }

         ++var2;
      }

      this.theProfiler.endStartSection("remove");
      this.loadedEntityList.removeAll(this.unloadedEntityList);
      var2 = 0;
      if (var2 < this.unloadedEntityList.size()) {
         Entity var19 = (Entity)this.unloadedEntityList.get(var2);
         int var4 = var19.chunkCoordX;
         int var27 = var19.chunkCoordZ;
         if (var19.addedToChunk && this.isChunkLoaded(var4, var27, true)) {
            this.getChunkFromChunkCoords(var4, var27).removeEntity(var19);
         }

         ++var2;
      }

      var2 = 0;
      if (var2 < this.unloadedEntityList.size()) {
         this.onEntityRemoved((Entity)this.unloadedEntityList.get(var2));
         ++var2;
      }

      this.unloadedEntityList.clear();
      this.theProfiler.endStartSection("regular");
      var2 = 0;
      if (var2 < this.loadedEntityList.size()) {
         Entity var20 = (Entity)this.loadedEntityList.get(var2);
         if (var20.ridingEntity != null) {
            if (!var20.ridingEntity.isDead && var20.ridingEntity.riddenByEntity == var20) {
            }

            var20.ridingEntity.riddenByEntity = null;
            var20.ridingEntity = null;
         }

         this.theProfiler.startSection("tick");
         if (!var20.isDead) {
            try {
               this.updateEntity(var20);
            } catch (Throwable var9) {
               CrashReport var28 = CrashReport.makeCrashReport(var9, "Ticking entity");
               CrashReportCategory var30 = var28.makeCategory("Entity being ticked");
               var20.addEntityCrashInfo(var30);
               throw new ReportedException(var28);
            }
         }

         this.theProfiler.endSection();
         this.theProfiler.startSection("remove");
         if (var20.isDead) {
            int var24 = var20.chunkCoordX;
            int var29 = var20.chunkCoordZ;
            if (var20.addedToChunk && this.isChunkLoaded(var24, var29, true)) {
               this.getChunkFromChunkCoords(var24, var29).removeEntity(var20);
            }

            this.loadedEntityList.remove(var2--);
            this.onEntityRemoved(var20);
         }

         this.theProfiler.endSection();
         ++var2;
      }

      this.theProfiler.endStartSection("blockEntities");
      this.processingLoadedTiles = true;
      Iterator var18 = this.O.iterator();
      if (var18.hasNext()) {
         TileEntity var21 = (TileEntity)var18.next();
         if (!var21.isInvalid() && var21.hasWorldObj()) {
            BlockPos var25 = var21.getPos();
            if (this.isBlockLoaded(var25) && this.worldBorder.contains(var25)) {
               try {
                  ((ITickable)var21).update();
               } catch (Throwable var8) {
                  CrashReport var31 = CrashReport.makeCrashReport(var8, "Ticking block entity");
                  CrashReportCategory var7 = var31.makeCategory("Block entity being ticked");
                  var21.addInfoToCrashReport(var7);
                  throw new ReportedException(var31);
               }
            }
         }

         if (var21.isInvalid()) {
            var18.remove();
            this.c.remove(var21);
            if (this.isBlockLoaded(var21.getPos())) {
               this.getChunkFromBlockCoords(var21.getPos()).removeTileEntity(var21.getPos());
            }
         }
      }

      this.processingLoadedTiles = false;
      if (!this.tileEntitiesToBeRemoved.isEmpty()) {
         this.O.removeAll(this.tileEntitiesToBeRemoved);
         this.c.removeAll(this.tileEntitiesToBeRemoved);
         this.tileEntitiesToBeRemoved.clear();
      }

      this.theProfiler.endStartSection("pendingBlockEntities");
      if (!this.addedTileEntityList.isEmpty()) {
         int var22 = 0;
         if (var22 < this.addedTileEntityList.size()) {
            TileEntity var26 = (TileEntity)this.addedTileEntityList.get(var22);
            if (!var26.isInvalid()) {
               if (!this.c.contains(var26)) {
                  this.addTileEntity(var26);
               }

               if (this.isBlockLoaded(var26.getPos())) {
                  this.getChunkFromBlockCoords(var26.getPos()).addTileEntity(var26.getPos(), var26);
               }

               this.markBlockForUpdate(var26.getPos());
            }

            ++var22;
         }

         this.addedTileEntityList.clear();
      }

      this.theProfiler.endSection();
      this.theProfiler.endSection();
   }

   public boolean addTileEntity(TileEntity var1) {
      boolean var2 = this.c.add(var1);
      if (var2 && var1 instanceof ITickable) {
         this.O.add(var1);
      }

      return var2;
   }

   public void addTileEntities(Collection var1) {
      if (this.processingLoadedTiles) {
         this.addedTileEntityList.addAll(var1);
      } else {
         for(TileEntity var4 : client.util.DecompilerRuntime.<TileEntity>asIterable(var1)) {
            this.c.add(var4);
            if (var4 instanceof ITickable) {
               this.O.add(var4);
            }
         }
      }

   }

   public void updateEntity(Entity var1) {
      this.updateEntityWithOptionalForce(var1, true);
   }

   public void updateEntityWithOptionalForce(Entity var1, boolean var2) {
      int var4 = MathHelper.floorDouble(var1.posX);
      int var5 = MathHelper.floorDouble(var1.posZ);
      byte var6 = 32;
      if (!var2 || this.isAreaLoaded(var4 - var6, 0, var5 - var6, var4 + var6, 0, var5 + var6, true)) {
         var1.lastTickPosX = var1.posX;
         var1.lastTickPosY = var1.posY;
         var1.lastTickPosZ = var1.posZ;
         var1.prevRotationYaw = var1.rotationYaw;
         var1.prevRotationPitch = var1.rotationPitch;
         if (var2 && var1.addedToChunk) {
            ++var1.ticksExisted;
            if (var1.ridingEntity != null) {
               var1.updateRidden();
            } else {
               var1.onUpdate();
            }
         }

         this.theProfiler.startSection("chunkCheck");
         if (Double.isNaN(var1.posX) || Double.isInfinite(var1.posX)) {
            var1.posX = var1.lastTickPosX;
         }

         if (Double.isNaN(var1.posY) || Double.isInfinite(var1.posY)) {
            var1.posY = var1.lastTickPosY;
         }

         if (Double.isNaN(var1.posZ) || Double.isInfinite(var1.posZ)) {
            var1.posZ = var1.lastTickPosZ;
         }

         if (Double.isNaN((double)var1.rotationPitch) || Double.isInfinite((double)var1.rotationPitch)) {
            var1.rotationPitch = var1.prevRotationPitch;
         }

         if (Double.isNaN((double)var1.rotationYaw) || Double.isInfinite((double)var1.rotationYaw)) {
            var1.rotationYaw = var1.prevRotationYaw;
         }

         int var7 = MathHelper.floorDouble(var1.posX / (double)16.0F);
         int var8 = MathHelper.floorDouble(var1.posY / (double)16.0F);
         int var9 = MathHelper.floorDouble(var1.posZ / (double)16.0F);
         if (!var1.addedToChunk || var1.chunkCoordX != var7 || var1.chunkCoordY != var8 || var1.chunkCoordZ != var9) {
            if (var1.addedToChunk && this.isChunkLoaded(var1.chunkCoordX, var1.chunkCoordZ, true)) {
               this.getChunkFromChunkCoords(var1.chunkCoordX, var1.chunkCoordZ).removeEntityAtIndex(var1, var1.chunkCoordY);
            }

            if (this.isChunkLoaded(var7, var9, true)) {
               var1.addedToChunk = true;
               this.getChunkFromChunkCoords(var7, var9).addEntity(var1);
            } else {
               var1.addedToChunk = false;
            }
         }

         this.theProfiler.endSection();
         if (var2 && var1.addedToChunk && var1.riddenByEntity != null) {
            if (!var1.riddenByEntity.isDead && var1.riddenByEntity.ridingEntity == var1) {
               this.updateEntity(var1.riddenByEntity);
            } else {
               var1.riddenByEntity.ridingEntity = null;
               var1.riddenByEntity = null;
            }
         }
      }

   }

   public boolean checkNoEntityCollision(AxisAlignedBB var1) {
      return this.checkNoEntityCollision(var1, (Entity)null);
   }

   public boolean checkNoEntityCollision(AxisAlignedBB var1, Entity var2) {
      List var4 = this.getEntitiesWithinAABBExcludingEntity((Entity)null, var1);
      int var5 = 0;
      if (var5 < var4.size()) {
         Entity var6 = (Entity)var4.get(var5);
         if (!var6.isDead && var6.preventEntitySpawning && var6 != var2 && (var2 == null || var2.ridingEntity != var6 && var2.riddenByEntity != var6)) {
            return false;
         }

         ++var5;
      }

      return true;
   }

   public boolean x(AxisAlignedBB var1) {
      int var3 = MathHelper.floorDouble(var1.minX);
      int var4 = MathHelper.floorDouble(var1.maxX);
      int var5 = MathHelper.floorDouble(var1.minY);
      int var6 = MathHelper.floorDouble(var1.maxY);
      int var7 = MathHelper.floorDouble(var1.minZ);
      int var8 = MathHelper.floorDouble(var1.maxZ);
      BlockPos$MutableBlockPos var9 = new BlockPos$MutableBlockPos();
      if (var3 <= var4) {
         if (var5 <= var6) {
            if (var7 <= var8) {
               Block var13 = this.getBlockState(var9.set(var3, var5, var7)).getBlock();
               if (var13.getMaterial() != Material.air) {
                  return true;
               }

               int var12 = var7 + 1;
            }

            int var11 = var5 + 1;
         }

         int var10 = var3 + 1;
      }

      return false;
   }

   public boolean isAnyLiquid(AxisAlignedBB var1) {
      int var3 = MathHelper.floorDouble(var1.minX);
      int var4 = MathHelper.floorDouble(var1.maxX);
      int var5 = MathHelper.floorDouble(var1.minY);
      int var6 = MathHelper.floorDouble(var1.maxY);
      int var7 = MathHelper.floorDouble(var1.minZ);
      int var8 = MathHelper.floorDouble(var1.maxZ);
      BlockPos$MutableBlockPos var9 = new BlockPos$MutableBlockPos();
      if (var3 <= var4) {
         if (var5 <= var6) {
            if (var7 <= var8) {
               Block var13 = this.getBlockState(var9.set(var3, var5, var7)).getBlock();
               if (var13.getMaterial().isLiquid()) {
                  return true;
               }

               int var12 = var7 + 1;
            }

            int var11 = var5 + 1;
         }

         int var10 = var3 + 1;
      }

      return false;
   }

   public boolean isFlammableWithin(AxisAlignedBB var1) {
      int var3 = MathHelper.floorDouble(var1.minX);
      int var4 = MathHelper.floorDouble(var1.maxX + (double)1.0F);
      int var5 = MathHelper.floorDouble(var1.minY);
      int var6 = MathHelper.floorDouble(var1.maxY + (double)1.0F);
      int var7 = MathHelper.floorDouble(var1.minZ);
      int var8 = MathHelper.floorDouble(var1.maxZ + (double)1.0F);
      if (this.isAreaLoaded(var3, var5, var7, var4, var6, var8, true)) {
         BlockPos$MutableBlockPos var9 = new BlockPos$MutableBlockPos();

         for(int var10 = var3; var10 < var4; ++var10) {
            for(int var11 = var5; var11 < var6; ++var11) {
               for(int var12 = var7; var12 < var8; ++var12) {
                  Block var13 = this.getBlockState(var9.set(var10, var11, var12)).getBlock();
                  if (var13 == Blocks.fire || var13 == Blocks.flowing_lava || var13 == Blocks.lava) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean handleMaterialAcceleration(AxisAlignedBB var1, Material var2, Entity var3) {
      boolean var5 = ProtocolVersionUtil.isAtLeast1_13();
      int var6 = MathHelper.floorDouble(var1.minX);
      int var7 = this.U(var5, var1.maxX);
      int var8 = MathHelper.floorDouble(var1.minY);
      int var9 = this.U(var5, var1.maxY);
      int var10 = MathHelper.floorDouble(var1.minZ);
      int var11 = this.U(var5, var1.maxZ);
      if (!this.isAreaLoaded(var6, var8, var10, var7, var9, var11, true)) {
         return false;
      } else {
         double var12 = (double)0.0F;
         boolean var14 = var3.isPushedByWater();
         int var15 = 0;
         boolean var16 = false;
         Vec3 var17 = new Vec3((double)0.0F, (double)0.0F, (double)0.0F);
         BlockPos$MutableBlockPos var18 = new BlockPos$MutableBlockPos();

         for(int var19 = var6; var19 < var7; ++var19) {
            for(int var20 = var8; var20 < var9; ++var20) {
               for(int var21 = var10; var21 < var11; ++var21) {
                  var18.set(var19, var20, var21);
                  IBlockState var22 = this.getBlockState(var18);
                  Block var23 = var22.getBlock();
                  if (var5) {
                     if (var23.getMaterial() == var2) {
                        double var24 = (double)((float)var20 + this.d(var18, var2));
                        if (var24 >= var1.minY) {
                           var16 = true;
                           var12 = Math.max(var24 - var1.minY, var12);
                           if (var14) {
                              Vec3 var26 = this.t((Block)var23, (BlockPos)var18);
                              if (var12 < 0.4) {
                                 var26 = this.y(var26, var12);
                              }

                              var17 = var17.add(var26);
                              ++var15;
                           }
                        }
                     }
                  } else if (var23.getMaterial() == var2) {
                     double var31 = (double)((float)(var20 + 1) - BlockLiquid.getLiquidHeightPercent((Integer)var22.getValue(BlockLiquid.LEVEL)));
                     if ((double)var9 >= var31) {
                        var16 = true;
                        var17 = var23.modifyAcceleration(this, var18, var3, var17);
                     }
                  }
               }
            }
         }

         if (var5) {
            if (Math.sqrt(var17.dotProduct(var17)) > (double)0.0F) {
               if (var15 > 0) {
                  double var27 = (double)1.0F / (double)var15;
                  var17 = this.y(var17, var27);
               }

               if (!(var3 instanceof EntityPlayer)) {
                  var17 = var17.normalize();
               }

               double var28 = var2 == Material.lava ? (this.provider.p() ? 0.007 : 0.0023333333333333335) : 0.014;
               Vec3 var30 = this.y(var17, var28);
               if (Math.abs(var3.motionX) < 0.003 && Math.abs(var3.motionZ) < 0.003 && Math.sqrt(var30.dotProduct(var30)) < 0.0045000000000000005) {
                  var30 = this.y(var30.normalize(), 0.0045000000000000005);
               }

               var3.motionX += var30.xCoord;
               var3.motionY += var30.yCoord;
               var3.motionZ += var30.zCoord;
            }

            if (var2 == Material.water) {
               ViaVersionFix.setVal_2(var12);
            } else if (var2 == Material.lava) {
               ViaVersionFix.setVal(var12);
            }
         } else if (var17.lengthVector() > (double)0.0F && var3.isPushedByWater()) {
            Vec3 var29 = var17.normalize();
            var3.motionX += var29.xCoord * 0.014;
            var3.motionY += var29.yCoord * 0.014;
            var3.motionZ += var29.zCoord * 0.014;
         }

         return var16;
      }
   }

   public Vec3 y(Vec3 var1, double var2) {
      return new Vec3(var1.xCoord * var2, var1.yCoord * var2, var1.zCoord * var2);
   }

   public int U(boolean var1, double var2) {
      return var1 ? MathHelper.ceilDouble(var2) : MathHelper.floorDouble(var2 + (double)1.0F);
   }

   public Vec3 t(Block var1, BlockPos var2) {
      return var1 instanceof BlockLiquid ? ((BlockLiquid)var1).getFlowVector(this, var2) : new Vec3((double)0.0F, (double)0.0F, (double)0.0F);
   }

   public static float A(int var0) {
      if (var0 >= 8) {
         var0 = 0;
      }

      return (float)(var0 + 1) / 9.0F;
   }

   public float d(BlockPos var1, Material var2) {
      IBlockState var3 = this.getBlockState(var1);
      IBlockState var4 = this.getBlockState(var1.up());
      if (!var3.getBlock().getMaterial().isLiquid()) {
         return 0.0F;
      } else {
         boolean var5 = var4.getBlock().getMaterial().isLiquid();
         return var5 ? 1.0F : this.F(this, var1, var2);
      }
   }

   public float F(IBlockAccess var1, BlockPos var2, Material var3) {
      IBlockState var4 = var1.getBlockState(var2);
      Material var5 = var4.getBlock().getMaterial();
      if (var5 == var3) {
         int var6 = (Integer)var4.getValue(BlockLiquid.LEVEL);
         float var7 = A(var6);
         return (float)((double)1.0F - (double)var7);
      } else {
         return 0.0F;
      }
   }

   public boolean isMaterialInBB(AxisAlignedBB var1, Material var2) {
      int var4 = MathHelper.floorDouble(var1.minX);
      int var5 = MathHelper.floorDouble(var1.maxX + (double)1.0F);
      int var6 = MathHelper.floorDouble(var1.minY);
      int var7 = MathHelper.floorDouble(var1.maxY + (double)1.0F);
      int var8 = MathHelper.floorDouble(var1.minZ);
      int var9 = MathHelper.floorDouble(var1.maxZ + (double)1.0F);
      BlockPos$MutableBlockPos var10 = new BlockPos$MutableBlockPos();

      for(int var11 = var4; var11 < var5; ++var11) {
         for(int var12 = var6; var12 < var7; ++var12) {
            for(int var13 = var8; var13 < var9; ++var13) {
               if (this.getBlockState(var10.set(var11, var12, var13)).getBlock().getMaterial() == var2) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean isAABBInMaterial(AxisAlignedBB var1, Material var2) {
      int var4 = MathHelper.floorDouble(var1.minX);
      int var5 = MathHelper.floorDouble(var1.maxX + (double)1.0F);
      int var6 = MathHelper.floorDouble(var1.minY);
      int var7 = MathHelper.floorDouble(var1.maxY + (double)1.0F);
      int var8 = MathHelper.floorDouble(var1.minZ);
      int var9 = MathHelper.floorDouble(var1.maxZ + (double)1.0F);
      BlockPos$MutableBlockPos var10 = new BlockPos$MutableBlockPos();

      for(int var11 = var4; var11 < var5; ++var11) {
         for(int var12 = var6; var12 < var7; ++var12) {
            for(int var13 = var8; var13 < var9; ++var13) {
               IBlockState var14 = this.getBlockState(var10.set(var11, var12, var13));
               Block var15 = var14.getBlock();
               if (var15.getMaterial() == var2) {
                  int var16 = (Integer)var14.getValue(BlockLiquid.LEVEL);
                  double var17 = (double)(var12 + 1);
                  if (var16 < 8) {
                     var17 = (double)(var12 + 1) - (double)var16 / (double)8.0F;
                  }

                  if (var17 >= var1.minY) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public Explosion createExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9) {
      return this.newExplosion(var1, var2, var4, var6, var8, false, var9);
   }

   public Explosion newExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
      Explosion var11 = new Explosion(this, var1, var2, var4, var6, var8, var9, var10);
      var11.doExplosionA();
      var11.doExplosionB(true);
      return var11;
   }

   public float getBlockDensity(Vec3 var1, AxisAlignedBB var2) {
      double var4 = (double)1.0F / ((var2.maxX - var2.minX) * (double)2.0F + (double)1.0F);
      double var6 = (double)1.0F / ((var2.maxY - var2.minY) * (double)2.0F + (double)1.0F);
      double var8 = (double)1.0F / ((var2.maxZ - var2.minZ) * (double)2.0F + (double)1.0F);
      double var10 = ((double)1.0F - Math.floor((double)1.0F / var4) * var4) / (double)2.0F;
      double var12 = ((double)1.0F - Math.floor((double)1.0F / var8) * var8) / (double)2.0F;
      if (var4 >= (double)0.0F && var6 >= (double)0.0F && var8 >= (double)0.0F) {
         int var14 = 0;
         int var15 = 0;
         float var16 = 0.0F;
         if (var16 <= 1.0F) {
            float var17 = 0.0F;
            if (var17 <= 1.0F) {
               float var18 = 0.0F;
               if (var18 <= 1.0F) {
                  double var19 = var2.minX + (var2.maxX - var2.minX) * (double)var16;
                  double var21 = var2.minY + (var2.maxY - var2.minY) * (double)var17;
                  double var23 = var2.minZ + (var2.maxZ - var2.minZ) * (double)var18;
                  if (this.rayTraceBlocks(new Vec3(var19 + var10, var21, var23 + var12), var1) == null) {
                     ++var14;
                  }

                  ++var15;
                  float var10000 = (float)((double)var18 + var8);
               }

               float var25 = (float)((double)var17 + var6);
            }

            float var26 = (float)((double)var16 + var4);
         }

         return (float)var14 / (float)var15;
      } else {
         return 0.0F;
      }
   }

   public boolean extinguishFire(EntityPlayer var1, BlockPos var2, EnumFacing var3) {
      var2 = var2.offset(var3);
      if (this.getBlockState(var2).getBlock() == Blocks.fire) {
         this.playAuxSFXAtEntity(var1, 1004, var2, 0);
         this.setBlockToAir(var2);
         return true;
      } else {
         return false;
      }
   }

   public String getDebugLoadedEntities() {
      return "All: " + this.loadedEntityList.size();
   }

   public String getProviderName() {
      return this.chunkProvider.makeString();
   }

   public TileEntity getTileEntity(BlockPos var1) {
      if (!this.isValid(var1)) {
         return null;
      } else {
         TileEntity var3 = null;
         if (this.processingLoadedTiles) {
            for(int var4 = 0; var4 < this.addedTileEntityList.size(); ++var4) {
               TileEntity var5 = (TileEntity)this.addedTileEntityList.get(var4);
               if (!var5.isInvalid() && var5.getPos().equals(var1)) {
                  var3 = var5;
                  break;
               }
            }
         }

         if (var3 == null) {
            var3 = this.getChunkFromBlockCoords(var1).getTileEntity(var1, Chunk$EnumCreateEntityType.IMMEDIATE);
         }

         if (var3 == null) {
            for(int var6 = 0; var6 < this.addedTileEntityList.size(); ++var6) {
               TileEntity var7 = (TileEntity)this.addedTileEntityList.get(var6);
               if (!var7.isInvalid() && var7.getPos().equals(var1)) {
                  var3 = var7;
                  break;
               }
            }
         }

         return var3;
      }
   }

   public void setTileEntity(BlockPos var1, TileEntity var2) {
      if (var2 != null && !var2.isInvalid()) {
         if (this.processingLoadedTiles) {
            var2.setPos(var1);
            Iterator var4 = this.addedTileEntityList.iterator();
            if (var4.hasNext()) {
               TileEntity var5 = (TileEntity)var4.next();
               if (var5.getPos().equals(var1)) {
                  var5.invalidate();
                  var4.remove();
               }
            }

            this.addedTileEntityList.add(var2);
         }

         this.addTileEntity(var2);
         this.getChunkFromBlockCoords(var1).addTileEntity(var1, var2);
      }

   }

   public void removeTileEntity(BlockPos var1) {
      TileEntity var3 = this.getTileEntity(var1);
      if (var3 != null && this.processingLoadedTiles) {
         var3.invalidate();
         this.addedTileEntityList.remove(var3);
      } else {
         if (var3 != null) {
            this.addedTileEntityList.remove(var3);
            this.c.remove(var3);
            this.O.remove(var3);
         }

         this.getChunkFromBlockCoords(var1).removeTileEntity(var1);
      }

   }

   public void markTileEntityForRemoval(TileEntity var1) {
      this.tileEntitiesToBeRemoved.add(var1);
   }

   public boolean isBlockFullCube(BlockPos var1) {
      IBlockState var2 = this.getBlockState(var1);
      AxisAlignedBB var3 = var2.getBlock().getCollisionBoundingBox(this, var1, var2);
      return var3 != null && var3.getAverageEdgeLength() >= (double)1.0F;
   }

   public static boolean P(IBlockAccess var0, BlockPos var1) {
      IBlockState var2 = var0.getBlockState(var1);
      Block var3 = var2.getBlock();
      return var3.getMaterial().isOpaque() && var3.isFullCube() ? true : (var3 instanceof BlockStairs ? var2.getValue(BlockStairs.HALF) == BlockStairs$EnumHalf.TOP : (var3 instanceof BlockSlab ? var2.getValue(BlockSlab.HALF) == BlockSlab$EnumBlockHalf.TOP : (var3 instanceof BlockHopper ? true : (var3 instanceof BlockSnow ? (Integer)var2.getValue(BlockSnow.LAYERS) == 7 : false))));
   }

   public boolean isBlockNormalCube(BlockPos var1, boolean var2) {
      if (!this.isValid(var1)) {
         return var2;
      } else {
         Chunk var3 = this.chunkProvider.provideChunk(var1);
         if (var3.isEmpty()) {
            return var2;
         } else {
            Block var4 = this.getBlockState(var1).getBlock();
            return var4.getMaterial().isOpaque() && var4.isFullCube();
         }
      }
   }

   public void calculateInitialSkylight() {
      int var1 = this.r(1.0F);
      if (var1 != this.skylightSubtracted) {
         this.skylightSubtracted = var1;
      }

   }

   public void setAllowedSpawnTypes(boolean var1, boolean var2) {
      this.f = var1;
      this.p = var2;
   }

   public void tick() {
      this.v();
   }

   public void calculateInitialWeatherBody() {
      if (this.worldInfo.isRaining()) {
         this.rainingStrength = 1.0F;
         if (this.worldInfo.isThundering()) {
            this.thunderingStrength = 1.0F;
         }
      }

   }

   public void v() {
      if (!this.provider.T() && !this.isRemote) {
         int var2 = this.worldInfo.x();
         if (var2 > 0) {
            --var2;
            this.worldInfo.T(var2);
            this.worldInfo.a(this.worldInfo.isThundering() ? 1 : 2);
            this.worldInfo.o(this.worldInfo.isRaining() ? 1 : 2);
         }

         int var3 = this.worldInfo.H();
         if (var3 <= 0) {
            if (this.worldInfo.isThundering()) {
               this.worldInfo.a(this.rand.nextInt(12000) + 3600);
            }

            this.worldInfo.a(this.rand.nextInt(168000) + 12000);
         }

         --var3;
         this.worldInfo.a(var3);
         if (var3 <= 0) {
            this.worldInfo.setThundering(!this.worldInfo.isThundering());
         }

         this.prevThunderingStrength = this.thunderingStrength;
         if (this.worldInfo.isThundering()) {
            this.thunderingStrength = (float)((double)this.thunderingStrength + 0.01);
         }

         this.thunderingStrength = (float)((double)this.thunderingStrength - 0.01);
         this.thunderingStrength = MathHelper.clamp_float(this.thunderingStrength, 0.0F, 1.0F);
         int var4 = this.worldInfo.E();
         if (var4 <= 0) {
            if (this.worldInfo.isRaining()) {
               this.worldInfo.o(this.rand.nextInt(12000) + 12000);
            }

            this.worldInfo.o(this.rand.nextInt(168000) + 12000);
         }

         --var4;
         this.worldInfo.o(var4);
         if (var4 <= 0) {
            this.worldInfo.setRaining(!this.worldInfo.isRaining());
         }

         this.prevRainingStrength = this.rainingStrength;
         if (this.worldInfo.isRaining()) {
            this.rainingStrength = (float)((double)this.rainingStrength + 0.01);
         }

         this.rainingStrength = (float)((double)this.rainingStrength - 0.01);
         this.rainingStrength = MathHelper.clamp_float(this.rainingStrength, 0.0F, 1.0F);
      }

   }

   public void setActivePlayerChunksAndCheckLight() {
      this.activeChunkSet.clear();
      this.theProfiler.startSection("buildList");
      int var2 = 0;
      if (var2 < this.playerEntities.size()) {
         EntityPlayer var3 = (EntityPlayer)this.playerEntities.get(var2);
         int var4 = MathHelper.floorDouble(var3.posX / (double)16.0F);
         int var5 = MathHelper.floorDouble(var3.posZ / (double)16.0F);
         int var6 = this.getRenderDistanceChunks();
         int var7 = -var6;
         if (var7 <= var6) {
            int var8 = -var6;
            if (var8 <= var6) {
               this.activeChunkSet.add(new ChunkCoordIntPair(var7 + var4, var8 + var5));
               ++var8;
            }

            ++var7;
         }

         ++var2;
      }

      this.theProfiler.endSection();
      if (this.ambientTickCountdown > 0) {
         --this.ambientTickCountdown;
      }

      this.theProfiler.startSection("playerCheckLight");
      if (!this.playerEntities.isEmpty()) {
         var2 = this.rand.nextInt(this.playerEntities.size());
         EntityPlayer var11 = (EntityPlayer)this.playerEntities.get(var2);
         int var12 = MathHelper.floorDouble(var11.posX) + this.rand.nextInt(11) - 5;
         int var13 = MathHelper.floorDouble(var11.posY) + this.rand.nextInt(11) - 5;
         int var14 = MathHelper.floorDouble(var11.posZ) + this.rand.nextInt(11) - 5;
         this.checkLight(new BlockPos(var12, var13, var14));
      }

      this.theProfiler.endSection();
   }

   public abstract int getRenderDistanceChunks();

   public void playMoodSoundAndCheckLight(int var1, int var2, Chunk var3) {
      this.theProfiler.endStartSection("moodSound");
      if (this.ambientTickCountdown == 0 && !this.isRemote) {
         this.updateLCG = this.updateLCG * 3 + 1013904223;
         int var4 = this.updateLCG >> 2;
         int var5 = var4 & 15;
         int var6 = var4 >> 8 & 15;
         int var7 = var4 >> 16 & 255;
         BlockPos var8 = new BlockPos(var5, var7, var6);
         Block var9 = var3.getBlock(var8);
         var5 += var1;
         var6 += var2;
         if (var9.getMaterial() == Material.air && this.getLight(var8) <= this.rand.nextInt(8) && this.getLightFor(EnumSkyBlock.SKY, var8) <= 0) {
            EntityPlayer var10 = this.getClosestPlayer((double)var5 + (double)0.5F, (double)var7 + (double)0.5F, (double)var6 + (double)0.5F, (double)8.0F);
            if (var10 != null && var10.getDistanceSq((double)var5 + (double)0.5F, (double)var7 + (double)0.5F, (double)var6 + (double)0.5F) > (double)4.0F) {
               this.playSoundEffect((double)var5 + (double)0.5F, (double)var7 + (double)0.5F, (double)var6 + (double)0.5F, "ambient.cave.cave", 0.7F, 0.8F + this.rand.nextFloat() * 0.2F);
               this.ambientTickCountdown = this.rand.nextInt(12000) + 6000;
            }
         }
      }

      this.theProfiler.endStartSection("checkLight");
      var3.enqueueRelightChecks();
   }

   public void updateBlocks() {
      this.setActivePlayerChunksAndCheckLight();
   }

   public void forceBlockUpdateTick(Block var1, BlockPos var2, Random var3) {
      this.scheduledUpdatesAreImmediate = true;
      var1.updateTick(this, var2, this.getBlockState(var2), var3);
      this.scheduledUpdatesAreImmediate = false;
   }

   public boolean s(BlockPos var1) {
      return this.canBlockFreezeBody(var1, false);
   }

   public boolean C(BlockPos var1) {
      return this.canBlockFreezeBody(var1, true);
   }

   public boolean canBlockFreezeBody(BlockPos var1, boolean var2) {
      BiomeGenBase var3 = this.getBiomeGenForCoords(var1);
      float var4 = var3.getFloatTemperature(var1);
      if (var4 > 0.15F) {
         return false;
      } else {
         if (var1.getY() >= 0 && var1.getY() < 256 && this.getLightFor(EnumSkyBlock.BLOCK, var1) < 10) {
            IBlockState var5 = this.getBlockState(var1);
            Block var6 = var5.getBlock();
            if ((var6 == Blocks.water || var6 == Blocks.flowing_water) && (Integer)var5.getValue(BlockLiquid.LEVEL) == 0) {
               if (!var2) {
                  return true;
               }

               boolean var7 = this.isWater(var1.west()) && this.isWater(var1.east()) && this.isWater(var1.north()) && this.isWater(var1.south());
               if (!var7) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public boolean isWater(BlockPos var1) {
      return this.getBlockState(var1).getBlock().getMaterial() == Material.water;
   }

   public boolean canSnowAtBody(BlockPos var1, boolean var2) {
      BiomeGenBase var3 = this.getBiomeGenForCoords(var1);
      float var4 = var3.getFloatTemperature(var1);
      if (var4 > 0.15F) {
         return false;
      } else if (!var2) {
         return true;
      } else {
         if (var1.getY() >= 0 && var1.getY() < 256 && this.getLightFor(EnumSkyBlock.BLOCK, var1) < 10) {
            Block var5 = this.getBlockState(var1).getBlock();
            if (var5.getMaterial() == Material.air && Blocks.snow_layer.canPlaceBlockAt(this, var1)) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean checkLight(BlockPos var1) {
      boolean var2 = false;
      if (!this.provider.T()) {
         var2 |= this.checkLightFor(EnumSkyBlock.SKY, var1);
      }

      var2 |= this.checkLightFor(EnumSkyBlock.BLOCK, var1);
      return var2;
   }

   public int getRawLight(BlockPos var1, EnumSkyBlock var2) {
      if (var2 == EnumSkyBlock.SKY && this.canSeeSky(var1)) {
         return 15;
      } else {
         Block var4 = this.getBlockState(var1).getBlock();
         int var5 = var2 == EnumSkyBlock.SKY ? 0 : var4.getLightValue();
         int var6 = var4.getLightOpacity();
         if (var6 >= 15 && var4.getLightValue() > 0) {
            var6 = 1;
         }

         if (var6 < 1) {
            var6 = 1;
         }

         if (var6 >= 15) {
            return 0;
         } else if (var5 >= 14) {
            return var5;
         } else {
            for(EnumFacing var10 : EnumFacing.values()) {
               BlockPos var11 = var1.offset(var10);
               int var12 = this.getLightFor(var2, var11) - var6;
               if (var12 > var5) {
                  var5 = var12;
               }

               if (var5 >= 14) {
                  return var5;
               }
            }

            return var5;
         }
      }
   }

   public boolean checkLightFor(EnumSkyBlock var1, BlockPos var2) {
      if (!this.isAreaLoaded(var2, 17, false)) {
         return false;
      } else {
         int var4 = 0;
         int var5 = 0;
         this.theProfiler.startSection("getBrightness");
         int var6 = this.getLightFor(var1, var2);
         int var7 = this.getRawLight(var2, var1);
         int var8 = var2.getX();
         int var9 = var2.getY();
         int var10 = var2.getZ();
         if (var7 > var6) {
            this.lightUpdateBlockList[var5++] = 133152;
         } else if (var7 < var6) {
            this.lightUpdateBlockList[var5++] = 133152 | var6 << 18;

            while(var4 < var5) {
               int var11 = this.lightUpdateBlockList[var4++];
               int var12 = (var11 & 63) - 32 + var8;
               int var13 = (var11 >> 6 & 63) - 32 + var9;
               int var14 = (var11 >> 12 & 63) - 32 + var10;
               int var15 = var11 >> 18 & 15;
               BlockPos var16 = new BlockPos(var12, var13, var14);
               int var17 = this.getLightFor(var1, var16);
               if (var17 == var15) {
                  this.setLightFor(var1, var16, 0);
                  if (var15 > 0) {
                     int var18 = MathHelper.abs_int(var12 - var8);
                     int var19 = MathHelper.abs_int(var13 - var9);
                     int var20 = MathHelper.abs_int(var14 - var10);
                     if (var18 + var19 + var20 < 17) {
                        BlockPos$MutableBlockPos var21 = new BlockPos$MutableBlockPos();

                        for(EnumFacing var25 : EnumFacing.values()) {
                           int var26 = var12 + var25.G();
                           int var27 = var13 + var25.W();
                           int var28 = var14 + var25.m();
                           var21.set(var26, var27, var28);
                           int var29 = Math.max(1, this.getBlockState(var21).getBlock().getLightOpacity());
                           var17 = this.getLightFor(var1, var21);
                           if (var17 == var15 - var29 && var5 < this.lightUpdateBlockList.length) {
                              this.lightUpdateBlockList[var5++] = var26 - var8 + 32 | var27 - var9 + 32 << 6 | var28 - var10 + 32 << 12 | var15 - var29 << 18;
                           }
                        }
                     }
                  }
               }
            }

            var4 = 0;
         }

         this.theProfiler.endSection();
         this.theProfiler.startSection("checkedPosition < toCheckCount");

         while(var4 < var5) {
            int var30 = this.lightUpdateBlockList[var4++];
            int var31 = (var30 & 63) - 32 + var8;
            int var32 = (var30 >> 6 & 63) - 32 + var9;
            int var33 = (var30 >> 12 & 63) - 32 + var10;
            BlockPos var34 = new BlockPos(var31, var32, var33);
            int var35 = this.getLightFor(var1, var34);
            int var37 = this.getRawLight(var34, var1);
            if (var37 != var35) {
               this.setLightFor(var1, var34, var37);
               if (var37 > var35) {
                  int var38 = Math.abs(var31 - var8);
                  int var39 = Math.abs(var32 - var9);
                  int var40 = Math.abs(var33 - var10);
                  boolean var41 = var5 < this.lightUpdateBlockList.length - 6;
                  if (var38 + var39 + var40 < 17 && var41) {
                     if (this.getLightFor(var1, var34.west()) < var37) {
                        this.lightUpdateBlockList[var5++] = var31 - 1 - var8 + 32 + (var32 - var9 + 32 << 6) + (var33 - var10 + 32 << 12);
                     }

                     if (this.getLightFor(var1, var34.east()) < var37) {
                        this.lightUpdateBlockList[var5++] = var31 + 1 - var8 + 32 + (var32 - var9 + 32 << 6) + (var33 - var10 + 32 << 12);
                     }

                     if (this.getLightFor(var1, var34.down()) < var37) {
                        this.lightUpdateBlockList[var5++] = var31 - var8 + 32 + (var32 - 1 - var9 + 32 << 6) + (var33 - var10 + 32 << 12);
                     }

                     if (this.getLightFor(var1, var34.up()) < var37) {
                        this.lightUpdateBlockList[var5++] = var31 - var8 + 32 + (var32 + 1 - var9 + 32 << 6) + (var33 - var10 + 32 << 12);
                     }

                     if (this.getLightFor(var1, var34.north()) < var37) {
                        this.lightUpdateBlockList[var5++] = var31 - var8 + 32 + (var32 - var9 + 32 << 6) + (var33 - 1 - var10 + 32 << 12);
                     }

                     if (this.getLightFor(var1, var34.south()) < var37) {
                        this.lightUpdateBlockList[var5++] = var31 - var8 + 32 + (var32 - var9 + 32 << 6) + (var33 + 1 - var10 + 32 << 12);
                     }
                  }
               }
            }
         }

         this.theProfiler.endSection();
         return true;
      }
   }

   public boolean tickUpdates(boolean var1) {
      return false;
   }

   public List getPendingBlockUpdates(Chunk var1, boolean var2) {
      return null;
   }

   public List q(StructureBoundingBox var1, boolean var2) {
      return null;
   }

   public List getEntitiesWithinAABBExcludingEntity(Entity var1, AxisAlignedBB var2) {
      return this.getEntitiesInAABBexcluding(var1, var2, EntitySelectors.NOT_SPECTATING);
   }

   public List getEntitiesInAABBexcluding(Entity var1, AxisAlignedBB var2, Predicate var3) {
      ArrayList var5 = Lists.newArrayList();
      int var6 = MathHelper.floorDouble((var2.minX - (double)2.0F) / (double)16.0F);
      int var7 = MathHelper.floorDouble((var2.maxX + (double)2.0F) / (double)16.0F);
      int var8 = MathHelper.floorDouble((var2.minZ - (double)2.0F) / (double)16.0F);
      int var9 = MathHelper.floorDouble((var2.maxZ + (double)2.0F) / (double)16.0F);

      for(int var10 = var6; var10 <= var7; ++var10) {
         for(int var11 = var8; var11 <= var9; ++var11) {
            if (this.isChunkLoaded(var10, var11, true)) {
               this.getChunkFromChunkCoords(var10, var11).getEntitiesWithinAABBForEntity(var1, var2, var5, var3);
            }
         }
      }

      return var5;
   }

   public List getEntities(Class var1, Predicate var2) {
      ArrayList var4 = Lists.newArrayList();

      for(Entity var6 : client.util.DecompilerRuntime.<Entity>asIterable(this.loadedEntityList)) {
         if (var1.isAssignableFrom(var6.getClass()) && var2.apply(var6)) {
            var4.add(var6);
         }
      }

      return var4;
   }

   public List getPlayers(Class var1, Predicate var2) {
      ArrayList var4 = Lists.newArrayList();

      for(Entity var6 : client.util.DecompilerRuntime.<Entity>asIterable(this.playerEntities)) {
         if (var1.isAssignableFrom(var6.getClass()) && var2.apply(var6)) {
            var4.add(var6);
         }
      }

      return var4;
   }

   public List getEntitiesWithinAABB(Class var1, AxisAlignedBB var2) {
      return this.getEntitiesWithinAABB(var1, var2, EntitySelectors.NOT_SPECTATING);
   }

   public List getEntitiesWithinAABB(Class var1, AxisAlignedBB var2, Predicate var3) {
      int var5 = MathHelper.floorDouble((var2.minX - (double)2.0F) / (double)16.0F);
      int var6 = MathHelper.floorDouble((var2.maxX + (double)2.0F) / (double)16.0F);
      int var7 = MathHelper.floorDouble((var2.minZ - (double)2.0F) / (double)16.0F);
      int var8 = MathHelper.floorDouble((var2.maxZ + (double)2.0F) / (double)16.0F);
      ArrayList var9 = Lists.newArrayList();

      for(int var10 = var5; var10 <= var6; ++var10) {
         for(int var11 = var7; var11 <= var8; ++var11) {
            if (this.isChunkLoaded(var10, var11, true)) {
               this.getChunkFromChunkCoords(var10, var11).getEntitiesOfTypeWithinAAAB(var1, var2, var9, var3);
            }
         }
      }

      return var9;
   }

   public Entity findNearestEntityWithinAABB(Class var1, AxisAlignedBB var2, Entity var3) {
      List var5 = this.getEntitiesWithinAABB(var1, var2);
      Entity var6 = null;
      double var7 = Double.MAX_VALUE;

      for(int var9 = 0; var9 < var5.size(); ++var9) {
         Entity var10 = (Entity)var5.get(var9);
         if (var10 != var3 && EntitySelectors.NOT_SPECTATING.apply(var10)) {
            double var11 = var3.getDistanceSqToEntity(var10);
            if (var11 <= var7) {
               var6 = var10;
               var7 = var11;
            }
         }
      }

      return var6;
   }

   public Entity getEntityByID(int var1) {
      return (Entity)this.entitiesById.lookup(var1);
   }

   public List getLoadedEntityList() {
      return this.loadedEntityList;
   }

   public List T() {
      return Lists.newCopyOnWriteArrayList(this.playerEntities);
   }

   public void markChunkDirty(BlockPos var1, TileEntity var2) {
      if (this.isBlockLoaded(var1)) {
         this.getChunkFromBlockCoords(var1).setChunkModified();
      }

   }

   public int countEntities(Class var1) {
      int var3 = 0;
      Iterator var4 = this.loadedEntityList.iterator();
      if (var4.hasNext()) {
         Entity var5 = (Entity)var4.next();
         if ((!(var5 instanceof EntityLiving) || !((EntityLiving)var5).isNoDespawnRequired()) && var1.isAssignableFrom(var5.getClass())) {
            ++var3;
         }
      }

      return var3;
   }

   public void loadEntities(Collection var1) {
      this.loadedEntityList.addAll(var1);
      Iterator var3 = var1.iterator();
      if (var3.hasNext()) {
         Entity var4 = (Entity)var3.next();
         this.onEntityAdded(var4);
      }

   }

   public void unloadEntities(Collection var1) {
      this.unloadedEntityList.addAll(var1);
   }

   public boolean canBlockBePlaced(Block var1, BlockPos var2, boolean var3, EnumFacing var4, Entity var5, ItemStack var6) {
      Block var7 = this.getBlockState(var2).getBlock();
      AxisAlignedBB var8 = var3 ? null : var1.getCollisionBoundingBox(this, var2, var1.getDefaultState());
      return var8 != null && !this.checkNoEntityCollision(var8, var5) ? false : (var7.getMaterial() == Material.circuits && var1 == Blocks.anvil ? true : var7.getMaterial().L() && var1.canReplace(this, var2, var4, var6));
   }

   public int a() {
      return this.o;
   }

   public void v(int var1) {
      this.o = var1;
   }

   public int getStrongPower(BlockPos var1, EnumFacing var2) {
      IBlockState var3 = this.getBlockState(var1);
      return var3.getBlock().getStrongPower(this, var1, var3, var2);
   }

   public WorldType getWorldType() {
      return this.worldInfo.getTerrainType();
   }

   public int getStrongPower(BlockPos var1) {
      int var2 = 0;
      var2 = Math.max(var2, this.getStrongPower(var1.down(), EnumFacing.DOWN));
      if (var2 >= 15) {
         return var2;
      } else {
         var2 = Math.max(var2, this.getStrongPower(var1.up(), EnumFacing.UP));
         if (var2 >= 15) {
            return var2;
         } else {
            var2 = Math.max(var2, this.getStrongPower(var1.north(), EnumFacing.NORTH));
            if (var2 >= 15) {
               return var2;
            } else {
               var2 = Math.max(var2, this.getStrongPower(var1.south(), EnumFacing.SOUTH));
               if (var2 >= 15) {
                  return var2;
               } else {
                  var2 = Math.max(var2, this.getStrongPower(var1.west(), EnumFacing.WEST));
                  if (var2 >= 15) {
                     return var2;
                  } else {
                     var2 = Math.max(var2, this.getStrongPower(var1.east(), EnumFacing.EAST));
                     return var2 >= 15 ? var2 : var2;
                  }
               }
            }
         }
      }
   }

   public boolean isSidePowered(BlockPos var1, EnumFacing var2) {
      return this.getRedstonePower(var1, var2) > 0;
   }

   public int getRedstonePower(BlockPos var1, EnumFacing var2) {
      IBlockState var3 = this.getBlockState(var1);
      Block var4 = var3.getBlock();
      return var4.isNormalCube() ? this.getStrongPower(var1) : var4.getWeakPower(this, var1, var3, var2);
   }

   public boolean isBlockPowered(BlockPos var1) {
      return this.getRedstonePower(var1.down(), EnumFacing.DOWN) > 0 ? true : (this.getRedstonePower(var1.up(), EnumFacing.UP) > 0 ? true : (this.getRedstonePower(var1.north(), EnumFacing.NORTH) > 0 ? true : (this.getRedstonePower(var1.south(), EnumFacing.SOUTH) > 0 ? true : (this.getRedstonePower(var1.west(), EnumFacing.WEST) > 0 ? true : this.getRedstonePower(var1.east(), EnumFacing.EAST) > 0))));
   }

   public int isBlockIndirectlyGettingPowered(BlockPos var1) {
      int var3 = 0;
      EnumFacing[] var4 = EnumFacing.values();
      int var5 = var4.length;
      int var6 = 0;
      if (var6 < var5) {
         EnumFacing var7 = var4[var6];
         int var8 = this.getRedstonePower(var1.offset(var7), var7);
         if (var8 >= 15) {
            return 15;
         }

         if (var8 > var3) {
            var3 = var8;
         }

         ++var6;
      }

      return var3;
   }

   public EntityPlayer getClosestPlayerToEntity(Entity var1, double var2) {
      return this.getClosestPlayer(var1.posX, var1.posY, var1.posZ, var2);
   }

   public EntityPlayer getClosestPlayer(double var1, double var3, double var5, double var7) {
      double var10 = (double)-1.0F;
      EntityPlayer var12 = null;

      for(int var13 = 0; var13 < this.playerEntities.size(); ++var13) {
         EntityPlayer var14 = (EntityPlayer)this.playerEntities.get(var13);
         if (EntitySelectors.NOT_SPECTATING.apply(var14)) {
            double var15 = var14.getDistanceSq(var1, var3, var5);
            if ((var7 < (double)0.0F || var15 < var7 * var7) && (var10 == (double)-1.0F || var15 < var10)) {
               var10 = var15;
               var12 = var14;
            }
         }
      }

      return var12;
   }

   public boolean isAnyPlayerWithinRangeAt(double var1, double var3, double var5, double var7) {
      int var10 = 0;
      if (var10 < this.playerEntities.size()) {
         EntityPlayer var11 = (EntityPlayer)this.playerEntities.get(var10);
         if (EntitySelectors.NOT_SPECTATING.apply(var11)) {
            double var12 = var11.getDistanceSq(var1, var3, var5);
            if (var7 < (double)0.0F || var12 < var7 * var7) {
               return true;
            }
         }

         ++var10;
      }

      return false;
   }

   public EntityPlayer getPlayerEntityByName(String var1) {
      for(int var3 = 0; var3 < this.playerEntities.size(); ++var3) {
         EntityPlayer var4 = (EntityPlayer)this.playerEntities.get(var3);
         if (var1.equals(var4.getName())) {
            return var4;
         }
      }

      return null;
   }

   public EntityPlayer getPlayerEntityByUUID(UUID var1) {
      int var3 = 0;
      if (var3 < this.playerEntities.size()) {
         EntityPlayer var4 = (EntityPlayer)this.playerEntities.get(var3);
         if (var1.equals(var4.getUniqueID())) {
            return var4;
         }

         ++var3;
      }

      return null;
   }

   public void sendQuittingDisconnectingPacket() {
   }

   public void checkSessionLock() throws MinecraftException {
      this.saveHandler.checkSessionLock();
   }

   public void setTotalWorldTime(long var1) {
      this.worldInfo.setWorldTotalTime(var1);
   }

   public long getTotalWorldTime() {
      return this.worldInfo.getSeed();
   }

   public long j() {
      return this.worldInfo.getWorldTotalTime();
   }

   public long z() {
      return this.worldInfo.getWorldTime();
   }

   public void setWorldTime(long var1) {
      this.worldInfo.setWorldTime(var1);
   }

   public BlockPos getSpawnPoint() {
      BlockPos var1 = new BlockPos(this.worldInfo.s(), this.worldInfo.n(), this.worldInfo.C());
      if (!this.getWorldBorder().contains(var1)) {
         var1 = this.getHeight(new BlockPos(this.getWorldBorder().getCenterX(), (double)0.0F, this.getWorldBorder().getCenterZ()));
      }

      return var1;
   }

   public void setSpawnPoint(BlockPos var1) {
      this.worldInfo.setSpawn(var1);
   }

   public void joinEntityInSurroundings(Entity var1) {
      int var3 = MathHelper.floorDouble(var1.posX / (double)16.0F);
      int var4 = MathHelper.floorDouble(var1.posZ / (double)16.0F);
      byte var5 = 2;

      for(int var6 = var3 - var5; var6 <= var3 + var5; ++var6) {
         for(int var7 = var4 - var5; var7 <= var4 + var5; ++var7) {
            this.getChunkFromChunkCoords(var6, var7);
         }
      }

      if (!this.loadedEntityList.contains(var1)) {
         this.loadedEntityList.add(var1);
      }

   }

   public boolean canMineBlockBody(EntityPlayer var1, BlockPos var2) {
      return true;
   }

   public void setEntityState(Entity var1, byte var2) {
   }

   public IChunkProvider getChunkProvider() {
      return this.chunkProvider;
   }

   public void addBlockEvent(BlockPos var1, Block var2, int var3, int var4) {
      var2.onBlockEventReceived(this, var1, this.getBlockState(var1), var3, var4);
   }

   public ISaveHandler getSaveHandler() {
      return this.saveHandler;
   }

   public WorldInfo getWorldInfo() {
      return this.worldInfo;
   }

   public GameRules getGameRules() {
      return this.worldInfo.getGameRulesInstance();
   }

   public void updateAllPlayersSleepingFlag() {
   }

   public float getThunderStrength(float var1) {
      return (this.prevThunderingStrength + (this.thunderingStrength - this.prevThunderingStrength) * var1) * this.getRainStrength(var1);
   }

   public void setThunderStrength(float var1) {
      this.prevThunderingStrength = var1;
      this.thunderingStrength = var1;
   }

   public float getRainStrength(float var1) {
      return this.prevRainingStrength + (this.rainingStrength - this.prevRainingStrength) * var1;
   }

   public void setRainStrength(float var1) {
      this.prevRainingStrength = var1;
      this.rainingStrength = var1;
   }

   public boolean isThundering() {
      return (double)this.getThunderStrength(1.0F) > 0.9;
   }

   public boolean isRaining() {
      return (double)this.getRainStrength(1.0F) > 0.2;
   }

   public boolean isRainingAt(BlockPos var1) {
      if (!this.isRaining()) {
         return false;
      } else if (!this.canSeeSky(var1)) {
         return false;
      } else if (this.getPrecipitationHeight(var1).getY() > var1.getY()) {
         return false;
      } else {
         BiomeGenBase var2 = this.getBiomeGenForCoords(var1);
         return var2.getEnableSnow() ? false : (this.canSnowAtBody(var1, false) ? false : var2.canRain());
      }
   }

   public boolean b(BlockPos var1) {
      BiomeGenBase var2 = this.getBiomeGenForCoords(var1);
      return var2.isHighHumidity();
   }

   public MapStorage getMapStorage() {
      return this.mapStorage;
   }

   public void setItemData(String var1, WorldSavedData var2) {
      this.mapStorage.setData(var1, var2);
   }

   public WorldSavedData loadItemData(Class var1, String var2) {
      return this.mapStorage.loadData(var1, var2);
   }

   public int getUniqueDataId(String var1) {
      return this.mapStorage.getUniqueDataId(var1);
   }

   public void playBroadcastSound(int var1, BlockPos var2, int var3) {
      int var5 = 0;
      if (var5 < this.worldAccesses.size()) {
         ((IWorldAccess)this.worldAccesses.get(var5)).broadcastSound(var1, var2, var3);
         ++var5;
      }

   }

   public void playAuxSFX(int var1, BlockPos var2, int var3) {
      this.playAuxSFXAtEntity((EntityPlayer)null, var1, var2, var3);
   }

   public void playAuxSFXAtEntity(EntityPlayer var1, int var2, BlockPos var3, int var4) {
      try {
         int var6 = 0;
         if (var6 < this.worldAccesses.size()) {
            ((IWorldAccess)this.worldAccesses.get(var6)).playAuxSFX(var1, var2, var3, var4);
            ++var6;
         }

      } catch (Throwable var9) {
         CrashReport var7 = CrashReport.makeCrashReport(var9, "Playing level event");
         CrashReportCategory var8 = var7.makeCategory("Level event being played");
         var8.addCrashSection("Block coordinates", CrashReportCategory.getCoordinateInfo(var3));
         var8.addCrashSection("Event source", var1);
         var8.addCrashSection("Event type", var2);
         var8.addCrashSection("Event data", var4);
         throw new ReportedException(var7);
      }
   }

   public int K() {
      return 256;
   }

   public int s() {
      return this.provider.T() ? 128 : 256;
   }

   public Random setRandomSeed(int var1, int var2, int var3) {
      long var4 = (long)var1 * 341873128712L + (long)var2 * 132897987541L + this.getWorldInfo().getSeed() + (long)var3;
      this.rand.setSeed(var4);
      return this.rand;
   }

   public BlockPos getStrongholdPos(String var1, BlockPos var2) {
      return this.getChunkProvider().getStrongholdGen(this, var1, var2);
   }

   public boolean extendedLevelsInChunkCache() {
      return false;
   }

   public double getHorizon() {
      return this.worldInfo.getTerrainType() == WorldType.FLAT ? (double)0.0F : (double)63.0F;
   }

   public CrashReportCategory addWorldInfoToCrashReport(CrashReport var1) {
      CrashReportCategory var2 = var1.makeCategoryDepth("Affected level", 1);
      var2.addCrashSection("Level name", this.worldInfo == null ? "????" : this.worldInfo.getWorldName());
      var2.addCrashSectionCallable("All players", new World$3(this));
      var2.addCrashSectionCallable("Chunk stats", new World$4(this));

      try {
         this.worldInfo.addToCrashReport(var2);
      } catch (Throwable var4) {
         var2.addCrashSectionThrowable("Level Data Unobtainable", var4);
      }

      return var2;
   }

   public void sendBlockBreakProgress(int var1, BlockPos var2, int var3) {
      int var5 = 0;
      if (var5 < this.worldAccesses.size()) {
         IWorldAccess var6 = (IWorldAccess)this.worldAccesses.get(var5);
         var6.sendBlockBreakProgress(var1, var2, var3);
         ++var5;
      }

   }

   public Calendar getCurrentDate() {
      if (this.j() % 600L == 0L) {
         this.theCalendar.setTimeInMillis(MinecraftServer.getCurrentTimeMillis());
      }

      return this.theCalendar;
   }

   public void makeFireworks(double var1, double var3, double var5, double var7, double var9, double var11, NBTTagCompound var13) {
   }

   public Scoreboard getScoreboard() {
      return this.worldScoreboard;
   }

   public void updateComparatorOutputLevel(BlockPos var1, Block var2) {
      for(EnumFacing var5 : client.util.DecompilerRuntime.<EnumFacing>asIterable(EnumFacing$Plane.HORIZONTAL)) {
         BlockPos var6 = var1.offset(var5);
         if (this.isBlockLoaded(var6)) {
            IBlockState var7 = this.getBlockState(var6);
            if (Blocks.unpowered_comparator.isAssociated(var7.getBlock())) {
               var7.getBlock().onNeighborBlockChange(this, var6, var7, var2);
            } else if (var7.getBlock().isNormalCube()) {
               var6 = var6.offset(var5);
               var7 = this.getBlockState(var6);
               if (Blocks.unpowered_comparator.isAssociated(var7.getBlock())) {
                  var7.getBlock().onNeighborBlockChange(this, var6, var7, var2);
               }
            }
         }
      }

   }

   public DifficultyInstance getDifficultyForLocation(BlockPos var1) {
      long var2 = 0L;
      float var4 = 0.0F;
      if (this.isBlockLoaded(var1)) {
         var4 = this.getCurrentMoonPhaseFactorBody();
         var2 = this.getChunkFromBlockCoords(var1).getInhabitedTime();
      }

      return new DifficultyInstance(this.getDifficulty(), this.z(), var2, var4);
   }

   public EnumDifficulty getDifficulty() {
      return this.getWorldInfo().getDifficulty();
   }

   public int getSkylightSubtracted() {
      return this.skylightSubtracted;
   }

   public void setSkylightSubtracted(int var1) {
      this.skylightSubtracted = var1;
   }

   public int getLastLightningBolt() {
      return this.lastLightningBolt;
   }

   public void setLastLightningBolt(int var1) {
      this.lastLightningBolt = var1;
   }

   public boolean isFindingSpawnPoint() {
      return this.findingSpawnPoint;
   }

   public VillageCollection getVillageCollection() {
      return this.villageCollectionObj;
   }

   public WorldBorder getWorldBorder() {
      return this.worldBorder;
   }

   public boolean isSpawnChunk(int var1, int var2) {
      BlockPos var3 = this.getSpawnPoint();
      int var4 = var1 * 16 + 8 - var3.getX();
      int var5 = var2 * 16 + 8 - var3.getZ();
      short var6 = 128;
      return var4 >= -var6 && var4 <= var6 && var5 >= -var6 && var5 <= var6;
   }

   public List t(Entity var1, AxisAlignedBB var2) {
      ArrayList var4 = Lists.newArrayList();
      int var5 = MathHelper.floorDouble(var2.minX);
      int var6 = MathHelper.floorDouble(var2.maxX + (double)1.0F);
      int var7 = MathHelper.floorDouble(var2.minY);
      int var8 = MathHelper.floorDouble(var2.maxY + (double)1.0F);
      int var9 = MathHelper.floorDouble(var2.minZ);
      int var10 = MathHelper.floorDouble(var2.maxZ + (double)1.0F);
      if (var5 < var6) {
         if (var9 < var10) {
            if (this.isBlockLoaded(new BlockPos(var5, 64, var9))) {
               int var13 = var7 - 1;
               if (var13 < var8) {
                  BlockPos var14 = new BlockPos(var5, var13, var9);
                  boolean var15 = var1.isOutsideBorder();
                  boolean var16 = this.isInsideBorder(this.getWorldBorder(), var1);
                  if (var15 && var16) {
                     var1.setOutsideBorder(false);
                  }

                  if (!var15 && !var16) {
                     var1.setOutsideBorder(true);
                  }

                  if (!this.getWorldBorder().contains(var14) && var16) {
                     IBlockState var17 = Blocks.stone.getDefaultState();
                  }

                  IBlockState var19 = this.getBlockState(var14);
                  var19.getBlock().addCollisionBoxesToList(this, var14, var19, var2, var4, var1);
                  ++var13;
               }
            }

            int var12 = var9 + 1;
         }

         int var11 = var5 + 1;
      }

      return var4;
   }
}
