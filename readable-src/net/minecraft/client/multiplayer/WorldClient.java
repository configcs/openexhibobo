package net.minecraft.client.multiplayer;

import client.gui.CustomContainerGuiLoader;
import client.minecraft.ClientPlayerController;
import client.minecraft.DynamicLights;
import client.minecraft.ServerStateCache;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSoundMinecart;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EntityFirework$StarterFX;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.src.Config;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.SaveDataMemoryStorage;
import net.minecraft.world.storage.SaveHandlerMP;
import net.minecraft.world.storage.WorldInfo;

public class WorldClient extends World {
   public final NetHandlerPlayClient sendQueue;
   public ChunkProviderClient clientChunkProvider;
   public final Set entityList = Sets.newHashSet();
   public final Set entitySpawnQueue = Sets.newHashSet();
   public final Minecraft mc = Minecraft.getMinecraft();
   public final Set previousActiveChunkSet = Sets.newHashSet();
   public final ServerStateCache E = new ServerStateCache();
   public boolean y = false;
   public int G = 0;

   public WorldClient(NetHandlerPlayClient var1, WorldSettings var2, int var3, EnumDifficulty var4, Profiler var5) {
      super(new SaveHandlerMP(), new WorldInfo(var2, "MpServer"), WorldProvider.v(var3), var5, true);
      this.sendQueue = var1;
      this.getWorldInfo().setDifficulty(var4);
      this.provider.registerWorld(this);
      this.setSpawnPoint(new BlockPos(8, 64, 8));
      this.chunkProvider = this.createChunkProvider();
      this.mapStorage = new SaveDataMemoryStorage();
      this.calculateInitialSkylight();
      this.calculateInitialWeatherBody();
      if (this.mc.playerController != null && this.mc.playerController.getClass() == PlayerControllerMP.class) {
         this.mc.playerController = new ClientPlayerController(this.mc, var1);
         CustomContainerGuiLoader.updatePlayerController((ClientPlayerController)this.mc.playerController);
      }

   }

   public boolean setBlockState(BlockPos var1, IBlockState var2, int var3) {
      this.y = this.w();
      boolean var4 = super.setBlockState(var1, var2, var3);
      if (var4 && this.E.isTracking()) {
         this.E.retainKnownServerState(var1, var2, this.mc.thePlayer);
      }

      this.y = false;
      return var4;
   }

   public void z(BlockPos var1, IBlockState var2, int var3) {
      this.E.isBlockPos(var1, var2);
      super.setBlockState(var1, var2, var3);
   }

   public void Y(BlockPos var1, IBlockState var2, Vec3 var3) {
      IBlockState var4 = this.getBlockState(var1);
      if (var4 != var2) {
         super.setBlockState(var1, var2, 19);
         EntityPlayerSP var5 = Minecraft.getMinecraft().thePlayer;
         if (var5 != null && var5.worldObj == this) {
            AxisAlignedBB var6 = var2.getBlock().getCollisionBoundingBox(this, var1, var2);
            if (var6 != null && ((EntityPlayer)var5).getEntityBoundingBox().intersectsWith(var6)) {
               ((EntityPlayer)var5).setPositionAndUpdate(var3.xCoord, var3.yCoord, var3.zCoord);
            }
         }
      }

   }

   public boolean N(EntityPlayerSP var1, BlockPos var2, IBlockState var3) {
      if (var3.getBlock() == Blocks.air) {
         return false;
      } else {
         AxisAlignedBB var4 = var3.getBlock().getCollisionBoundingBox(this, var2, var3);
         if (var4 == null) {
            return false;
         } else {
            AxisAlignedBB var5 = var1.getEntityBoundingBox();
            return var5.intersectsWith(var4);
         }
      }
   }

   public void tick() {
      super.tick();
      ++this.G;
      this.setTotalWorldTime(this.j() + 1L);
      if (this.getGameRules().getBoolean("doDaylightCycle")) {
         this.setWorldTime(this.z() + 1L);
      }

      this.theProfiler.startSection("reEntryProcessing");

      for(int var2 = 0; var2 < 10 && !this.entitySpawnQueue.isEmpty(); ++var2) {
         Entity var3 = (Entity)this.entitySpawnQueue.iterator().next();
         this.entitySpawnQueue.remove(var3);
         if (!this.loadedEntityList.contains(var3)) {
            this.spawnEntityInWorld(var3);
         }
      }

      this.theProfiler.endStartSection("chunkCache");
      this.clientChunkProvider.unloadQueuedChunks();
      this.theProfiler.endStartSection("blocks");
      this.updateBlocks();
      this.theProfiler.endSection();
   }

   public void invalidateBlockReceiveRegion(int var1, int var2, int var3, int var4, int var5, int var6) {
   }

   public IChunkProvider createChunkProvider() {
      this.clientChunkProvider = new ChunkProviderClient(this);
      return this.clientChunkProvider;
   }

   public void updateBlocks() {
      super.updateBlocks();
      this.previousActiveChunkSet.retainAll(this.activeChunkSet);
      if (this.previousActiveChunkSet.size() == this.activeChunkSet.size()) {
         this.previousActiveChunkSet.clear();
      }

      int var2 = 0;
      Iterator var3 = this.activeChunkSet.iterator();
      if (var3.hasNext()) {
         ChunkCoordIntPair var4 = (ChunkCoordIntPair)var3.next();
         if (!this.previousActiveChunkSet.contains(var4)) {
            int var5 = var4.chunkXPos * 16;
            int var6 = var4.chunkZPos * 16;
            this.theProfiler.startSection("getChunk");
            Chunk var7 = this.getChunkFromChunkCoords(var4.chunkXPos, var4.chunkZPos);
            this.playMoodSoundAndCheckLight(var5, var6, var7);
            this.theProfiler.endSection();
            this.previousActiveChunkSet.add(var4);
            ++var2;
            if (var2 >= 10) {
               return;
            }
         }
      }

   }

   public void doPreChunk(int var1, int var2, boolean var3) {
      if (var3) {
         this.clientChunkProvider.loadChunk(var1, var2);
      } else {
         this.clientChunkProvider.unloadChunk(var1, var2);
      }

      if (!var3) {
         this.markBlockRangeForRenderUpdate(var1 * 16, 0, var2 * 16, var1 * 16 + 15, 256, var2 * 16 + 15);
      }

   }

   public boolean spawnEntityInWorld(Entity var1) {
      boolean var3 = super.spawnEntityInWorld(var1);
      this.entityList.add(var1);
      if (!var3) {
         this.entitySpawnQueue.add(var1);
      } else if (var1 instanceof EntityMinecart) {
         this.mc.getSoundHandler().playSound(new MovingSoundMinecart((EntityMinecart)var1));
      }

      return var3;
   }

   public void removeEntity(Entity var1) {
      super.removeEntity(var1);
      this.entityList.remove(var1);
   }

   public void onEntityAdded(Entity var1) {
      super.onEntityAdded(var1);
      this.entitySpawnQueue.remove(var1);
   }

   public void onEntityRemoved(Entity var1) {
      super.onEntityRemoved(var1);
      boolean var3 = false;
      if (this.entityList.contains(var1)) {
         if (var1.isEntityAlive()) {
            this.entitySpawnQueue.add(var1);
            var3 = true;
         }

         this.entityList.remove(var1);
      }

   }

   public void addEntityToWorld(int var1, Entity var2) {
      Entity var3 = this.getEntityByID(var1);
      if (var3 != null) {
         this.removeEntity(var3);
      }

      this.entityList.add(var2);
      var2.setEntityId(var1);
      if (!this.spawnEntityInWorld(var2)) {
         this.entitySpawnQueue.add(var2);
      }

      this.entitiesById.addKey(var1, var2);
   }

   public Entity getEntityByID(int var1) {
      return (Entity)(var1 == this.mc.thePlayer.getEntityId() ? this.mc.thePlayer : super.getEntityByID(var1));
   }

   public Entity removeEntityFromWorld(int var1) {
      Entity var2 = (Entity)this.entitiesById.removeObject(var1);
      if (var2 != null) {
         this.entityList.remove(var2);
         this.removeEntity(var2);
      }

      return var2;
   }

   public boolean invalidateRegionAndSetBlock(BlockPos var1, IBlockState var2) {
      this.invalidateBlockReceiveRegion(var1.getX(), var1.getY(), var1.getZ(), var1.getX(), var1.getY(), var1.getZ());
      return super.setBlockState(var1, var2, 3);
   }

   public void sendQuittingDisconnectingPacket() {
      this.sendQueue.getNetworkManager().closeChannel(new ChatComponentText("Quitting"));
   }

   public void v() {
   }

   public int getRenderDistanceChunks() {
      return this.mc.gameSettings.renderDistanceChunks;
   }

   public void doVoidFogParticles(int var1, int var2, int var3) {
      byte var5 = 16;
      Random var6 = new Random();
      ItemStack var7 = this.mc.thePlayer.getHeldItem();
      boolean var8 = this.mc.playerController.getCurrentGameType() == WorldSettings$GameType.CREATIVE && var7 != null && Block.getBlockFromItem(var7.getItem()) == Blocks.barrier;
      BlockPos$MutableBlockPos var9 = new BlockPos$MutableBlockPos();
      int var10 = 0;
      if (var10 < 100) {
         int var11 = var1 + this.rand.nextInt(var5) - this.rand.nextInt(var5);
         int var12 = var2 + this.rand.nextInt(var5) - this.rand.nextInt(var5);
         int var13 = var3 + this.rand.nextInt(var5) - this.rand.nextInt(var5);
         var9.set(var11, var12, var13);
         IBlockState var14 = this.getBlockState(var9);
         var14.getBlock().randomDisplayTick(this, var9, var14, var6);
         if (var8 && var14.getBlock() == Blocks.barrier) {
            this.spawnParticle(EnumParticleTypes.BARRIER, (double)((float)var11 + 0.5F), (double)((float)var12 + 0.5F), (double)((float)var13 + 0.5F), (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }

         ++var10;
      }

   }

   public void removeAllEntities() {
      this.loadedEntityList.removeAll(this.unloadedEntityList);

      for(int var2 = 0; var2 < this.unloadedEntityList.size(); ++var2) {
         Entity var3 = (Entity)this.unloadedEntityList.get(var2);
         int var4 = var3.chunkCoordX;
         int var5 = var3.chunkCoordZ;
         if (var3.addedToChunk && this.isChunkLoaded(var4, var5, true)) {
            this.getChunkFromChunkCoords(var4, var5).removeEntity(var3);
         }
      }

      for(int var6 = 0; var6 < this.unloadedEntityList.size(); ++var6) {
         this.onEntityRemoved((Entity)this.unloadedEntityList.get(var6));
      }

      this.unloadedEntityList.clear();

      for(int var7 = 0; var7 < this.loadedEntityList.size(); ++var7) {
         Entity var8 = (Entity)this.loadedEntityList.get(var7);
         if (var8.ridingEntity != null) {
            if (!var8.ridingEntity.isDead && var8.ridingEntity.riddenByEntity == var8) {
               continue;
            }

            var8.ridingEntity.riddenByEntity = null;
            var8.ridingEntity = null;
         }

         if (var8.isDead) {
            int var9 = var8.chunkCoordX;
            int var10 = var8.chunkCoordZ;
            if (var8.addedToChunk && this.isChunkLoaded(var9, var10, true)) {
               this.getChunkFromChunkCoords(var9, var10).removeEntity(var8);
            }

            this.loadedEntityList.remove(var7--);
            this.onEntityRemoved(var8);
         }
      }

   }

   public CrashReportCategory addWorldInfoToCrashReport(CrashReport var1) {
      CrashReportCategory var2 = super.addWorldInfoToCrashReport(var1);
      var2.addCrashSectionCallable("Forced entities", new WorldClient$1(this));
      var2.addCrashSectionCallable("Retry entities", new WorldClient$2(this));
      var2.addCrashSectionCallable("Server brand", new WorldClient$3(this));
      var2.addCrashSectionCallable("Server type", new WorldClient$4(this));
      return var2;
   }

   public void playSoundAtPos(BlockPos var1, String var2, float var3, float var4, boolean var5) {
      this.playSound((double)var1.getX() + (double)0.5F, (double)var1.getY() + (double)0.5F, (double)var1.getZ() + (double)0.5F, var2, var3, var4, var5);
   }

   public void playSound(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10) {
      double var12 = this.mc.getRenderViewEntity().getDistanceSq(var1, var3, var5);
      PositionedSoundRecord var14 = new PositionedSoundRecord(new ResourceLocation(var7), var8, var9, (float)var1, (float)var3, (float)var5);
      if (var10 && var12 > (double)100.0F) {
         double var15 = Math.sqrt(var12) / (double)40.0F;
         this.mc.getSoundHandler().playDelayedSound(var14, (int)(var15 * (double)20.0F));
      }

      this.mc.getSoundHandler().playSound(var14);
   }

   public void makeFireworks(double var1, double var3, double var5, double var7, double var9, double var11, NBTTagCompound var13) {
      this.mc.effectRenderer.addEffect(new EntityFirework$StarterFX(this, var1, var3, var5, var7, var9, var11, this.mc.effectRenderer, var13));
   }

   public void setWorldScoreboard(Scoreboard var1) {
      this.worldScoreboard = var1;
   }

   public void setWorldTime(long var1) {
      if (var1 < 0L) {
         var1 = -var1;
         this.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
      }

      this.getGameRules().setOrCreateGameRule("doDaylightCycle", "true");
      super.setWorldTime(var1);
   }

   public int getCombinedLight(BlockPos var1, int var2) {
      int var3 = super.getCombinedLight(var1, var2);
      if (Config.isDynamicLights()) {
         var3 = DynamicLights.combineBlockLight(var1, var3);
      }

      return var3;
   }

   public boolean w() {
      PlayerControllerMP var2 = this.mc.playerController;
      if (var2 instanceof ClientPlayerController var1) {
         return var1.isActing();
      } else {
         return false;
      }
   }

   public boolean y() {
      return this.y;
   }

   @Generated
   public ServerStateCache Y() {
      return this.E;
   }
}
