package net.minecraft.world.biome;

public class BiomeCache$Block {
   public float[] rainfallValues = new float[256];
   public BiomeGenBase[] biomes = new BiomeGenBase[256];
   public int xPosition;
   public int zPosition;
   public long lastAccessTime;

   public BiomeCache$Block(final BiomeCache var1, int var2, int var3) {
      this.xPosition = var2;
      this.zPosition = var3;
      var1.chunkManager.getRainfall(this.rainfallValues, var2 << 4, var3 << 4, 16, 16);
      var1.chunkManager.getBiomeGenAt(this.biomes, var2 << 4, var3 << 4, 16, 16, false);
   }

   public BiomeGenBase getBiomeGenAt(int var1, int var2) {
      return this.biomes[var1 & 15 | (var2 & 15) << 4];
   }
}
