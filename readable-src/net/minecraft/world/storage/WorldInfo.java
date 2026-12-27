package net.minecraft.world.storage;

import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.WorldType;

public class WorldInfo {
   public static final EnumDifficulty DEFAULT_DIFFICULTY;
   public long randomSeed;
   public WorldType terrainType;
   public String generatorOptions;
   public int N;
   public int Q;
   public int m;
   public long totalTime;
   public long worldTime;
   public long lastTimePlayed;
   public long sizeOnDisk;
   public NBTTagCompound playerTag;
   public int h;
   public String levelName;
   public int K;
   public int t;
   public boolean raining;
   public int a;
   public boolean thundering;
   public int p;
   public WorldSettings$GameType theGameType;
   public boolean mapFeaturesEnabled;
   public boolean hardcore;
   public boolean allowCommands;
   public boolean initialized;
   public EnumDifficulty difficulty;
   public boolean difficultyLocked;
   public double borderCenterX;
   public double borderCenterZ;
   public double borderSize;
   public long borderSizeLerpTime;
   public double borderSizeLerpTarget;
   public double borderSafeZone;
   public double borderDamagePerBlock;
   public int borderWarningDistance;
   public int borderWarningTime;
   public GameRules theGameRules;

   public WorldInfo() {
      this.terrainType = WorldType.DEFAULT;
      this.generatorOptions = "";
      this.borderCenterX = (double)0.0F;
      this.borderCenterZ = (double)0.0F;
      this.borderSize = (double)6.0E7F;
      this.borderSizeLerpTime = 0L;
      this.borderSizeLerpTarget = (double)0.0F;
      this.borderSafeZone = (double)5.0F;
      this.borderDamagePerBlock = 0.2;
      this.borderWarningDistance = 5;
      this.borderWarningTime = 15;
      this.theGameRules = new GameRules();
   }

   public WorldInfo(NBTTagCompound var1) {
      this.terrainType = WorldType.DEFAULT;
      this.generatorOptions = "";
      this.borderCenterX = (double)0.0F;
      this.borderCenterZ = (double)0.0F;
      this.borderSize = (double)6.0E7F;
      this.borderSizeLerpTime = 0L;
      this.borderSizeLerpTarget = (double)0.0F;
      this.borderSafeZone = (double)5.0F;
      this.borderDamagePerBlock = 0.2;
      this.borderWarningDistance = 5;
      this.borderWarningTime = 15;
      this.theGameRules = new GameRules();
      this.randomSeed = var1.getLong("RandomSeed");
      if (var1.hasKey("generatorName", 8)) {
         String var3 = var1.getString("generatorName");
         this.terrainType = WorldType.parseWorldType(var3);
         if (this.terrainType == null) {
            this.terrainType = WorldType.DEFAULT;
         } else if (this.terrainType.u()) {
            int var4 = 0;
            if (var1.hasKey("generatorVersion", 99)) {
               var4 = var1.getInteger("generatorVersion");
            }

            this.terrainType = this.terrainType.getWorldTypeForGeneratorVersion(var4);
         }

         if (var1.hasKey("generatorOptions", 8)) {
            this.generatorOptions = var1.getString("generatorOptions");
         }
      }

      this.theGameType = WorldSettings$GameType.getByID(var1.getInteger("GameType"));
      if (var1.hasKey("MapFeatures", 99)) {
         this.mapFeaturesEnabled = var1.getBoolean("MapFeatures");
      } else {
         this.mapFeaturesEnabled = true;
      }

      this.N = var1.getInteger("SpawnX");
      this.Q = var1.getInteger("SpawnY");
      this.m = var1.getInteger("SpawnZ");
      this.totalTime = var1.getLong("Time");
      if (var1.hasKey("DayTime", 99)) {
         this.worldTime = var1.getLong("DayTime");
      } else {
         this.worldTime = this.totalTime;
      }

      this.lastTimePlayed = var1.getLong("LastPlayed");
      this.sizeOnDisk = var1.getLong("SizeOnDisk");
      this.levelName = var1.getString("LevelName");
      this.K = var1.getInteger("version");
      this.t = var1.getInteger("clearWeatherTime");
      this.a = var1.getInteger("rainTime");
      this.raining = var1.getBoolean("raining");
      this.p = var1.getInteger("thunderTime");
      this.thundering = var1.getBoolean("thundering");
      this.hardcore = var1.getBoolean("hardcore");
      if (var1.hasKey("initialized", 99)) {
         this.initialized = var1.getBoolean("initialized");
      } else {
         this.initialized = true;
      }

      if (var1.hasKey("allowCommands", 99)) {
         this.allowCommands = var1.getBoolean("allowCommands");
      } else {
         this.allowCommands = this.theGameType == WorldSettings$GameType.CREATIVE;
      }

      if (var1.hasKey("Player", 10)) {
         this.playerTag = var1.getCompoundTag("Player");
         this.h = this.playerTag.getInteger("Dimension");
      }

      if (var1.hasKey("GameRules", 10)) {
         this.theGameRules.readFromNBT(var1.getCompoundTag("GameRules"));
      }

      if (var1.hasKey("Difficulty", 99)) {
         this.difficulty = EnumDifficulty.getDifficultyEnum(var1.getByte("Difficulty"));
      }

      if (var1.hasKey("DifficultyLocked", 1)) {
         this.difficultyLocked = var1.getBoolean("DifficultyLocked");
      }

      if (var1.hasKey("BorderCenterX", 99)) {
         this.borderCenterX = var1.getDouble("BorderCenterX");
      }

      if (var1.hasKey("BorderCenterZ", 99)) {
         this.borderCenterZ = var1.getDouble("BorderCenterZ");
      }

      if (var1.hasKey("BorderSize", 99)) {
         this.borderSize = var1.getDouble("BorderSize");
      }

      if (var1.hasKey("BorderSizeLerpTime", 99)) {
         this.borderSizeLerpTime = var1.getLong("BorderSizeLerpTime");
      }

      if (var1.hasKey("BorderSizeLerpTarget", 99)) {
         this.borderSizeLerpTarget = var1.getDouble("BorderSizeLerpTarget");
      }

      if (var1.hasKey("BorderSafeZone", 99)) {
         this.borderSafeZone = var1.getDouble("BorderSafeZone");
      }

      if (var1.hasKey("BorderDamagePerBlock", 99)) {
         this.borderDamagePerBlock = var1.getDouble("BorderDamagePerBlock");
      }

      if (var1.hasKey("BorderWarningBlocks", 99)) {
         this.borderWarningDistance = var1.getInteger("BorderWarningBlocks");
      }

      if (var1.hasKey("BorderWarningTime", 99)) {
         this.borderWarningTime = var1.getInteger("BorderWarningTime");
      }

   }

   public WorldInfo(WorldSettings var1, String var2) {
      this.terrainType = WorldType.DEFAULT;
      this.generatorOptions = "";
      this.borderCenterX = (double)0.0F;
      this.borderCenterZ = (double)0.0F;
      this.borderSize = (double)6.0E7F;
      this.borderSizeLerpTime = 0L;
      this.borderSizeLerpTarget = (double)0.0F;
      this.borderSafeZone = (double)5.0F;
      this.borderDamagePerBlock = 0.2;
      this.borderWarningDistance = 5;
      this.borderWarningTime = 15;
      this.theGameRules = new GameRules();
      this.populateFromWorldSettings(var1);
      this.levelName = var2;
      this.difficulty = DEFAULT_DIFFICULTY;
      this.initialized = false;
   }

   public void populateFromWorldSettings(WorldSettings var1) {
      this.randomSeed = var1.getSeed();
      this.theGameType = var1.getGameType();
      this.mapFeaturesEnabled = var1.W();
      this.hardcore = var1.Y();
      this.terrainType = var1.getTerrainType();
      this.generatorOptions = var1.getWorldName();
      this.allowCommands = var1.I();
   }

   public WorldInfo(WorldInfo var1) {
      this.terrainType = WorldType.DEFAULT;
      this.generatorOptions = "";
      this.borderCenterX = (double)0.0F;
      this.borderCenterZ = (double)0.0F;
      this.borderSize = (double)6.0E7F;
      this.borderSizeLerpTime = 0L;
      this.borderSizeLerpTarget = (double)0.0F;
      this.borderSafeZone = (double)5.0F;
      this.borderDamagePerBlock = 0.2;
      this.borderWarningDistance = 5;
      this.borderWarningTime = 15;
      this.theGameRules = new GameRules();
      this.randomSeed = var1.randomSeed;
      this.terrainType = var1.terrainType;
      this.generatorOptions = var1.generatorOptions;
      this.theGameType = var1.theGameType;
      this.mapFeaturesEnabled = var1.mapFeaturesEnabled;
      this.N = var1.N;
      this.Q = var1.Q;
      this.m = var1.m;
      this.totalTime = var1.totalTime;
      this.worldTime = var1.worldTime;
      this.lastTimePlayed = var1.lastTimePlayed;
      this.sizeOnDisk = var1.sizeOnDisk;
      this.playerTag = var1.playerTag;
      this.h = var1.h;
      this.levelName = var1.levelName;
      this.K = var1.K;
      this.a = var1.a;
      this.raining = var1.raining;
      this.p = var1.p;
      this.thundering = var1.thundering;
      this.hardcore = var1.hardcore;
      this.allowCommands = var1.allowCommands;
      this.initialized = var1.initialized;
      this.theGameRules = var1.theGameRules;
      this.difficulty = var1.difficulty;
      this.difficultyLocked = var1.difficultyLocked;
      this.borderCenterX = var1.borderCenterX;
      this.borderCenterZ = var1.borderCenterZ;
      this.borderSize = var1.borderSize;
      this.borderSizeLerpTime = var1.borderSizeLerpTime;
      this.borderSizeLerpTarget = var1.borderSizeLerpTarget;
      this.borderSafeZone = var1.borderSafeZone;
      this.borderDamagePerBlock = var1.borderDamagePerBlock;
      this.borderWarningTime = var1.borderWarningTime;
      this.borderWarningDistance = var1.borderWarningDistance;
   }

   public NBTTagCompound getNBTTagCompound() {
      NBTTagCompound var1 = new NBTTagCompound();
      this.updateTagCompound(var1, this.playerTag);
      return var1;
   }

   public NBTTagCompound cloneNBTCompound(NBTTagCompound var1) {
      NBTTagCompound var2 = new NBTTagCompound();
      this.updateTagCompound(var2, var1);
      return var2;
   }

   public void updateTagCompound(NBTTagCompound var1, NBTTagCompound var2) {
      var1.setLong("RandomSeed", this.randomSeed);
      var1.setString("generatorName", this.terrainType.getWorldTypeName());
      var1.setInteger("generatorVersion", this.terrainType.P());
      var1.setString("generatorOptions", this.generatorOptions);
      var1.setInteger("GameType", this.theGameType.getID());
      var1.setBoolean("MapFeatures", this.mapFeaturesEnabled);
      var1.setInteger("SpawnX", this.N);
      var1.setInteger("SpawnY", this.Q);
      var1.setInteger("SpawnZ", this.m);
      var1.setLong("Time", this.totalTime);
      var1.setLong("DayTime", this.worldTime);
      var1.setLong("SizeOnDisk", this.sizeOnDisk);
      var1.setLong("LastPlayed", MinecraftServer.getCurrentTimeMillis());
      var1.setString("LevelName", this.levelName);
      var1.setInteger("version", this.K);
      var1.setInteger("clearWeatherTime", this.t);
      var1.setInteger("rainTime", this.a);
      var1.setBoolean("raining", this.raining);
      var1.setInteger("thunderTime", this.p);
      var1.setBoolean("thundering", this.thundering);
      var1.setBoolean("hardcore", this.hardcore);
      var1.setBoolean("allowCommands", this.allowCommands);
      var1.setBoolean("initialized", this.initialized);
      var1.setDouble("BorderCenterX", this.borderCenterX);
      var1.setDouble("BorderCenterZ", this.borderCenterZ);
      var1.setDouble("BorderSize", this.borderSize);
      var1.setLong("BorderSizeLerpTime", this.borderSizeLerpTime);
      var1.setDouble("BorderSafeZone", this.borderSafeZone);
      var1.setDouble("BorderDamagePerBlock", this.borderDamagePerBlock);
      var1.setDouble("BorderSizeLerpTarget", this.borderSizeLerpTarget);
      var1.setDouble("BorderWarningBlocks", (double)this.borderWarningDistance);
      var1.setDouble("BorderWarningTime", (double)this.borderWarningTime);
      if (this.difficulty != null) {
         var1.setByte("Difficulty", (byte)this.difficulty.getDifficultyId());
      }

      var1.setBoolean("DifficultyLocked", this.difficultyLocked);
      var1.setTag("GameRules", this.theGameRules.writeToNBT());
      if (var2 != null) {
         var1.setTag("Player", var2);
      }

   }

   public long getSeed() {
      return this.randomSeed;
   }

   public int s() {
      return this.N;
   }

   public int n() {
      return this.Q;
   }

   public int C() {
      return this.m;
   }

   public long getWorldTotalTime() {
      return this.totalTime;
   }

   public long getWorldTime() {
      return this.worldTime;
   }

   public long getSizeOnDisk() {
      return this.sizeOnDisk;
   }

   public NBTTagCompound getPlayerNBTTagCompound() {
      return this.playerTag;
   }

   public void v(int var1) {
      this.N = var1;
   }

   public void n(int var1) {
      this.Q = var1;
   }

   public void k(int var1) {
      this.m = var1;
   }

   public void setWorldTotalTime(long var1) {
      this.totalTime = var1;
   }

   public void setWorldTime(long var1) {
      this.worldTime = var1;
   }

   public void setSpawn(BlockPos var1) {
      this.N = var1.getX();
      this.Q = var1.getY();
      this.m = var1.getZ();
   }

   public String getWorldName() {
      return this.levelName;
   }

   public void setWorldName(String var1) {
      this.levelName = var1;
   }

   public int O() {
      return this.K;
   }

   public void Y(int var1) {
      this.K = var1;
   }

   public long getLastTimePlayed() {
      return this.lastTimePlayed;
   }

   public int x() {
      return this.t;
   }

   public void T(int var1) {
      this.t = var1;
   }

   public boolean isThundering() {
      return this.thundering;
   }

   public void setThundering(boolean var1) {
      this.thundering = var1;
   }

   public int H() {
      return this.p;
   }

   public void a(int var1) {
      this.p = var1;
   }

   public boolean isRaining() {
      return this.raining;
   }

   public void setRaining(boolean var1) {
      this.raining = var1;
   }

   public int E() {
      return this.a;
   }

   public void o(int var1) {
      this.a = var1;
   }

   public WorldSettings$GameType getGameType() {
      return this.theGameType;
   }

   public boolean isMapFeaturesEnabled() {
      return this.mapFeaturesEnabled;
   }

   public void setMapFeaturesEnabled(boolean var1) {
      this.mapFeaturesEnabled = var1;
   }

   public void setGameType(WorldSettings$GameType var1) {
      this.theGameType = var1;
   }

   public boolean isHardcoreModeEnabled() {
      return this.hardcore;
   }

   public void setHardcore(boolean var1) {
      this.hardcore = var1;
   }

   public WorldType getTerrainType() {
      return this.terrainType;
   }

   public void setTerrainType(WorldType var1) {
      this.terrainType = var1;
   }

   public String getGeneratorOptions() {
      return this.generatorOptions;
   }

   public boolean areCommandsAllowed() {
      return this.allowCommands;
   }

   public void setAllowCommands(boolean var1) {
      this.allowCommands = var1;
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public void setServerInitialized(boolean var1) {
      this.initialized = var1;
   }

   public GameRules getGameRulesInstance() {
      return this.theGameRules;
   }

   public double getBorderCenterX() {
      return this.borderCenterX;
   }

   public double getBorderCenterZ() {
      return this.borderCenterZ;
   }

   public double getBorderSize() {
      return this.borderSize;
   }

   public void setBorderSize(double var1) {
      this.borderSize = var1;
   }

   public long getBorderLerpTime() {
      return this.borderSizeLerpTime;
   }

   public void setBorderLerpTime(long var1) {
      this.borderSizeLerpTime = var1;
   }

   public double getBorderLerpTarget() {
      return this.borderSizeLerpTarget;
   }

   public void setBorderLerpTarget(double var1) {
      this.borderSizeLerpTarget = var1;
   }

   public void getBorderCenterZ(double var1) {
      this.borderCenterZ = var1;
   }

   public void getBorderCenterX(double var1) {
      this.borderCenterX = var1;
   }

   public double getBorderSafeZone() {
      return this.borderSafeZone;
   }

   public void setBorderSafeZone(double var1) {
      this.borderSafeZone = var1;
   }

   public double getBorderDamagePerBlock() {
      return this.borderDamagePerBlock;
   }

   public void setBorderDamagePerBlock(double var1) {
      this.borderDamagePerBlock = var1;
   }

   public int getBorderWarningDistance() {
      return this.borderWarningDistance;
   }

   public int getBorderWarningTime() {
      return this.borderWarningTime;
   }

   public void setBorderWarningDistance(int var1) {
      this.borderWarningDistance = var1;
   }

   public void setBorderWarningTime(int var1) {
      this.borderWarningTime = var1;
   }

   public EnumDifficulty getDifficulty() {
      return this.difficulty;
   }

   public void setDifficulty(EnumDifficulty var1) {
      this.difficulty = var1;
   }

   public boolean isDifficultyLocked() {
      return this.difficultyLocked;
   }

   public void setDifficultyLocked(boolean var1) {
      this.difficultyLocked = var1;
   }

   public void addToCrashReport(CrashReportCategory var1) {
      var1.addCrashSectionCallable("Level seed", new WorldInfo$1(this));
      var1.addCrashSectionCallable("Level generator", new WorldInfo$2(this));
      var1.addCrashSectionCallable("Level generator options", new WorldInfo$3(this));
      var1.addCrashSectionCallable("Level spawn location", new WorldInfo$4(this));
      var1.addCrashSectionCallable("Level time", new WorldInfo$5(this));
      var1.addCrashSectionCallable("Level dimension", new WorldInfo$6(this));
      var1.addCrashSectionCallable("Level storage version", new WorldInfo$7(this));
      var1.addCrashSectionCallable("Level weather", new WorldInfo$8(this));
      var1.addCrashSectionCallable("Level game mode", new WorldInfo$9(this));
   }

   static {
      DEFAULT_DIFFICULTY = EnumDifficulty.NORMAL;
   }
}
