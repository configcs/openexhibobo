package net.minecraft.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEventData;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.INpc;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S24PacketBlockAction;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.ScoreboardSaveData;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.IThreadListener;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.village.VillageCollection;
import net.minecraft.village.VillageSiege;
import net.minecraft.world.biome.BiomeGenBase$SpawnListEntry;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.feature.WorldGeneratorBonusChest;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldServer extends World implements IThreadListener {
   public static final Logger logger = LogManager.getLogger();
   public final MinecraftServer mcServer;
   public final EntityTracker theEntityTracker;
   public final PlayerManager thePlayerManager;
   public final Set pendingTickListEntriesHashSet = Sets.newHashSet();
   public final TreeSet pendingTickListEntriesTreeSet = new TreeSet();
   public final Map entitiesByUuid = Maps.newHashMap();
   public ChunkProviderServer theChunkProviderServer;
   public boolean disableLevelSaving;
   public boolean allPlayersSleeping;
   public int updateEntityTick;
   public final Teleporter worldTeleporter;
   public final SpawnerAnimals mobSpawner = new SpawnerAnimals();
   public final VillageSiege villageSiege = new VillageSiege(this);
   public WorldServer$ServerBlockEventList[] blockEventQueue = new WorldServer$ServerBlockEventList[]{new WorldServer$ServerBlockEventList(), new WorldServer$ServerBlockEventList()};
   public int blockEventCacheIndex;
   public static final List bonusChestContent;
   public List pendingTickListEntriesThisTick = Lists.newArrayList();

   public WorldServer(MinecraftServer var1, ISaveHandler var2, WorldInfo var3, int var4, Profiler var5) {
      super(var2, var3, WorldProvider.v(var4), var5, false);
      this.mcServer = var1;
      this.theEntityTracker = new EntityTracker(this);
      this.thePlayerManager = new PlayerManager(this);
      this.provider.registerWorld(this);
      this.chunkProvider = this.createChunkProvider();
      this.worldTeleporter = new Teleporter(this);
      this.calculateInitialSkylight();
      this.calculateInitialWeatherBody();
      this.getWorldBorder().setSize(var1.getMaxWorldSize());
   }

   public World init() {
      this.mapStorage = new MapStorage(this.saveHandler);
      String var2 = VillageCollection.fileNameForProvider(this.provider);
      VillageCollection var3 = (VillageCollection)this.mapStorage.loadData(VillageCollection.class, var2);
      if (var3 == null) {
         this.villageCollectionObj = new VillageCollection(this);
         this.mapStorage.setData(var2, this.villageCollectionObj);
      }

      this.villageCollectionObj = var3;
      this.villageCollectionObj.setWorldsForAll(this);
      this.worldScoreboard = new ServerScoreboard(this.mcServer);
      ScoreboardSaveData var4 = (ScoreboardSaveData)this.mapStorage.loadData(ScoreboardSaveData.class, "scoreboard");
      if (var4 == null) {
         var4 = new ScoreboardSaveData();
         this.mapStorage.setData("scoreboard", var4);
      }

      var4.setScoreboard(this.worldScoreboard);
      ((ServerScoreboard)this.worldScoreboard).A(var4);
      this.getWorldBorder().setCenter(this.worldInfo.getBorderCenterX(), this.worldInfo.getBorderCenterZ());
      this.getWorldBorder().k(this.worldInfo.getBorderDamagePerBlock());
      this.getWorldBorder().m(this.worldInfo.getBorderSafeZone());
      this.getWorldBorder().G(this.worldInfo.getBorderWarningDistance());
      this.getWorldBorder().H(this.worldInfo.getBorderWarningTime());
      if (this.worldInfo.getBorderLerpTime() > 0L) {
         this.getWorldBorder().setTransition(this.worldInfo.getBorderSize(), this.worldInfo.getBorderLerpTarget(), this.worldInfo.getBorderLerpTime());
      }

      this.getWorldBorder().setTransition(this.worldInfo.getBorderSize());
      return this;
   }

   public void tick() {
      super.tick();
      if (this.getWorldInfo().isHardcoreModeEnabled() && this.getDifficulty() != EnumDifficulty.HARD) {
         this.getWorldInfo().setDifficulty(EnumDifficulty.HARD);
      }

      this.provider.getWorldChunkManager().cleanupCache();
      if (this.areAllPlayersAsleep()) {
         if (this.getGameRules().getBoolean("doDaylightCycle")) {
            long var1 = this.worldInfo.getWorldTime() + 24000L;
            this.worldInfo.setWorldTime(var1 - var1 % 24000L);
         }

         this.wakeAllPlayers();
      }

      this.theProfiler.startSection("mobSpawner");
      if (this.getGameRules().getBoolean("doMobSpawning") && this.worldInfo.getTerrainType() != WorldType.DEBUG_WORLD) {
         this.mobSpawner.findChunksForSpawning(this, this.f, this.p, this.worldInfo.getWorldTotalTime() % 400L == 0L);
      }

      this.theProfiler.endStartSection("chunkSource");
      this.chunkProvider.unloadQueuedChunks();
      int var3 = this.r(1.0F);
      if (var3 != this.getSkylightSubtracted()) {
         this.setSkylightSubtracted(var3);
      }

      this.worldInfo.setWorldTotalTime(this.worldInfo.getWorldTotalTime() + 1L);
      if (this.getGameRules().getBoolean("doDaylightCycle")) {
         this.worldInfo.setWorldTime(this.worldInfo.getWorldTime() + 1L);
      }

      this.theProfiler.endStartSection("tickPending");
      this.tickUpdates(false);
      this.theProfiler.endStartSection("tickBlocks");
      this.updateBlocks();
      this.theProfiler.endStartSection("chunkMap");
      this.thePlayerManager.updatePlayerInstances();
      this.theProfiler.endStartSection("village");
      this.villageCollectionObj.tick();
      this.villageSiege.tick();
      this.theProfiler.endStartSection("portalForcer");
      this.worldTeleporter.removeStalePortalLocations(this.j());
      this.theProfiler.endSection();
      this.sendQueuedBlockEvents();
   }

   public BiomeGenBase$SpawnListEntry getSpawnListEntryForTypeAt(EnumCreatureType var1, BlockPos var2) {
      List var3 = this.getChunkProvider().getPossibleCreatures(var1, var2);
      return var3 != null && !var3.isEmpty() ? (BiomeGenBase$SpawnListEntry)WeightedRandom.getRandomItem(this.rand, var3) : null;
   }

   public boolean canCreatureTypeSpawnHere(EnumCreatureType var1, BiomeGenBase$SpawnListEntry var2, BlockPos var3) {
      List var4 = this.getChunkProvider().getPossibleCreatures(var1, var3);
      return var4 != null && !var4.isEmpty() ? var4.contains(var2) : false;
   }

   public void updateAllPlayersSleepingFlag() {
      this.allPlayersSleeping = false;
      if (!this.playerEntities.isEmpty()) {
         int var2 = 0;
         int var3 = 0;
         Iterator var4 = this.playerEntities.iterator();
         if (var4.hasNext()) {
            EntityPlayer var5 = (EntityPlayer)var4.next();
            if (var5.isSpectator()) {
               ++var2;
            }

            if (var5.isPlayerSleeping()) {
               ++var3;
            }
         }

         this.allPlayersSleeping = var3 > 0 && var3 >= this.playerEntities.size() - var2;
      }

   }

   public void wakeAllPlayers() {
      this.allPlayersSleeping = false;
      Iterator var2 = this.playerEntities.iterator();
      if (var2.hasNext()) {
         EntityPlayer var3 = (EntityPlayer)var2.next();
         if (var3.isPlayerSleeping()) {
            var3.wakeUpPlayer(false, false, true);
         }
      }

      this.e();
   }

   public void e() {
      this.worldInfo.o(0);
      this.worldInfo.setRaining(false);
      this.worldInfo.a(0);
      this.worldInfo.setThundering(false);
   }

   public boolean areAllPlayersAsleep() {
      if (this.allPlayersSleeping && !this.isRemote) {
         for(EntityPlayer var3 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(this.playerEntities)) {
            if (var3.isSpectator() || !var3.isPlayerFullyAsleep()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void setInitialSpawnLocation() {
      if (this.worldInfo.n() <= 0) {
         this.worldInfo.n(this.a() + 1);
      }

      int var1 = this.worldInfo.s();
      int var2 = this.worldInfo.C();
      int var3 = 0;

      while(this.getGroundAboveSeaLevel(new BlockPos(var1, 0, var2)).getMaterial() == Material.air) {
         var1 += this.rand.nextInt(8) - this.rand.nextInt(8);
         var2 += this.rand.nextInt(8) - this.rand.nextInt(8);
         ++var3;
         if (var3 == 10000) {
            break;
         }
      }

      this.worldInfo.v(var1);
      this.worldInfo.k(var2);
   }

   public void updateBlocks() {
      super.updateBlocks();
      if (this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
         Iterator var2 = this.activeChunkSet.iterator();
         if (var2.hasNext()) {
            ChunkCoordIntPair var3 = (ChunkCoordIntPair)var2.next();
            this.getChunkFromChunkCoords(var3.chunkXPos, var3.chunkZPos).B(false);
         }
      }

      int var21 = 0;
      int var23 = 0;
      Iterator var4 = this.activeChunkSet.iterator();
      if (var4.hasNext()) {
         ChunkCoordIntPair var5 = (ChunkCoordIntPair)var4.next();
         int var6 = var5.chunkXPos * 16;
         int var7 = var5.chunkZPos * 16;
         this.theProfiler.startSection("getChunk");
         Chunk var8 = this.getChunkFromChunkCoords(var5.chunkXPos, var5.chunkZPos);
         this.playMoodSoundAndCheckLight(var6, var7, var8);
         this.theProfiler.endStartSection("tickChunk");
         var8.B(false);
         this.theProfiler.endStartSection("thunder");
         if (this.rand.nextInt(100000) == 0 && this.isRaining() && this.isThundering()) {
            this.updateLCG = this.updateLCG * 3 + 1013904223;
            int var9 = this.updateLCG >> 2;
            BlockPos var10 = this.adjustPosToNearbyEntity(new BlockPos(var6 + (var9 & 15), 0, var7 + (var9 >> 8 & 15)));
            if (this.isRainingAt(var10)) {
               this.addWeatherEffect(new EntityLightningBolt(this, (double)var10.getX(), (double)var10.getY(), (double)var10.getZ()));
            }
         }

         this.theProfiler.endStartSection("iceandsnow");
         if (this.rand.nextInt(16) == 0) {
            this.updateLCG = this.updateLCG * 3 + 1013904223;
            int var25 = this.updateLCG >> 2;
            BlockPos var27 = this.getPrecipitationHeight(new BlockPos(var6 + (var25 & 15), 0, var7 + (var25 >> 8 & 15)));
            BlockPos var11 = var27.down();
            if (this.C(var11)) {
               this.setBlockState(var11, Blocks.ice.getDefaultState());
            }

            if (this.isRaining() && this.canSnowAtBody(var27, true)) {
               this.setBlockState(var27, Blocks.snow_layer.getDefaultState());
            }

            if (this.isRaining() && this.getBiomeGenForCoords(var11).canRain()) {
               this.getBlockState(var11).getBlock().fillWithRain(this, var11);
            }
         }

         this.theProfiler.endStartSection("tickBlocks");
         int var26 = this.getGameRules().getInt("randomTickSpeed");
         if (var26 > 0) {
            ExtendedBlockStorage[] var28 = var8.getBlockStorageArray();
            int var29 = var28.length;
            int var12 = 0;
            if (var12 < var29) {
               ExtendedBlockStorage var13 = var28[var12];
               if (var13 != null && var13.getNeedsRandomTick()) {
                  int var14 = 0;
                  if (var14 < var26) {
                     this.updateLCG = this.updateLCG * 3 + 1013904223;
                     int var15 = this.updateLCG >> 2;
                     int var16 = var15 & 15;
                     int var17 = var15 >> 8 & 15;
                     int var18 = var15 >> 16 & 15;
                     ++var23;
                     IBlockState var19 = var13.get(var16, var18, var17);
                     Block var20 = var19.getBlock();
                     if (var20.getTickRandomly()) {
                        ++var21;
                        var20.randomTick(this, new BlockPos(var16 + var6, var18 + var13.getYLocation(), var17 + var7), var19, this.rand);
                     }

                     ++var14;
                  }
               }

               ++var12;
            }
         }

         this.theProfiler.endSection();
      }

   }

   public BlockPos adjustPosToNearbyEntity(BlockPos var1) {
      BlockPos var2 = this.getPrecipitationHeight(var1);
      AxisAlignedBB var3 = (new AxisAlignedBB(var2, new BlockPos(var2.getX(), this.K(), var2.getZ()))).p((double)3.0F, (double)3.0F, (double)3.0F);
      List var4 = this.getEntitiesWithinAABB(EntityLivingBase.class, var3, new WorldServer$1(this));
      return !var4.isEmpty() ? ((EntityLivingBase)var4.get(this.rand.nextInt(var4.size()))).getPosition() : var2;
   }

   public boolean isBlockTickPending(BlockPos var1, Block var2) {
      NextTickListEntry var3 = new NextTickListEntry(var1, var2);
      return this.pendingTickListEntriesThisTick.contains(var3);
   }

   public void scheduleUpdate(BlockPos var1, Block var2, int var3) {
      this.updateBlockTick(var1, var2, var3, 0);
   }

   public void updateBlockTick(BlockPos var1, Block var2, int var3, int var4) {
      NextTickListEntry var5 = new NextTickListEntry(var1, var2);
      byte var6 = 0;
      if (this.scheduledUpdatesAreImmediate && var2.getMaterial() != Material.air) {
         if (var2.m()) {
            var6 = 8;
            if (this.isAreaLoaded(var5.position.add(-var6, -var6, -var6), var5.position.add(var6, var6, var6))) {
               IBlockState var7 = this.getBlockState(var5.position);
               if (var7.getBlock().getMaterial() != Material.air && var7.getBlock() == var5.getBlock()) {
                  var7.getBlock().updateTick(this, var5.position, var7, this.rand);
               }
            }

            return;
         }

         var3 = 1;
      }

      if (this.isAreaLoaded(var1.add(-var6, -var6, -var6), var1.add(var6, var6, var6))) {
         if (var2.getMaterial() != Material.air) {
            var5.setScheduledTime((long)var3 + this.worldInfo.getWorldTotalTime());
            var5.setPriority(var4);
         }

         if (!this.pendingTickListEntriesHashSet.contains(var5)) {
            this.pendingTickListEntriesHashSet.add(var5);
            this.pendingTickListEntriesTreeSet.add(var5);
         }
      }

   }

   public void scheduleBlockUpdate(BlockPos var1, Block var2, int var3, int var4) {
      NextTickListEntry var5 = new NextTickListEntry(var1, var2);
      var5.setPriority(var4);
      if (var2.getMaterial() != Material.air) {
         var5.setScheduledTime((long)var3 + this.worldInfo.getWorldTotalTime());
      }

      if (!this.pendingTickListEntriesHashSet.contains(var5)) {
         this.pendingTickListEntriesHashSet.add(var5);
         this.pendingTickListEntriesTreeSet.add(var5);
      }

   }

   public void updateEntities() {
      if (this.playerEntities.isEmpty()) {
         if (this.updateEntityTick++ >= 1200) {
            return;
         }
      } else {
         this.resetUpdateEntityTick();
      }

      super.updateEntities();
   }

   public void resetUpdateEntityTick() {
      this.updateEntityTick = 0;
   }

   public boolean tickUpdates(boolean var1) {
      if (this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
         return false;
      } else {
         int var3 = this.pendingTickListEntriesTreeSet.size();
         if (var3 != this.pendingTickListEntriesHashSet.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
         } else {
            if (var3 > 1000) {
               var3 = 1000;
            }

            this.theProfiler.startSection("cleaning");

            for(int var4 = 0; var4 < var3; ++var4) {
               NextTickListEntry var5 = (NextTickListEntry)this.pendingTickListEntriesTreeSet.first();
               if (!var1 && var5.scheduledTime > this.worldInfo.getWorldTotalTime()) {
                  break;
               }

               this.pendingTickListEntriesTreeSet.remove(var5);
               this.pendingTickListEntriesHashSet.remove(var5);
               this.pendingTickListEntriesThisTick.add(var5);
            }

            this.theProfiler.endSection();
            this.theProfiler.startSection("ticking");
            Iterator var12 = this.pendingTickListEntriesThisTick.iterator();

            while(var12.hasNext()) {
               NextTickListEntry var13 = (NextTickListEntry)var12.next();
               var12.remove();
               byte var6 = 0;
               if (this.isAreaLoaded(var13.position.add(-var6, -var6, -var6), var13.position.add(var6, var6, var6))) {
                  IBlockState var7 = this.getBlockState(var13.position);
                  if (var7.getBlock().getMaterial() != Material.air && Block.isEqualTo(var7.getBlock(), var13.getBlock())) {
                     try {
                        var7.getBlock().updateTick(this, var13.position, var7, this.rand);
                     } catch (Throwable var11) {
                        CrashReport var9 = CrashReport.makeCrashReport(var11, "Exception while ticking a block");
                        CrashReportCategory var10 = var9.makeCategory("Block being ticked");
                        CrashReportCategory.addBlockInfo(var10, var13.position, var7);
                        throw new ReportedException(var9);
                     }
                  }
               } else {
                  this.scheduleUpdate(var13.position, var13.getBlock(), 0);
               }
            }

            this.theProfiler.endSection();
            this.pendingTickListEntriesThisTick.clear();
            return !this.pendingTickListEntriesTreeSet.isEmpty();
         }
      }
   }

   public List getPendingBlockUpdates(Chunk var1, boolean var2) {
      ChunkCoordIntPair var3 = var1.getChunkCoordIntPair();
      int var4 = (var3.chunkXPos << 4) - 2;
      int var5 = var4 + 16 + 2;
      int var6 = (var3.chunkZPos << 4) - 2;
      int var7 = var6 + 16 + 2;
      return this.q(new StructureBoundingBox(var4, 0, var6, var5, 256, var7), var2);
   }

   public List q(StructureBoundingBox var1, boolean var2) {
      ArrayList var4 = null;
      int var5 = 0;
      if (var5 < 2) {
         if (var5 == 0) {
            Iterator var6 = this.pendingTickListEntriesTreeSet.iterator();
         }

         Iterator var10 = this.pendingTickListEntriesThisTick.iterator();
         if (var10.hasNext()) {
            NextTickListEntry var7 = (NextTickListEntry)var10.next();
            BlockPos var8 = var7.position;
            if (var8.getX() >= var1.minX && var8.getX() < var1.maxX && var8.getZ() >= var1.minZ && var8.getZ() < var1.maxZ) {
               if (var2) {
                  this.pendingTickListEntriesHashSet.remove(var7);
                  var10.remove();
               }

               if (var4 == null) {
                  var4 = Lists.newArrayList();
               }

               var4.add(var7);
            }
         }

         ++var5;
      }

      return var4;
   }

   public void updateEntityWithOptionalForce(Entity var1, boolean var2) {
      if (!this.canSpawnAnimals() && (var1 instanceof EntityAnimal || var1 instanceof EntityWaterMob)) {
         var1.setDead();
      }

      if (!this.Q() && var1 instanceof INpc) {
         var1.setDead();
      }

      super.updateEntityWithOptionalForce(var1, var2);
   }

   public boolean Q() {
      return this.mcServer.getCanSpawnNPCs();
   }

   public boolean canSpawnAnimals() {
      return this.mcServer.getCanSpawnAnimals();
   }

   public IChunkProvider createChunkProvider() {
      IChunkLoader var1 = this.saveHandler.getChunkLoader(this.provider);
      this.theChunkProviderServer = new ChunkProviderServer(this, var1, this.provider.createChunkGenerator());
      return this.theChunkProviderServer;
   }

   public List getTileEntitiesIn(int var1, int var2, int var3, int var4, int var5, int var6) {
      ArrayList var8 = Lists.newArrayList();
      int var9 = 0;
      if (var9 < this.c.size()) {
         TileEntity var10 = (TileEntity)this.c.get(var9);
         BlockPos var11 = var10.getPos();
         if (var11.getX() >= var1 && var11.getY() >= var2 && var11.getZ() >= var3 && var11.getX() < var4 && var11.getY() < var5 && var11.getZ() < var6) {
            var8.add(var10);
         }

         ++var9;
      }

      return var8;
   }

   public boolean canMineBlockBody(EntityPlayer var1, BlockPos var2) {
      return !this.mcServer.isBlockProtected(this, var2, var1) && this.getWorldBorder().contains(var2);
   }

   public void initialize(WorldSettings var1) {
      if (!this.worldInfo.isInitialized()) {
         try {
            this.createSpawnPosition(var1);
            if (this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
               this.setDebugWorldSettings();
            }

            super.initialize(var1);
         } catch (Throwable var6) {
            CrashReport var3 = CrashReport.makeCrashReport(var6, "Exception initializing level");

            try {
               this.addWorldInfoToCrashReport(var3);
            } catch (Throwable var5) {
            }

            throw new ReportedException(var3);
         }

         this.worldInfo.setServerInitialized(true);
      }

   }

   public void setDebugWorldSettings() {
      this.worldInfo.setMapFeaturesEnabled(false);
      this.worldInfo.setAllowCommands(true);
      this.worldInfo.setRaining(false);
      this.worldInfo.setThundering(false);
      this.worldInfo.T(1000000000);
      this.worldInfo.setWorldTime(6000L);
      this.worldInfo.setGameType(WorldSettings$GameType.SPECTATOR);
      this.worldInfo.setHardcore(false);
      this.worldInfo.setDifficulty(EnumDifficulty.PEACEFUL);
      this.worldInfo.setDifficultyLocked(true);
      this.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
   }

   public void createSpawnPosition(WorldSettings var1) {
      if (!this.provider.J()) {
         this.worldInfo.setSpawn(BlockPos.ORIGIN.up(this.provider.getAverageGroundLevel()));
      }

      if (this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
         this.worldInfo.setSpawn(BlockPos.ORIGIN.up());
      }

      this.findingSpawnPoint = true;
      WorldChunkManager var3 = this.provider.getWorldChunkManager();
      List var4 = var3.getBiomesToSpawnIn();
      Random var5 = new Random(this.getTotalWorldTime());
      BlockPos var6 = var3.findBiomePosition(0, 0, 256, var4, var5);
      int var7 = 0;
      int var8 = this.provider.getAverageGroundLevel();
      int var9 = 0;
      if (var6 != null) {
         var7 = var6.getX();
         var9 = var6.getZ();
      }

      logger.warn("Unable to find spawn biome");
      int var10 = 0;

      while(!this.provider.canCoordinateBeSpawn(var7, var9)) {
         var7 += var5.nextInt(64) - var5.nextInt(64);
         var9 += var5.nextInt(64) - var5.nextInt(64);
         ++var10;
         if (var10 == 1000) {
            break;
         }
      }

      this.worldInfo.setSpawn(new BlockPos(var7, var8, var9));
      this.findingSpawnPoint = false;
      if (var1.q()) {
         this.createBonusChest();
      }

   }

   public void createBonusChest() {
      WorldGeneratorBonusChest var2 = new WorldGeneratorBonusChest(bonusChestContent, 10);

      for(int var3 = 0; var3 < 10; ++var3) {
         int var4 = this.worldInfo.s() + this.rand.nextInt(6) - this.rand.nextInt(6);
         int var5 = this.worldInfo.C() + this.rand.nextInt(6) - this.rand.nextInt(6);
         BlockPos var6 = this.getTopSolidOrLiquidBlock(new BlockPos(var4, 0, var5)).up();
         if (var2.generate(this, this.rand, var6)) {
            break;
         }
      }

   }

   public BlockPos getSpawnCoordinate() {
      return this.provider.getSpawnCoordinate();
   }

   public void saveAllChunks(boolean var1, IProgressUpdate var2) throws MinecraftException {
      if (this.chunkProvider.canSave()) {
         if (var2 != null) {
            var2.displaySavingString("Saving level");
         }

         this.saveLevel();
         if (var2 != null) {
            var2.displayLoadingString("Saving chunks");
         }

         this.chunkProvider.saveChunks(var1, var2);
         Iterator var4 = Lists.newArrayList(this.theChunkProviderServer.O()).iterator();
         if (var4.hasNext()) {
            Chunk var5 = (Chunk)var4.next();
            if (var5 != null && !this.thePlayerManager.hasPlayerInstance(var5.xPosition, var5.zPosition)) {
               this.theChunkProviderServer.dropChunk(var5.xPosition, var5.zPosition);
            }
         }
      }

   }

   public void saveChunkData() {
      if (this.chunkProvider.canSave()) {
         this.chunkProvider.saveExtraData();
      }

   }

   public void saveLevel() throws MinecraftException {
      this.checkSessionLock();
      this.worldInfo.setBorderSize(this.getWorldBorder().getDiameter());
      this.worldInfo.getBorderCenterX(this.getWorldBorder().getCenterX());
      this.worldInfo.getBorderCenterZ(this.getWorldBorder().getCenterZ());
      this.worldInfo.setBorderSafeZone(this.getWorldBorder().O());
      this.worldInfo.setBorderDamagePerBlock(this.getWorldBorder().z());
      this.worldInfo.setBorderWarningDistance(this.getWorldBorder().e());
      this.worldInfo.setBorderWarningTime(this.getWorldBorder().C());
      this.worldInfo.setBorderLerpTarget(this.getWorldBorder().getTargetSize());
      this.worldInfo.setBorderLerpTime(this.getWorldBorder().getTimeUntilTarget());
      this.saveHandler.saveWorldInfoWithPlayer(this.worldInfo, this.mcServer.getConfigurationManager().getHostPlayerData());
      this.mapStorage.saveAllData();
   }

   public void onEntityAdded(Entity var1) {
      super.onEntityAdded(var1);
      this.entitiesById.addKey(var1.getEntityId(), var1);
      this.entitiesByUuid.put(var1.getUniqueID(), var1);
      Entity[] var3 = var1.getParts();
      if (var3 != null) {
         int var4 = 0;
         if (var4 < var3.length) {
            this.entitiesById.addKey(var3[var4].getEntityId(), var3[var4]);
            ++var4;
         }
      }

   }

   public void onEntityRemoved(Entity var1) {
      super.onEntityRemoved(var1);
      this.entitiesById.removeObject(var1.getEntityId());
      this.entitiesByUuid.remove(var1.getUniqueID());
      Entity[] var3 = var1.getParts();
      if (var3 != null) {
         for(int var4 = 0; var4 < var3.length; ++var4) {
            this.entitiesById.removeObject(var3[var4].getEntityId());
         }
      }

   }

   public boolean addWeatherEffect(Entity var1) {
      if (super.addWeatherEffect(var1)) {
         this.mcServer.getConfigurationManager().sendToAllNear(var1.posX, var1.posY, var1.posZ, (double)512.0F, this.provider.getDimensionId(), new S2CPacketSpawnGlobalEntity(var1));
         return true;
      } else {
         return false;
      }
   }

   public void setEntityState(Entity var1, byte var2) {
      this.getEntityTracker().d(var1, new S19PacketEntityStatus(var1, var2));
   }

   public Explosion newExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
      Explosion var12 = new Explosion(this, var1, var2, var4, var6, var8, var9, var10);
      var12.doExplosionA();
      var12.doExplosionB(false);
      if (!var10) {
         var12.clearAffectedBlockPositions();
      }

      Iterator var13 = this.playerEntities.iterator();
      if (var13.hasNext()) {
         EntityPlayer var14 = (EntityPlayer)var13.next();
         if (var14.getDistanceSq(var2, var4, var6) < (double)4096.0F) {
            ((EntityPlayerMP)var14).playerNetServerHandler.sendPacket(new S27PacketExplosion(var2, var4, var6, var8, var12.getAffectedBlockPositions(), (Vec3)var12.getPlayerKnockbackMap().get(var14)));
         }
      }

      return var12;
   }

   public void addBlockEvent(BlockPos var1, Block var2, int var3, int var4) {
      BlockEventData var6 = new BlockEventData(var1, var2, var3, var4);

      for(BlockEventData var8 : client.util.DecompilerRuntime.<BlockEventData>asIterable(this.blockEventQueue[this.blockEventCacheIndex])) {
         if (var8.equals(var6)) {
            return;
         }
      }

      this.blockEventQueue[this.blockEventCacheIndex].add(var6);
   }

   public void sendQueuedBlockEvents() {
      if (!this.blockEventQueue[this.blockEventCacheIndex].isEmpty()) {
         int var2 = this.blockEventCacheIndex;
         this.blockEventCacheIndex ^= 1;
         Iterator var3 = this.blockEventQueue[var2].iterator();
         if (var3.hasNext()) {
            BlockEventData var4 = (BlockEventData)var3.next();
            if (this.fireBlockEvent(var4)) {
               this.mcServer.getConfigurationManager().sendToAllNear((double)var4.getPosition().getX(), (double)var4.getPosition().getY(), (double)var4.getPosition().getZ(), (double)64.0F, this.provider.getDimensionId(), new S24PacketBlockAction(var4.getPosition(), var4.getBlock(), var4.Q(), var4.v()));
            }
         }

         this.blockEventQueue[var2].clear();
      }

   }

   public boolean fireBlockEvent(BlockEventData var1) {
      IBlockState var2 = this.getBlockState(var1.getPosition());
      return var2.getBlock() == var1.getBlock() ? var2.getBlock().onBlockEventReceived(this, var1.getPosition(), var2, var1.Q(), var1.v()) : false;
   }

   public void flush() {
      this.saveHandler.flush();
   }

   public void v() {
      boolean var2 = this.isRaining();
      super.v();
      if (this.prevRainingStrength != this.rainingStrength) {
         this.mcServer.getConfigurationManager().sendPacketToAllPlayersInDimension(new S2BPacketChangeGameState(7, this.rainingStrength), this.provider.getDimensionId());
      }

      if (this.prevThunderingStrength != this.thunderingStrength) {
         this.mcServer.getConfigurationManager().sendPacketToAllPlayersInDimension(new S2BPacketChangeGameState(8, this.thunderingStrength), this.provider.getDimensionId());
      }

      if (var2 != this.isRaining()) {
         if (var2) {
            this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(2, 0.0F));
         } else {
            this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(1, 0.0F));
         }

         this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(7, this.rainingStrength));
         this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(8, this.thunderingStrength));
      }

   }

   public int getRenderDistanceChunks() {
      return this.mcServer.getConfigurationManager().getViewDistance();
   }

   public MinecraftServer getMinecraftServer() {
      return this.mcServer;
   }

   public EntityTracker getEntityTracker() {
      return this.theEntityTracker;
   }

   public PlayerManager getPlayerManager() {
      return this.thePlayerManager;
   }

   public Teleporter getDefaultTeleporter() {
      return this.worldTeleporter;
   }

   public void spawnParticle(EnumParticleTypes var1, double var2, double var4, double var6, int var8, double var9, double var11, double var13, double var15, int[] var17) {
      this.spawnParticle(var1, false, var2, var4, var6, var8, var9, var11, var13, var15, var17);
   }

   public void spawnParticle(EnumParticleTypes var1, boolean var2, double var3, double var5, double var7, int var9, double var10, double var12, double var14, double var16, int[] var18) {
      S2APacketParticles var20 = new S2APacketParticles(var1, var2, (float)var3, (float)var5, (float)var7, (float)var10, (float)var12, (float)var14, (float)var16, var9, var18);

      for(int var21 = 0; var21 < this.playerEntities.size(); ++var21) {
         EntityPlayerMP var22 = (EntityPlayerMP)this.playerEntities.get(var21);
         BlockPos var23 = var22.getPosition();
         double var24 = var23.X(var3, var5, var7);
         if (var24 <= (double)256.0F || var2 && var24 <= (double)65536.0F) {
            var22.playerNetServerHandler.sendPacket(var20);
         }
      }

   }

   public Entity getEntityFromUuid(UUID var1) {
      return (Entity)this.entitiesByUuid.get(var1);
   }

   public ListenableFuture addScheduledTask(Runnable var1) {
      return this.mcServer.addScheduledTask(var1);
   }

   public boolean isCallingFromMinecraftThread() {
      return this.mcServer.isCallingFromMinecraftThread();
   }

   static {
      bonusChestContent = Lists.newArrayList(new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.stick, 0, 1, 3, 10), new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.planks), 0, 1, 3, 10), new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.log), 0, 1, 3, 10), new WeightedRandomChestContent(Items.stone_axe, 0, 1, 1, 3), new WeightedRandomChestContent(Items.wooden_axe, 0, 1, 1, 5), new WeightedRandomChestContent(Items.stone_pickaxe, 0, 1, 1, 3), new WeightedRandomChestContent(Items.wooden_pickaxe, 0, 1, 1, 5), new WeightedRandomChestContent(Items.apple, 0, 2, 3, 5), new WeightedRandomChestContent(Items.bread, 0, 2, 3, 3), new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.log2), 0, 1, 3, 10)});
   }
}
