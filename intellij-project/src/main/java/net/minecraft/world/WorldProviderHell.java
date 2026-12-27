package net.minecraft.world;

import net.minecraft.util.Vec3;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderHell;

public class WorldProviderHell extends WorldProvider {
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerHell(BiomeGenBase.hell, 0.0F);
      this.V = true;
      this.D = true;
      this.dimensionId = -1;
   }

   public Vec3 getFogColor(float var1, float var2) {
      return new Vec3((double)0.2F, (double)0.03F, (double)0.03F);
   }

   public void generateLightBrightnessTable() {
      float var2 = 0.1F;
      int var3 = 0;
      if (var3 <= 15) {
         float var4 = 1.0F - (float)var3 / 15.0F;
         this.lightBrightnessTable[var3] = (1.0F - var4) / (var4 * 3.0F + 1.0F) * (1.0F - var2) + var2;
         ++var3;
      }

   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderHell(this.worldObj, this.worldObj.getWorldInfo().isMapFeaturesEnabled(), this.worldObj.getTotalWorldTime());
   }

   public boolean a() {
      return false;
   }

   public boolean canCoordinateBeSpawn(int var1, int var2) {
      return false;
   }

   public float calculateCelestialAngle(long var1, float var3) {
      return 0.5F;
   }

   public boolean J() {
      return false;
   }

   public boolean doesXZShowFog(int var1, int var2) {
      return true;
   }

   public String getDimensionName() {
      return "Nether";
   }

   public String getInternalNameSuffix() {
      return "_nether";
   }

   public WorldBorder getWorldBorder() {
      return new WorldProviderHell$1(this);
   }
}
