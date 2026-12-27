package net.minecraft.server.integrated;

import client.minecraft.ClearWater;
import client.minecraft.Reflector;
import com.google.common.util.concurrent.Futures;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.concurrent.FutureTask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ThreadLanServerPing;
import net.minecraft.command.ServerCommandManager;
import net.minecraft.crash.CrashReport;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketThreadUtil;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.CryptManager;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldManager;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldServerMulti;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.WorldType;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class IntegratedServer extends MinecraftServer {
   public static final Logger logger = LogManager.getLogger();
   public final Minecraft mc;
   public final WorldSettings theWorldSettings;
   public boolean isGamePaused;
   public boolean isPublic;
   public ThreadLanServerPing lanServerPing;
   public long h8 = 0L;
   public World hF = null;
   public BlockPos hL = null;
   public DifficultyInstance hS = null;

   public IntegratedServer(Minecraft var1) {
      super(var1.getProxy(), new File(var1.mcDataDir, USER_CACHE_FILE.getName()));
      this.mc = var1;
      this.theWorldSettings = null;
   }

   public IntegratedServer(Minecraft var1, String var2, String var3, WorldSettings var4) {
      super(new File(var1.mcDataDir, "saves"), var1.getProxy(), new File(var1.mcDataDir, USER_CACHE_FILE.getName()));
      this.setServerOwner(var1.getSession().N());
      this.setFolderName(var2);
      this.setWorldName(var3);
      this.setDemo(var1.r());
      this.canCreateBonusChest(var4.q());
      this.setBuildLimit(256);
      this.setConfigManager(new IntegratedPlayerList(this));
      this.mc = var1;
      this.theWorldSettings = this.isDemo() ? DemoWorldServer.demoWorldSettings : var4;
      ISaveHandler var6 = this.getActiveAnvilConverter().getSaveLoader(var2, false);
      WorldInfo var7 = var6.loadWorldInfo();
      if (var7 != null) {
         NBTTagCompound var8 = var7.getPlayerNBTTagCompound();
         if (var8 != null && var8.hasKey("Dimension")) {
            int var9 = var8.getInteger("Dimension");
            PacketThreadUtil.T = var9;
            this.mc.loadingScreen.setLoadingProgress(-1);
         }
      }

   }

   public ServerCommandManager createNewCommandManager() {
      return new IntegratedServerCommandManager();
   }

   public void loadAllWorlds(String var1, String var2, long var3, WorldType var5, String var6) {
      this.convertMapIfNeeded(var1);
      boolean var8 = Reflector.reflectorClass_5.exists();
      if (!var8) {
         this.worldServers = new WorldServer[3];
         this.timeOfLastDimensionTick = new long[this.worldServers.length][100];
      }

      ISaveHandler var9 = this.getActiveAnvilConverter().getSaveLoader(var1, true);
      this.setResourcePackFromWorld(this.getFolderName(), var9);
      WorldInfo var10 = var9.loadWorldInfo();
      if (var10 == null) {
         var10 = new WorldInfo(this.theWorldSettings, var2);
      } else {
         var10.setWorldName(var2);
      }

      if (var8) {
         WorldServer var11 = this.isDemo() ? (WorldServer)(new DemoWorldServer(this, var9, var10, 0, this.theProfiler)).init() : (WorldServer)(new WorldServer(this, var9, var10, 0, this.theProfiler)).init();
         var11.initialize(this.theWorldSettings);
         Integer[] var12 = (Integer[])Reflector.invokeStaticObject(Reflector.reflectorMethod_4, new Object[0]);
         Integer[] var13 = var12;
         int var14 = var12.length;

         for(int var15 = 0; var15 < var14; ++var15) {
            int var16 = var13[var15];
            WorldServer var17 = var16 == 0 ? var11 : (WorldServer)(new WorldServerMulti(this, var9, var16, var11, this.theProfiler)).init();
            var17.addWorldAccess(new WorldManager(this, var17));
            if (!this.isSinglePlayer()) {
               var17.getWorldInfo().setGameType(this.getGameType());
            }

            if (Reflector.reflectorClass_11.exists()) {
               Reflector.isReflectorConstructor(Reflector.reflectorConstructor_14, new Object[]{var17});
            }
         }

         this.getConfigurationManager().setPlayerManager(new WorldServer[]{var11});
         if (var11.getWorldInfo().getDifficulty() == null) {
            this.setDifficultyForAllWorlds(this.mc.gameSettings.difficulty);
         }
      } else {
         for(int var18 = 0; var18 < this.worldServers.length; ++var18) {
            byte var19 = 0;
            if (var18 == 1) {
               var19 = -1;
            }

            if (var18 == 2) {
               var19 = 1;
            }

            if (var18 == 0) {
               if (this.isDemo()) {
                  this.worldServers[var18] = (WorldServer)(new DemoWorldServer(this, var9, var10, var19, this.theProfiler)).init();
               } else {
                  this.worldServers[var18] = (WorldServer)(new WorldServer(this, var9, var10, var19, this.theProfiler)).init();
               }

               this.worldServers[var18].initialize(this.theWorldSettings);
            } else {
               this.worldServers[var18] = (WorldServer)(new WorldServerMulti(this, var9, var19, this.worldServers[0], this.theProfiler)).init();
            }

            this.worldServers[var18].addWorldAccess(new WorldManager(this, this.worldServers[var18]));
         }

         this.getConfigurationManager().setPlayerManager(this.worldServers);
         if (this.worldServers[0].getWorldInfo().getDifficulty() == null) {
            this.setDifficultyForAllWorlds(this.mc.gameSettings.difficulty);
         }
      }

      this.initialWorldChunkLoad();
   }

   public boolean startServer() throws IOException {
      logger.info("Starting integrated minecraft server version 1.9");
      this.setOnlineMode(true);
      this.setCanSpawnAnimals(true);
      this.setCanSpawnNPCs(true);
      this.setAllowPvp(true);
      this.setAllowFlight(true);
      logger.info("Generating keypair");
      this.setKeyPair(CryptManager.generateKeyPair());
      if (Reflector.reflectorMethod_15.exists()) {
         Object var1 = Reflector.invokeStaticObject(Reflector.reflectorMethod_17, new Object[0]);
         if (!Reflector.invokeBoolean(var1, Reflector.reflectorMethod_15, new Object[]{this})) {
            return false;
         }
      }

      this.loadAllWorlds(this.getFolderName(), this.getWorldName(), this.theWorldSettings.getSeed(), this.theWorldSettings.getTerrainType(), this.theWorldSettings.getWorldName());
      String var10001 = this.getServerOwner();
      this.setMOTD(var10001 + " - " + this.worldServers[0].getWorldInfo().getWorldName());
      if (Reflector.reflectorMethod_16.exists()) {
         Object var2 = Reflector.invokeStaticObject(Reflector.reflectorMethod_17, new Object[0]);
         if (Reflector.reflectorMethod_16.getTargetClass() == Boolean.TYPE) {
            return Reflector.invokeBoolean(var2, Reflector.reflectorMethod_16, new Object[]{this});
         }

         Reflector.invoke(var2, Reflector.reflectorMethod_16, new Object[]{this});
      }

      return true;
   }

   public void tick() {
      this.y();
      boolean var2 = this.isGamePaused;
      this.isGamePaused = Minecraft.getMinecraft().getNetHandler() != null && Minecraft.getMinecraft().u();
      if (!var2 && this.isGamePaused) {
         logger.info("Saving and pausing game...");
         this.getConfigurationManager().saveAllPlayerData();
         this.saveAllWorlds(false);
      }

      if (this.isGamePaused) {
         synchronized(this.futureTaskQueue) {
            while(!this.futureTaskQueue.isEmpty()) {
               Util.runTask((FutureTask)this.futureTaskQueue.poll(), logger);
            }
         }
      } else {
         super.tick();
         if (this.mc.gameSettings.renderDistanceChunks != this.getConfigurationManager().getViewDistance()) {
            logger.info("Changing view distance to {}, from {}", new Object[]{this.mc.gameSettings.renderDistanceChunks, this.getConfigurationManager().getViewDistance()});
            this.getConfigurationManager().setViewDistance(this.mc.gameSettings.renderDistanceChunks);
         }

         if (this.mc.theWorld != null) {
            WorldInfo var3 = this.worldServers[0].getWorldInfo();
            WorldInfo var4 = this.mc.theWorld.getWorldInfo();
            if (!var3.isDifficultyLocked() && var4.getDifficulty() != var3.getDifficulty()) {
               logger.info("Changing difficulty to {}, from {}", new Object[]{var4.getDifficulty(), var3.getDifficulty()});
               this.setDifficultyForAllWorlds(var4.getDifficulty());
            } else if (var4.isDifficultyLocked() && !var3.isDifficultyLocked()) {
               logger.info("Locking difficulty to {}", new Object[]{var4.getDifficulty()});

               for(WorldServer var8 : this.worldServers) {
                  if (var8 != null) {
                     var8.getWorldInfo().setDifficultyLocked(true);
                  }
               }
            }
         }
      }

   }

   public boolean canStructuresSpawn() {
      return false;
   }

   public WorldSettings$GameType getGameType() {
      return this.theWorldSettings.getGameType();
   }

   public EnumDifficulty getDifficulty() {
      return this.mc.theWorld == null ? this.mc.gameSettings.difficulty : this.mc.theWorld.getWorldInfo().getDifficulty();
   }

   public boolean isHardcore() {
      return this.theWorldSettings.Y();
   }

   public boolean shouldBroadcastRconToOps() {
      return true;
   }

   public boolean shouldBroadcastConsoleToOps() {
      return true;
   }

   public void saveAllWorlds(boolean var1) {
      if (var1) {
         int var2 = this.getTickCounter();
         int var3 = this.mc.gameSettings.autoSaveTicks;
         if ((long)var2 < this.h8 + (long)var3) {
            return;
         }

         this.h8 = (long)var2;
      }

      super.saveAllWorlds(var1);
   }

   public File getDataDirectory() {
      return this.mc.mcDataDir;
   }

   public boolean isDedicatedServer() {
      return false;
   }

   public boolean shouldUseNativeTransport() {
      return false;
   }

   public void finalTick(CrashReport var1) {
      this.mc.crashed(var1);
   }

   public CrashReport addServerInfoToCrashReport(CrashReport var1) {
      var1 = super.addServerInfoToCrashReport(var1);
      var1.getCategory().addCrashSectionCallable("Type", new IntegratedServer$1(this));
      var1.getCategory().addCrashSectionCallable("Is Modded", new IntegratedServer$2(this));
      return var1;
   }

   public void setDifficultyForAllWorlds(EnumDifficulty var1) {
      super.setDifficultyForAllWorlds(var1);
      if (this.mc.theWorld != null) {
         this.mc.theWorld.getWorldInfo().setDifficulty(var1);
      }

   }

   public void addServerStatsToSnooper(PlayerUsageSnooper var1) {
      super.addServerStatsToSnooper(var1);
      var1.addClientStat("snooper_partner", this.mc.getPlayerUsageSnooper().getUniqueID());
   }

   public boolean isSnooperEnabled() {
      return Minecraft.getMinecraft().isSnooperEnabled();
   }

   public String shareToLAN(WorldSettings$GameType var1, boolean var2) {
      try {
         int var3 = -1;

         try {
            var3 = HttpUtil.getSuitableLanPort();
         } catch (IOException var5) {
         }

         if (var3 <= 0) {
            var3 = 25564;
         }

         this.getNetworkSystem().addLanEndpoint((InetAddress)null, var3);
         logger.info("Started on " + var3);
         this.isPublic = true;
         this.lanServerPing = new ThreadLanServerPing(this.getMOTD(), "" + var3);
         this.lanServerPing.start();
         this.getConfigurationManager().setGameType(var1);
         this.getConfigurationManager().setCommandsAllowedForAll(var2);
         return "" + var3;
      } catch (IOException var6) {
         return null;
      }
   }

   public void stopServer() {
      super.stopServer();
      if (this.lanServerPing != null) {
         this.lanServerPing.interrupt();
         this.lanServerPing = null;
      }

   }

   public void initiateShutdown() {
      if (!Reflector.reflectorClass_39.exists() || this.isServerRunning()) {
         Futures.getUnchecked(this.addScheduledTask(new IntegratedServer$3(this)));
      }

      super.initiateShutdown();
      if (this.lanServerPing != null) {
         this.lanServerPing.interrupt();
         this.lanServerPing = null;
      }

   }

   public void setStaticInstance() {
      this.setInstance();
   }

   public boolean getPublic() {
      return this.isPublic;
   }

   public void setGameType(WorldSettings$GameType var1) {
      this.getConfigurationManager().setGameType(var1);
   }

   public boolean isCommandBlockEnabled() {
      return true;
   }

   public int getOpPermissionLevel() {
      return 4;
   }

   public void y() {
      for(WorldServer var3 : Arrays.asList(this.worldServers)) {
         this.f(var3);
      }

   }

   public DifficultyInstance t(World var1, BlockPos var2) {
      this.hF = var1;
      this.hL = var2;
      return this.hS;
   }

   public void f(WorldServer var1) {
      if (!Config.isTimeDefault()) {
         this.o(var1);
      }

      if (!Config.isWeather()) {
         this.D(var1);
      }

      if (Config.clearWaterUpdatePending) {
         Config.clearWaterUpdatePending = false;
         ClearWater.updateClearWater(Config.getGameSettings(), var1);
      }

      if (this.hF == var1 && this.hL != null) {
         this.hS = var1.getDifficultyForLocation(this.hL);
         this.hF = null;
         this.hL = null;
      }

   }

   public void D(WorldServer var1) {
      WorldInfo var2 = var1.getWorldInfo();
      if (var2.isRaining() || var2.isThundering()) {
         var2.o(0);
         var2.setRaining(false);
         var1.setRainStrength(0.0F);
         var2.a(0);
         var2.setThundering(false);
         var1.setThunderStrength(0.0F);
         this.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(2, 0.0F));
         this.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(7, 0.0F));
         this.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(8, 0.0F));
      }

   }

   public void o(WorldServer var1) {
      WorldInfo var2 = var1.getWorldInfo();
      if (var2.getGameType().getID() == 1) {
         long var3 = var1.z();
         long var5 = var3 % 24000L;
         if (Config.isTimeDayOnly()) {
            if (var5 <= 1000L) {
               var1.setWorldTime(var3 - var5 + 1001L);
            }

            if (var5 >= 11000L) {
               var1.setWorldTime(var3 - var5 + 24001L);
            }
         }

         if (Config.isTimeNightOnly()) {
            if (var5 <= 14000L) {
               var1.setWorldTime(var3 - var5 + 14001L);
            }

            if (var5 >= 22000L) {
               var1.setWorldTime(var3 - var5 + 24000L + 14001L);
            }
         }
      }

   }
}
