package net.minecraft.world;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.Chunk$EnumCreateEntityType;

public class ChunkCache implements IBlockAccess {
   public int chunkX;
   public int chunkZ;
   public Chunk[][] chunkArray;
   public boolean hasExtendedLevels;
   public World worldObj;

   public ChunkCache(World var1, BlockPos var2, BlockPos var3, int var4) {
      this.worldObj = var1;
      this.chunkX = var2.getX() - var4 >> 4;
      this.chunkZ = var2.getZ() - var4 >> 4;
      int var6 = var3.getX() + var4 >> 4;
      int var7 = var3.getZ() + var4 >> 4;
      this.chunkArray = new Chunk[var6 - this.chunkX + 1][var7 - this.chunkZ + 1];
      this.hasExtendedLevels = true;

      for(int var8 = this.chunkX; var8 <= var6; ++var8) {
         for(int var9 = this.chunkZ; var9 <= var7; ++var9) {
            this.chunkArray[var8 - this.chunkX][var9 - this.chunkZ] = var1.getChunkFromChunkCoords(var8, var9);
         }
      }

      for(int var11 = var2.getX() >> 4; var11 <= var3.getX() >> 4; ++var11) {
         for(int var12 = var2.getZ() >> 4; var12 <= var3.getZ() >> 4; ++var12) {
            Chunk var10 = this.chunkArray[var11 - this.chunkX][var12 - this.chunkZ];
            if (var10 != null && !var10.getAreLevelsEmpty(var2.getY(), var3.getY())) {
               this.hasExtendedLevels = false;
            }
         }
      }

   }

   public boolean extendedLevelsInChunkCache() {
      return this.hasExtendedLevels;
   }

   public TileEntity getTileEntity(BlockPos var1) {
      int var2 = (var1.getX() >> 4) - this.chunkX;
      int var3 = (var1.getZ() >> 4) - this.chunkZ;
      return this.chunkArray[var2][var3].getTileEntity(var1, Chunk$EnumCreateEntityType.IMMEDIATE);
   }

   public int getCombinedLight(BlockPos var1, int var2) {
      int var3 = this.getLightForExt(EnumSkyBlock.SKY, var1);
      int var4 = this.getLightForExt(EnumSkyBlock.BLOCK, var1);
      if (var4 < var2) {
         var4 = var2;
      }

      return var3 << 20 | var4 << 4;
   }

   public IBlockState getBlockState(BlockPos var1) {
      if (var1.getY() >= 0 && var1.getY() < 256) {
         int var2 = (var1.getX() >> 4) - this.chunkX;
         int var3 = (var1.getZ() >> 4) - this.chunkZ;
         if (var2 >= 0 && var2 < this.chunkArray.length && var3 >= 0 && var3 < this.chunkArray[var2].length) {
            Chunk var4 = this.chunkArray[var2][var3];
            if (var4 != null) {
               return var4.getBlockState(var1);
            }
         }
      }

      return Blocks.air.getDefaultState();
   }

   public BiomeGenBase getBiomeGenForCoords(BlockPos var1) {
      return this.worldObj.getBiomeGenForCoords(var1);
   }

   public int getLightForExt(EnumSkyBlock var1, BlockPos var2) {
      if (var1 == EnumSkyBlock.SKY && this.worldObj.provider.T()) {
         return 0;
      } else if (var2.getY() >= 0 && var2.getY() < 256) {
         if (this.getBlockState(var2).getBlock().getUseNeighborBrightness()) {
            int var10 = 0;

            for(EnumFacing var8 : EnumFacing.values()) {
               int var9 = this.getLightFor(var1, var2.offset(var8));
               if (var9 > var10) {
                  var10 = var9;
               }

               if (var10 >= 15) {
                  return var10;
               }
            }

            return var10;
         } else {
            int var4 = (var2.getX() >> 4) - this.chunkX;
            int var5 = (var2.getZ() >> 4) - this.chunkZ;
            return this.chunkArray[var4][var5].getLightFor(var1, var2);
         }
      } else {
         return var1.defaultLightValue;
      }
   }

   public boolean isAirBlock(BlockPos var1) {
      return this.getBlockState(var1).getBlock().getMaterial() == Material.air;
   }

   public int getLightFor(EnumSkyBlock var1, BlockPos var2) {
      if (var2.getY() >= 0 && var2.getY() < 256) {
         int var3 = (var2.getX() >> 4) - this.chunkX;
         int var4 = (var2.getZ() >> 4) - this.chunkZ;
         return this.chunkArray[var3][var4].getLightFor(var1, var2);
      } else {
         return var1.defaultLightValue;
      }
   }

   public int getStrongPower(BlockPos var1, EnumFacing var2) {
      IBlockState var3 = this.getBlockState(var1);
      return var3.getBlock().getStrongPower(this, var1, var3, var2);
   }

   public WorldType getWorldType() {
      return this.worldObj.getWorldType();
   }
}
