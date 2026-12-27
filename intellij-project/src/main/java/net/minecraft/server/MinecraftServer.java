package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.Proxy;
import java.security.KeyPair;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import javax.imageio.ImageIO;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandResultStats$Type;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.ServerCommandManager;
import net.minecraft.crash.CrashReport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkSystem;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.ServerStatusResponse$MinecraftProtocolVersionIdentifier;
import net.minecraft.network.ServerStatusResponse$PlayerCountData;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.profiler.IPlayerUsage;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.IThreadListener;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Util;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.World;
import net.minecraft.world.WorldManager;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldServerMulti;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class MinecraftServer implements Runnable, ICommandSender, IThreadListener, IPlayerUsage {
   public static final Logger logger = LogManager.getLogger();
   public static final File USER_CACHE_FILE = new File("usercache.json");
   public static MinecraftServer mcServer;
   public final ISaveFormat anvilConverterForAnvilFile;
   public final PlayerUsageSnooper usageSnooper = new PlayerUsageSnooper("server", this, getCurrentTimeMillis());
   public final File anvilFile;
   public final List playersOnline = Lists.newArrayList();
   public final ICommandManager commandManager;
   public final Profiler theProfiler = new Profiler();
   public final NetworkSystem networkSystem;
   public final ServerStatusResponse statusResponse = new ServerStatusResponse();
   public final Random random = new Random();
   public int serverPort = -1;
   public WorldServer[] worldServers;
   public ServerConfigurationManager serverConfigManager;
   public boolean serverRunning = true;
   public boolean serverStopped;
   public int tickCounter;
   public final Proxy serverProxy;
   public String currentTask;
   public int percentDone;
   public boolean onlineMode;
   public boolean canSpawnAnimals;
   public boolean canSpawnNPCs;
   public boolean r;
   public boolean z;
   public String motd;
   public int buildLimit;
   public int maxPlayerIdleMinutes = 0;
   public final long[] tickTimeArray = new long[100];
   public long[][] timeOfLastDimensionTick;
   public KeyPair serverKeyPair;
   public String serverOwner;
   public String folderName;
   public String worldName;
   public boolean demo;
   public boolean enableBonusChest;
   public boolean worldIsBeingDeleted;
   public String resourcePackUrl = "";
   public String resourcePackHash = "";
   public boolean isServerStarted;
   public long timeOfLastWarning;
   public String userMessage;
   public boolean startProfiling;
   public boolean forceGamemode;
   public final YggdrasilAuthenticationService authService;
   public final MinecraftSessionService sessionService;
   public long nanoTimeSinceStatusRefresh = 0L;
   public final GameProfileRepository profileRepo;
   public final PlayerProfileCache profileCache;
   public final Queue futureTaskQueue = Queues.newArrayDeque();
   public Thread serverThread;
   public long currentTime = getCurrentTimeMillis();
   public static final long MAX_WORLD_SIZE = -5425067732367719568L;

   public MinecraftServer(Proxy var1, File var2) {
      this.serverProxy = var1;
      mcServer = this;
      this.anvilFile = null;
      this.networkSystem = null;
      this.profileCache = new PlayerProfileCache(this, var2);
      this.commandManager = null;
      this.anvilConverterForAnvilFile = null;
      this.authService = new YggdrasilAuthenticationService(var1, UUID.randomUUID().toString());
      this.sessionService = this.authService.createMinecraftSessionService();
      this.profileRepo = this.authService.createProfileRepository();
   }

   public MinecraftServer(File var1, Proxy var2, File var3) {
      this.serverProxy = var2;
      mcServer = this;
      this.anvilFile = var1;
      this.networkSystem = new NetworkSystem(this);
      this.profileCache = new PlayerProfileCache(this, var3);
      this.commandManager = this.createNewCommandManager();
      this.anvilConverterForAnvilFile = new AnvilSaveConverter(var1);
      this.authService = new YggdrasilAuthenticationService(var2, UUID.randomUUID().toString());
      this.sessionService = this.authService.createMinecraftSessionService();
      this.profileRepo = this.authService.createProfileRepository();
   }

   public ServerCommandManager createNewCommandManager() {
      return new ServerCommandManager();
   }

   public abstract boolean startServer() throws IOException;

   public void convertMapIfNeeded(String var1) {
      if (this.getActiveAnvilConverter().isOldMapFormat(var1)) {
         logger.info("Converting map!");
         this.setUserMessage("menu.convertingLevel");
         this.getActiveAnvilConverter().convertMapFormat(var1, new MinecraftServer$1(this));
      }

   }

   public synchronized void setUserMessage(String var1) {
      this.userMessage = var1;
   }

   public synchronized String getUserMessage() {
      return this.userMessage;
   }

   public void loadAllWorlds(String var1, String var2, long var3, WorldType var5, String var6) {
      this.convertMapIfNeeded(var1);
      this.setUserMessage("menu.loadingLevel");
      this.worldServers = new WorldServer[3];
      this.timeOfLastDimensionTick = new long[this.worldServers.length][100];
      ISaveHandler var8 = this.anvilConverterForAnvilFile.getSaveLoader(var1, true);
      this.setResourcePackFromWorld(this.getFolderName(), var8);
      WorldInfo var9 = var8.loadWorldInfo();
      WorldSettings var10;
      if (var9 == null) {
         if (this.isDemo()) {
            var10 = DemoWorldServer.demoWorldSettings;
         } else {
            var10 = new WorldSettings(var3, this.getGameType(), this.canStructuresSpawn(), this.isHardcore(), var5);
            var10.setWorldName(var6);
            if (this.enableBonusChest) {
               var10.E();
            }
         }

         var9 = new WorldInfo(var10, var2);
      } else {
         var9.setWorldName(var2);
         var10 = new WorldSettings(var9);
      }

      for(int var11 = 0; var11 < this.worldServers.length; ++var11) {
         byte var12 = 0;
         if (var11 == 1) {
            var12 = -1;
         }

         if (var11 == 2) {
            var12 = 1;
         }

         if (var11 == 0) {
            if (this.isDemo()) {
               this.worldServers[var11] = (WorldServer)(new DemoWorldServer(this, var8, var9, var12, this.theProfiler)).init();
            } else {
               this.worldServers[var11] = (WorldServer)(new WorldServer(this, var8, var9, var12, this.theProfiler)).init();
            }

            this.worldServers[var11].initialize(var10);
         } else {
            this.worldServers[var11] = (WorldServer)(new WorldServerMulti(this, var8, var12, this.worldServers[0], this.theProfiler)).init();
         }

         this.worldServers[var11].addWorldAccess(new WorldManager(this, this.worldServers[var11]));
         if (!this.isSinglePlayer()) {
            this.worldServers[var11].getWorldInfo().setGameType(this.getGameType());
         }
      }

      this.serverConfigManager.setPlayerManager(this.worldServers);
      this.setDifficultyForAllWorlds(this.getDifficulty());
      this.initialWorldChunkLoad();
   }

   public void initialWorldChunkLoad() {
      boolean var2 = true;
      boolean var3 = true;
      boolean var4 = true;
      boolean var5 = true;
      int var6 = 0;
      this.setUserMessage("menu.generatingTerrain");
      byte var7 = 0;
      logger.info("Preparing start region for level " + var7);
      WorldServer var8 = this.worldServers[var7];
      BlockPos var9 = var8.getSpawnPoint();
      long var10 = getCurrentTimeMillis();

      for(int var12 = -192; var12 <= 192 && this.isServerRunning(); var12 += 16) {
         for(int var13 = -192; var13 <= 192 && this.isServerRunning(); var13 += 16) {
            long var14 = getCurrentTimeMillis();
            if (var14 - var10 > 1000L) {
               this.outputPercentRemaining("Preparing spawn area", var6 * 100 / 625);
               var10 = var14;
            }

            ++var6;
            var8.theChunkProviderServer.originalLoadChunk(var9.getX() + var12 >> 4, var9.getZ() + var13 >> 4);
         }
      }

      this.clearCurrentTask();
   }

   public void setResourcePackFromWorld(String var1, ISaveHandler var2) {
      File var3 = new File(var2.getWorldDirectory(), "resources.zip");
      if (var3.isFile()) {
         this.setResourcePack("level://" + var1 + "/" + var3.getName(), "");
      }

   }

   public abstract boolean canStructuresSpawn();

   public abstract WorldSettings$GameType getGameType();

   public abstract EnumDifficulty getDifficulty();

   public abstract boolean isHardcore();

   public abstract int getOpPermissionLevel();

   public abstract boolean shouldBroadcastRconToOps();

   public abstract boolean shouldBroadcastConsoleToOps();

   public void outputPercentRemaining(String var1, int var2) {
      this.currentTask = var1;
      this.percentDone = var2;
      logger.info(var1 + ": " + var2 + "%");
   }

   public void clearCurrentTask() {
      this.currentTask = null;
      this.percentDone = 0;
   }

   public void saveAllWorlds(boolean var1) {
      if (!this.worldIsBeingDeleted) {
         for(WorldServer var6 : this.worldServers) {
            if (var6 != null) {
               if (!var1) {
                  logger.info("Saving chunks for level '" + var6.getWorldInfo().getWorldName() + "'/" + var6.provider.getDimensionName());
               }

               try {
                  var6.saveAllChunks(true, (IProgressUpdate)null);
               } catch (MinecraftException var8) {
                  logger.warn(var8.getMessage());
               }
            }
         }
      }

   }

   public void stopServer() {
      if (!this.worldIsBeingDeleted) {
         logger.info("Stopping server");
         if (this.getNetworkSystem() != null) {
            this.getNetworkSystem().terminateEndpoints();
         }

         if (this.serverConfigManager != null) {
            logger.info("Saving players");
            this.serverConfigManager.saveAllPlayerData();
            this.serverConfigManager.removeAllPlayers();
         }

         if (this.worldServers != null) {
            logger.info("Saving worlds");
            this.saveAllWorlds(false);

            for(int var2 = 0; var2 < this.worldServers.length; ++var2) {
               WorldServer var3 = this.worldServers[var2];
               var3.flush();
            }
         }

         if (this.usageSnooper.isSnooperRunning()) {
            this.usageSnooper.stopSnooper();
         }
      }

   }

   public boolean isServerRunning() {
      return this.serverRunning;
   }

   public void initiateShutdown() {
      this.serverRunning = false;
   }

   public void setInstance() {
      mcServer = this;
   }

   public void run() {
      try {
         if (this.startServer()) {
            this.currentTime = getCurrentTimeMillis();
            long var2 = 0L;
            this.statusResponse.setServerDescription(new ChatComponentText(this.motd));
            this.statusResponse.setProtocolVersionInfo(new ServerStatusResponse$MinecraftProtocolVersionIdentifier("1.8.9", 47));
            this.addFaviconToStatusResponse(this.statusResponse);

            while(this.serverRunning) {
               long var50 = getCurrentTimeMillis();
               long var6 = var50 - this.currentTime;
               if (var6 > 2000L && this.currentTime - this.timeOfLastWarning >= 15000L) {
                  logger.warn("Can't keep up! Did the system time change, or is the server overloaded? Running {}ms behind, skipping {} tick(s)", new Object[]{var6, var6 / 50L});
                  var6 = 2000L;
                  this.timeOfLastWarning = this.currentTime;
               }

               if (var6 < 0L) {
                  logger.warn("Time ran backwards! Did the system time change?");
                  var6 = 0L;
               }

               var2 += var6;
               this.currentTime = var50;
               if (this.worldServers[0].areAllPlayersAsleep()) {
                  this.tick();
                  var2 = 0L;
               } else {
                  while(var2 > 50L) {
                     var2 -= 50L;
                     this.tick();
                  }
               }

               Thread.sleep(Math.max(1L, 50L - var2));
               this.isServerStarted = true;
            }
         } else {
            this.finalTick((CrashReport)null);
         }
      } catch (Throwable var47) {
         logger.error("Encountered an unexpected exception", var47);
         CrashReport var3 = null;
         if (var47 instanceof ReportedException) {
            var3 = this.addServerInfoToCrashReport(((ReportedException)var47).getCrashReport());
         } else {
            var3 = this.addServerInfoToCrashReport(new CrashReport("Exception in server tick loop", var47));
         }

         File var4 = new File(new File(this.getDataDirectory(), "crash-reports"), "crash-" + (new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss")).format(new Date()) + "-server.txt");
         if (var3.saveToFile(var4)) {
            logger.error("This crash report has been saved to: " + var4.getAbsolutePath());
         } else {
            logger.error("We were unable to save this crash report to disk.");
         }

         this.finalTick(var3);
      } finally {
         try {
            this.serverStopped = true;
            this.stopServer();
         } catch (Throwable var45) {
            logger.error("Exception stopping the server", var45);
         } finally {
            this.systemExitNow();
         }

      }

   }

   public void addFaviconToStatusResponse(ServerStatusResponse var1) {
      File var2 = this.getFile("server-icon.png");
      if (var2.isFile()) {
         ByteBuf var3 = Unpooled.buffer();

         try {
            BufferedImage var4 = ImageIO.read(var2);
            Validate.validState(var4.getWidth() == 64, "Must be 64 pixels wide", new Object[0]);
            Validate.validState(var4.getHeight() == 64, "Must be 64 pixels high", new Object[0]);
            ImageIO.write(var4, "PNG", new ByteBufOutputStream(var3));
            ByteBuf var5 = Base64.encode(var3);
            var1.setFavicon("data:image/png;base64," + var5.toString(Charsets.UTF_8));
         } catch (Exception var9) {
            logger.error("Couldn't load server icon", var9);
         } finally {
            var3.release();
         }
      }

   }

   public File getDataDirectory() {
      return new File(".");
   }

   public void finalTick(CrashReport var1) {
   }

   public void systemExitNow() {
   }

   public void tick() {
      long var2 = System.nanoTime();
      ++this.tickCounter;
      if (this.startProfiling) {
         this.startProfiling = false;
         this.theProfiler.profilingEnabled = true;
         this.theProfiler.clearProfiling();
      }

      this.theProfiler.startSection("root");
      this.updateTimeLightAndEntities();
      if (var2 - this.nanoTimeSinceStatusRefresh >= 5000000000L) {
         this.nanoTimeSinceStatusRefresh = var2;
         this.statusResponse.setPlayerCountData(new ServerStatusResponse$PlayerCountData(this.getMaxPlayers(), this.getCurrentPlayerCount()));
         GameProfile[] var4 = new GameProfile[Math.min(this.getCurrentPlayerCount(), 12)];
         int var5 = MathHelper.getRandomIntegerInRange(this.random, 0, this.getCurrentPlayerCount() - var4.length);

         for(int var6 = 0; var6 < var4.length; ++var6) {
            var4[var6] = ((EntityPlayerMP)this.serverConfigManager.getPlayerList().get(var5 + var6)).getGameProfile();
         }

         Collections.shuffle(Arrays.asList(var4));
         this.statusResponse.getPlayerCountData().setPlayers(var4);
      }

      if (this.tickCounter % 900 == 0) {
         this.theProfiler.startSection("save");
         this.serverConfigManager.saveAllPlayerData();
         this.saveAllWorlds(true);
         this.theProfiler.endSection();
      }

      this.theProfiler.startSection("tallying");
      this.tickTimeArray[this.tickCounter % 100] = System.nanoTime() - var2;
      this.theProfiler.endSection();
      this.theProfiler.startSection("snooper");
      if (!this.usageSnooper.isSnooperRunning() && this.tickCounter > 100) {
         this.usageSnooper.startSnooper();
      }

      if (this.tickCounter % 6000 == 0) {
         this.usageSnooper.addMemoryStatsToSnooper();
      }

      this.theProfiler.endSection();
      this.theProfiler.endSection();
   }

   public void updateTimeLightAndEntities() {
      this.theProfiler.startSection("jobs");
      synchronized(this.futureTaskQueue) {
         while(!this.futureTaskQueue.isEmpty()) {
            Util.runTask((FutureTask)this.futureTaskQueue.poll(), logger);
         }
      }

      this.theProfiler.endStartSection("levels");

      for(int var2 = 0; var2 < this.worldServers.length; ++var2) {
         long var3 = System.nanoTime();
         if (var2 == 0 || this.getAllowNether()) {
            WorldServer var5 = this.worldServers[var2];
            this.theProfiler.startSection(var5.getWorldInfo().getWorldName());
            if (this.tickCounter % 20 == 0) {
               this.theProfiler.startSection("timeSync");
               this.serverConfigManager.sendPacketToAllPlayersInDimension(new S03PacketTimeUpdate(var5.j(), var5.z(), var5.getGameRules().getBoolean("doDaylightCycle")), var5.provider.getDimensionId());
               this.theProfiler.endSection();
            }

            this.theProfiler.startSection("tick");

            try {
               var5.tick();
            } catch (Throwable var9) {
               CrashReport var7 = CrashReport.makeCrashReport(var9, "Exception ticking world");
               var5.addWorldInfoToCrashReport(var7);
               throw new ReportedException(var7);
            }

            try {
               var5.updateEntities();
            } catch (Throwable var8) {
               CrashReport var12 = CrashReport.makeCrashReport(var8, "Exception ticking world entities");
               var5.addWorldInfoToCrashReport(var12);
               throw new ReportedException(var12);
            }

            this.theProfiler.endSection();
            this.theProfiler.startSection("tracker");
            var5.getEntityTracker().updateTrackedEntities();
            this.theProfiler.endSection();
            this.theProfiler.endSection();
         }

         this.timeOfLastDimensionTick[var2][this.tickCounter % 100] = System.nanoTime() - var3;
      }

      this.theProfiler.endStartSection("connection");
      this.getNetworkSystem().networkTick();
      this.theProfiler.endStartSection("players");
      this.serverConfigManager.onTick();
      this.theProfiler.endStartSection("tickables");

      for(int var11 = 0; var11 < this.playersOnline.size(); ++var11) {
         ((ITickable)this.playersOnline.get(var11)).update();
      }

      this.theProfiler.endSection();
   }

   public boolean getAllowNether() {
      return true;
   }

   public void startServerThread() {
      this.serverThread = new Thread(this, "Server thread");
      this.serverThread.start();
   }

   public File getFile(String var1) {
      return new File(this.getDataDirectory(), var1);
   }

   public void logWarning(String var1) {
      logger.warn(var1);
   }

   public WorldServer worldServerForDimension(int var1) {
      return var1 == -1 ? this.worldServers[1] : (var1 == 1 ? this.worldServers[2] : this.worldServers[0]);
   }

   public String getMinecraftVersion() {
      return "1.8.9";
   }

   public int getCurrentPlayerCount() {
      return this.serverConfigManager.getCurrentPlayerCount();
   }

   public int getMaxPlayers() {
      return this.serverConfigManager.getMaxPlayers();
   }

   public String[] getAllUsernames() {
      return this.serverConfigManager.getAllUsernames();
   }

   public GameProfile[] getGameProfiles() {
      return this.serverConfigManager.getAllProfiles();
   }

   public String getServerModName() {
      return "vanilla";
   }

   public CrashReport addServerInfoToCrashReport(CrashReport var1) {
      var1.getCategory().addCrashSectionCallable("Profiler Position", new MinecraftServer$2(this));
      if (this.serverConfigManager != null) {
         var1.getCategory().addCrashSectionCallable("Player Count", new MinecraftServer$3(this));
      }

      return var1;
   }

   public List getTabCompletions(ICommandSender var1, String var2, BlockPos var3) {
      ArrayList var5 = Lists.newArrayList();
      if (var2.startsWith("/")) {
         var2 = var2.substring(1);
         boolean var13 = !var2.contains(" ");
         List var14 = this.commandManager.getTabCompletionOptions(var1, var2, var3);
         if (var14 != null) {
            for(String var16 : client.util.DecompilerRuntime.<String>asIterable(var14)) {
               if (var13) {
                  var5.add("/" + var16);
               } else {
                  var5.add(var16);
               }
            }
         }

         return var5;
      } else {
         String[] var6 = var2.split(" ", -1);
         String var7 = var6[var6.length - 1];

         for(String var11 : this.serverConfigManager.getAllUsernames()) {
            if (CommandBase.doesStringStartWith(var7, var11)) {
               var5.add(var11);
            }
         }

         return var5;
      }
   }

   public static MinecraftServer getServer() {
      return mcServer;
   }

   public boolean isAnvilFileSet() {
      return this.anvilFile != null;
   }

   public String getName() {
      return "Server";
   }

   public void addChatMessage(IChatComponent var1) {
      logger.info(var1.getUnformattedText());
   }

   public boolean canCommandSenderUseCommand(int var1, String var2) {
      return true;
   }

   public ICommandManager getCommandManager() {
      return this.commandManager;
   }

   public KeyPair getKeyPair() {
      return this.serverKeyPair;
   }

   public String getServerOwner() {
      return this.serverOwner;
   }

   public void setServerOwner(String var1) {
      this.serverOwner = var1;
   }

   public boolean isSinglePlayer() {
      return this.serverOwner != null;
   }

   public String getFolderName() {
      return this.folderName;
   }

   public void setFolderName(String var1) {
      this.folderName = var1;
   }

   public void setWorldName(String var1) {
      this.worldName = var1;
   }

   public String getWorldName() {
      return this.worldName;
   }

   public void setKeyPair(KeyPair var1) {
      this.serverKeyPair = var1;
   }

   public void setDifficultyForAllWorlds(EnumDifficulty var1) {
      for(int var3 = 0; var3 < this.worldServers.length; ++var3) {
         WorldServer var4 = this.worldServers[var3];
         if (var4 != null) {
            if (((World)var4).getWorldInfo().isHardcoreModeEnabled()) {
               ((World)var4).getWorldInfo().setDifficulty(EnumDifficulty.HARD);
               ((World)var4).setAllowedSpawnTypes(true, true);
            } else if (this.isSinglePlayer()) {
               ((World)var4).getWorldInfo().setDifficulty(var1);
               ((World)var4).setAllowedSpawnTypes(((World)var4).getDifficulty() != EnumDifficulty.PEACEFUL, true);
            } else {
               ((World)var4).getWorldInfo().setDifficulty(var1);
               ((World)var4).setAllowedSpawnTypes(this.allowSpawnMonsters(), this.canSpawnAnimals);
            }
         }
      }

   }

   public boolean allowSpawnMonsters() {
      return true;
   }

   public boolean isDemo() {
      return this.demo;
   }

   public void setDemo(boolean var1) {
      this.demo = var1;
   }

   public void canCreateBonusChest(boolean var1) {
      this.enableBonusChest = var1;
   }

   public ISaveFormat getActiveAnvilConverter() {
      return this.anvilConverterForAnvilFile;
   }

   public void deleteWorldAndStopServer() {
      this.worldIsBeingDeleted = true;
      this.getActiveAnvilConverter().flushCache();

      for(int var2 = 0; var2 < this.worldServers.length; ++var2) {
         WorldServer var3 = this.worldServers[var2];
         if (var3 != null) {
            var3.flush();
         }
      }

      this.getActiveAnvilConverter().deleteWorldDirectory(this.worldServers[0].getSaveHandler().getWorldDirectoryName());
      this.initiateShutdown();
   }

   public String getResourcePackUrl() {
      return this.resourcePackUrl;
   }

   public String getResourcePackHash() {
      return this.resourcePackHash;
   }

   public void setResourcePack(String var1, String var2) {
      this.resourcePackUrl = var1;
      this.resourcePackHash = var2;
   }

   public void addServerStatsToSnooper(PlayerUsageSnooper var1) {
      var1.addClientStat("whitelist_enabled", false);
      var1.addClientStat("whitelist_count", 0);
      if (this.serverConfigManager != null) {
         var1.addClientStat("players_current", this.getCurrentPlayerCount());
         var1.addClientStat("players_max", this.getMaxPlayers());
         var1.addClientStat("players_seen", this.serverConfigManager.getAvailablePlayerDat().length);
      }

      var1.addClientStat("uses_auth", this.onlineMode);
      var1.addClientStat("gui_state", this.getGuiEnabled() ? "enabled" : "disabled");
      var1.addClientStat("run_time", (getCurrentTimeMillis() - var1.getMinecraftStartTimeMillis()) / 60L * 1000L);
      var1.addClientStat("avg_tick_ms", (int)(MathHelper.average(this.tickTimeArray) * 1.0E-6));
      int var3 = 0;
      if (this.worldServers != null) {
         for(int var4 = 0; var4 < this.worldServers.length; ++var4) {
            if (this.worldServers[var4] != null) {
               WorldServer var5 = this.worldServers[var4];
               WorldInfo var6 = var5.getWorldInfo();
               var1.addClientStat("world[" + var3 + "][dimension]", var5.provider.getDimensionId());
               var1.addClientStat("world[" + var3 + "][mode]", var6.getGameType());
               var1.addClientStat("world[" + var3 + "][difficulty]", var5.getDifficulty());
               var1.addClientStat("world[" + var3 + "][hardcore]", var6.isHardcoreModeEnabled());
               var1.addClientStat("world[" + var3 + "][generator_name]", var6.getTerrainType().getWorldTypeName());
               var1.addClientStat("world[" + var3 + "][generator_version]", var6.getTerrainType().P());
               var1.addClientStat("world[" + var3 + "][height]", this.buildLimit);
               var1.addClientStat("world[" + var3 + "][chunks_loaded]", var5.getChunkProvider().getLoadedChunkCount());
               ++var3;
            }
         }
      }

      var1.addClientStat("worlds", var3);
   }

   public void addServerTypeToSnooper(PlayerUsageSnooper var1) {
      var1.addStatToSnooper("singleplayer", this.isSinglePlayer());
      var1.addStatToSnooper("server_brand", this.getServerModName());
      var1.addStatToSnooper("gui_supported", GraphicsEnvironment.isHeadless() ? "headless" : "supported");
      var1.addStatToSnooper("dedicated", this.isDedicatedServer());
   }

   public boolean isSnooperEnabled() {
      return true;
   }

   public abstract boolean isDedicatedServer();

   public boolean isServerInOnlineMode() {
      return this.onlineMode;
   }

   public void setOnlineMode(boolean var1) {
      this.onlineMode = var1;
   }

   public boolean getCanSpawnAnimals() {
      return this.canSpawnAnimals;
   }

   public void setCanSpawnAnimals(boolean var1) {
      this.canSpawnAnimals = var1;
   }

   public boolean getCanSpawnNPCs() {
      return this.canSpawnNPCs;
   }

   public abstract boolean shouldUseNativeTransport();

   public void setCanSpawnNPCs(boolean var1) {
      this.canSpawnNPCs = var1;
   }

   public boolean isPVPEnabled() {
      return this.r;
   }

   public void setAllowPvp(boolean var1) {
      this.r = var1;
   }

   public boolean isFlightAllowed() {
      return this.z;
   }

   public void setAllowFlight(boolean var1) {
      this.z = var1;
   }

   public abstract boolean isCommandBlockEnabled();

   public String getMOTD() {
      return this.motd;
   }

   public void setMOTD(String var1) {
      this.motd = var1;
   }

   public int getBuildLimit() {
      return this.buildLimit;
   }

   public void setBuildLimit(int var1) {
      this.buildLimit = var1;
   }

   public boolean isServerStopped() {
      return this.serverStopped;
   }

   public ServerConfigurationManager getConfigurationManager() {
      return this.serverConfigManager;
   }

   public void setConfigManager(ServerConfigurationManager var1) {
      this.serverConfigManager = var1;
   }

   public void setGameType(WorldSettings$GameType var1) {
      for(int var3 = 0; var3 < this.worldServers.length; ++var3) {
         getServer().worldServers[var3].getWorldInfo().setGameType(var1);
      }

   }

   public NetworkSystem getNetworkSystem() {
      return this.networkSystem;
   }

   public boolean serverIsInRunLoop() {
      return this.isServerStarted;
   }

   public boolean getGuiEnabled() {
      return false;
   }

   public abstract String shareToLAN(WorldSettings$GameType var1, boolean var2);

   public int getTickCounter() {
      return this.tickCounter;
   }

   public void enableProfiling() {
      this.startProfiling = true;
   }

   public PlayerUsageSnooper getPlayerUsageSnooper() {
      return this.usageSnooper;
   }

   public BlockPos getPosition() {
      return BlockPos.ORIGIN;
   }

   public Vec3 getPositionVector() {
      return new Vec3((double)0.0F, (double)0.0F, (double)0.0F);
   }

   public World getEntityWorld() {
      return this.worldServers[0];
   }

   public Entity getCommandSenderEntity() {
      return null;
   }

   public int getSpawnProtectionSize() {
      return 16;
   }

   public boolean isBlockProtected(World var1, BlockPos var2, EntityPlayer var3) {
      return false;
   }

   public boolean getForceGamemode() {
      return this.forceGamemode;
   }

   public Proxy getServerProxy() {
      return this.serverProxy;
   }

   public static long getCurrentTimeMillis() {
      return System.currentTimeMillis();
   }

   public int getMaxPlayerIdleMinutes() {
      return this.maxPlayerIdleMinutes;
   }

   public void setPlayerIdleTimeout(int var1) {
      this.maxPlayerIdleMinutes = var1;
   }

   public IChatComponent getDisplayName() {
      return new ChatComponentText(this.getName());
   }

   public boolean isAnnouncingPlayerAchievements() {
      return true;
   }

   public MinecraftSessionService getMinecraftSessionService() {
      return this.sessionService;
   }

   public GameProfileRepository getGameProfileRepository() {
      return this.profileRepo;
   }

   public PlayerProfileCache getPlayerProfileCache() {
      return this.profileCache;
   }

   public ServerStatusResponse getServerStatusResponse() {
      return this.statusResponse;
   }

   public void refreshStatusNextTick() {
      this.nanoTimeSinceStatusRefresh = 0L;
   }

   public Entity getEntityFromUuid(UUID var1) {
      for(WorldServer var6 : this.worldServers) {
         if (var6 != null) {
            Entity var7 = var6.getEntityFromUuid(var1);
            if (var7 != null) {
               return var7;
            }
         }
      }

      return null;
   }

   public boolean sendCommandFeedback() {
      return getServer().worldServers[0].getGameRules().getBoolean("sendCommandFeedback");
   }

   public void setCommandStat(CommandResultStats$Type var1, int var2) {
   }

   public int getMaxWorldSize() {
      return (int)MAX_WORLD_SIZE;
   }

   public ListenableFuture callFromMainThread(Callable var1) {
      Validate.notNull(var1);
      if (!this.isCallingFromMinecraftThread() && !this.isServerStopped()) {
         ListenableFutureTask var2 = ListenableFutureTask.create(var1);
         synchronized(this.futureTaskQueue) {
            this.futureTaskQueue.add(var2);
            return var2;
         }
      } else {
         try {
            return Futures.immediateFuture(var1.call());
         } catch (Exception var6) {
            return Futures.immediateFailedCheckedFuture(var6);
         }
      }
   }

   public ListenableFuture addScheduledTask(Runnable var1) {
      Validate.notNull(var1);
      return this.callFromMainThread(Executors.callable(var1));
   }

   public boolean isCallingFromMinecraftThread() {
      return Thread.currentThread() == this.serverThread;
   }

   public int getNetworkCompressionTreshold() {
      return 256;
   }
}
