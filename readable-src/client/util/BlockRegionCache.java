package client.util;

import client.minecraft.DynamicLights;
import client.minecraft.Reflector;
import java.util.Arrays;
import net.minecraft.block.state.IBlockState;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;

public class BlockRegionCache implements IBlockAccess {
   public final ChunkCache chunkCache;
   public final int originX;
   public final int originY;
   public final int originZ;
   public final int sizeX;
   public final int sizeY;
   public final int sizeZ;
   public final int layerSize;
   public int[] valueArray;
   public IBlockState[] iBlockStateArray;
   public final int totalSize;
   public final boolean useDynamicLights = Config.isDynamicLights();
   public static final ArrayPool arrayPool;
   public static final ArrayPool arrayPool_2;

   public BlockRegionCache(ChunkCache var1, BlockPos var2, BlockPos var3, int var4) {
      this.chunkCache = var1;
      int var6 = var2.getX() - var4 >> 4;
      int var7 = var2.getY() - var4 >> 4;
      int var8 = var2.getZ() - var4 >> 4;
      int var9 = var3.getX() + var4 >> 4;
      int var10 = var3.getY() + var4 >> 4;
      int var11 = var3.getZ() + var4 >> 4;
      this.sizeX = var9 - var6 + 1 << 4;
      this.sizeY = var10 - var7 + 1 << 4;
      this.sizeZ = var11 - var8 + 1 << 4;
      this.layerSize = this.sizeX * this.sizeY;
      this.totalSize = this.sizeX * this.sizeY * this.sizeZ;
      this.originX = var6 << 4;
      this.originY = var7 << 4;
      this.originZ = var8 << 4;
   }

   public int getIntForBlockPos(BlockPos var1) {
      int var2 = var1.getX() - this.originX;
      if (var2 >= 0 && var2 < this.sizeX) {
         int var3 = var1.getY() - this.originY;
         if (var3 >= 0 && var3 < this.sizeY) {
            int var4 = var1.getZ() - this.originZ;
            return var4 >= 0 && var4 < this.sizeZ ? var4 * this.layerSize + var3 * this.sizeX + var2 : -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public int getCombinedLight(BlockPos var1, int var2) {
      int var3 = this.getIntForBlockPos(var1);
      if (var3 >= 0 && var3 < this.totalSize && this.valueArray != null) {
         int var4 = this.valueArray[var3];
         if (var4 == -1) {
            var4 = this.calculateCombinedLight(var1, var2);
            this.valueArray[var3] = var4;
         }

         return var4;
      } else {
         return this.calculateCombinedLight(var1, var2);
      }
   }

   public int calculateCombinedLight(BlockPos var1, int var2) {
      int var3 = this.chunkCache.getCombinedLight(var1, var2);
      if (this.useDynamicLights && !this.getBlockState(var1).getBlock().isOpaqueCube()) {
         var3 = DynamicLights.combineBlockLight(var1, var3);
      }

      return var3;
   }

   public IBlockState getBlockState(BlockPos var1) {
      int var2 = this.getIntForBlockPos(var1);
      if (var2 >= 0 && var2 < this.totalSize && this.iBlockStateArray != null) {
         IBlockState var3 = this.iBlockStateArray[var2];
         if (var3 == null) {
            var3 = this.chunkCache.getBlockState(var1);
            this.iBlockStateArray[var2] = var3;
         }

         return var3;
      } else {
         return this.chunkCache.getBlockState(var1);
      }
   }

   public void resetCache() {
      if (this.valueArray == null) {
         this.valueArray = (int[])arrayPool.acquire(this.totalSize);
      }

      Arrays.fill(this.valueArray, -1);
      if (this.iBlockStateArray == null) {
         this.iBlockStateArray = (IBlockState[])arrayPool_2.acquire(this.totalSize);
      }

      Arrays.fill(this.iBlockStateArray, (Object)null);
   }

   public void releaseCache() {
      arrayPool.release(this.valueArray);
      this.valueArray = null;
      arrayPool_2.release(this.iBlockStateArray);
      this.iBlockStateArray = null;
   }

   public boolean extendedLevelsInChunkCache() {
      return this.chunkCache.extendedLevelsInChunkCache();
   }

   public BiomeGenBase getBiomeGenForCoords(BlockPos var1) {
      return this.chunkCache.getBiomeGenForCoords(var1);
   }

   public int getStrongPower(BlockPos var1, EnumFacing var2) {
      return this.chunkCache.getStrongPower(var1, var2);
   }

   public TileEntity getTileEntity(BlockPos var1) {
      return this.chunkCache.getTileEntity(var1);
   }

   public WorldType getWorldType() {
      return this.chunkCache.getWorldType();
   }

   public boolean isAirBlock(BlockPos var1) {
      return this.chunkCache.isAirBlock(var1);
   }

   public boolean isBlockPos(BlockPos var1, EnumFacing var2, boolean var3) {
      return Reflector.invokeBoolean(this.chunkCache, Reflector.reflectorMethod_33, new Object[]{var1, var2, var3});
   }

   static {
      arrayPool = new ArrayPool(Integer.TYPE, 16);
      arrayPool_2 = new ArrayPool(IBlockState.class, 16);
   }
}
