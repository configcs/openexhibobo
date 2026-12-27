package net.minecraft.world;

import net.minecraft.world.storage.WorldInfo;

public final class WorldSettings {
   public final long seed;
   public final WorldSettings$GameType theGameType;
   public final boolean e;
   public final boolean r;
   public final WorldType terrainType;
   public boolean J;
   public boolean y;
   public String worldName;

   public WorldSettings(long var1, WorldSettings$GameType var3, boolean var4, boolean var5, WorldType var6) {
      this.worldName = "";
      this.seed = var1;
      this.theGameType = var3;
      this.e = var4;
      this.r = var5;
      this.terrainType = var6;
   }

   public WorldSettings(WorldInfo var1) {
      this(var1.getSeed(), var1.getGameType(), var1.isMapFeaturesEnabled(), var1.isHardcoreModeEnabled(), var1.getTerrainType());
   }

   public WorldSettings E() {
      this.y = true;
      return this;
   }

   public WorldSettings F() {
      this.J = true;
      return this;
   }

   public WorldSettings setWorldName(String var1) {
      this.worldName = var1;
      return this;
   }

   public boolean q() {
      return this.y;
   }

   public long getSeed() {
      return this.seed;
   }

   public WorldSettings$GameType getGameType() {
      return this.theGameType;
   }

   public boolean Y() {
      return this.r;
   }

   public boolean W() {
      return this.e;
   }

   public WorldType getTerrainType() {
      return this.terrainType;
   }

   public boolean I() {
      return this.J;
   }

   public static WorldSettings$GameType getGameTypeById(int var0) {
      return WorldSettings$GameType.getByID(var0);
   }

   public String getWorldName() {
      return this.worldName;
   }
}
