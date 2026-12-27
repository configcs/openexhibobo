package net.minecraft.world.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldSettings$GameType;
import net.minecraft.world.WorldType;

public class DerivedWorldInfo extends WorldInfo {
   public final WorldInfo theWorldInfo;

   public DerivedWorldInfo(WorldInfo var1) {
      this.theWorldInfo = var1;
   }

   public NBTTagCompound getNBTTagCompound() {
      return this.theWorldInfo.getNBTTagCompound();
   }

   public NBTTagCompound cloneNBTCompound(NBTTagCompound var1) {
      return this.theWorldInfo.cloneNBTCompound(var1);
   }

   public long getSeed() {
      return this.theWorldInfo.getSeed();
   }

   public int s() {
      return this.theWorldInfo.s();
   }

   public int n() {
      return this.theWorldInfo.n();
   }

   public int C() {
      return this.theWorldInfo.C();
   }

   public long getWorldTotalTime() {
      return this.theWorldInfo.getWorldTotalTime();
   }

   public long getWorldTime() {
      return this.theWorldInfo.getWorldTime();
   }

   public long getSizeOnDisk() {
      return this.theWorldInfo.getSizeOnDisk();
   }

   public NBTTagCompound getPlayerNBTTagCompound() {
      return this.theWorldInfo.getPlayerNBTTagCompound();
   }

   public String getWorldName() {
      return this.theWorldInfo.getWorldName();
   }

   public int O() {
      return this.theWorldInfo.O();
   }

   public long getLastTimePlayed() {
      return this.theWorldInfo.getLastTimePlayed();
   }

   public boolean isThundering() {
      return this.theWorldInfo.isThundering();
   }

   public int H() {
      return this.theWorldInfo.H();
   }

   public boolean isRaining() {
      return this.theWorldInfo.isRaining();
   }

   public int E() {
      return this.theWorldInfo.E();
   }

   public WorldSettings$GameType getGameType() {
      return this.theWorldInfo.getGameType();
   }

   public void v(int var1) {
   }

   public void n(int var1) {
   }

   public void k(int var1) {
   }

   public void setWorldTotalTime(long var1) {
   }

   public void setWorldTime(long var1) {
   }

   public void setSpawn(BlockPos var1) {
   }

   public void setWorldName(String var1) {
   }

   public void Y(int var1) {
   }

   public void setThundering(boolean var1) {
   }

   public void a(int var1) {
   }

   public void setRaining(boolean var1) {
   }

   public void o(int var1) {
   }

   public boolean isMapFeaturesEnabled() {
      return this.theWorldInfo.isMapFeaturesEnabled();
   }

   public boolean isHardcoreModeEnabled() {
      return this.theWorldInfo.isHardcoreModeEnabled();
   }

   public WorldType getTerrainType() {
      return this.theWorldInfo.getTerrainType();
   }

   public void setTerrainType(WorldType var1) {
   }

   public boolean areCommandsAllowed() {
      return this.theWorldInfo.areCommandsAllowed();
   }

   public void setAllowCommands(boolean var1) {
   }

   public boolean isInitialized() {
      return this.theWorldInfo.isInitialized();
   }

   public void setServerInitialized(boolean var1) {
   }

   public GameRules getGameRulesInstance() {
      return this.theWorldInfo.getGameRulesInstance();
   }

   public EnumDifficulty getDifficulty() {
      return this.theWorldInfo.getDifficulty();
   }

   public void setDifficulty(EnumDifficulty var1) {
   }

   public boolean isDifficultyLocked() {
      return this.theWorldInfo.isDifficultyLocked();
   }

   public void setDifficultyLocked(boolean var1) {
   }
}
