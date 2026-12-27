package client.minecraft;

import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;

public interface IRandomEntity {
   int getSeed();

   BlockPos getBlockPos();

   BiomeGenBase getBiomeGenBase();

   String getName();

   int getHealth();

   int getMaxHealth();
}
