package net.minecraft.client.renderer;

import client.minecraft.DynamicLights;
import java.util.ArrayDeque;
import java.util.Arrays;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3i;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk$EnumCreateEntityType;

public class RegionRenderCache extends ChunkCache {
   public static final IBlockState DEFAULT_STATE;
   public final BlockPos position;
   public int[] combinedLights;
   public IBlockState[] blockStates;
   public static ArrayDeque s;
   public static ArrayDeque k;
   public static int i;

   public RegionRenderCache(World var1, BlockPos var2, BlockPos var3, int var4) {
      super(var1, var2, var3, var4);
      this.position = var2.subtract(new Vec3i(var4, var4, var4));
      boolean var5 = true;
      this.combinedLights = N(8000);
      Arrays.fill(this.combinedLights, -1);
      this.blockStates = s(8000);
   }

   public TileEntity getTileEntity(BlockPos var1) {
      int var2 = (var1.getX() >> 4) - this.chunkX;
      int var3 = (var1.getZ() >> 4) - this.chunkZ;
      return this.chunkArray[var2][var3].getTileEntity(var1, Chunk$EnumCreateEntityType.QUEUED);
   }

   public int getCombinedLight(BlockPos var1, int var2) {
      int var3 = this.getPositionIndex(var1);
      int var4 = this.combinedLights[var3];
      if (var4 == -1) {
         var4 = super.getCombinedLight(var1, var2);
         if (Config.isDynamicLights() && !this.getBlockState(var1).getBlock().isOpaqueCube()) {
            var4 = DynamicLights.combineBlockLight(var1, var4);
         }

         this.combinedLights[var3] = var4;
      }

      return var4;
   }

   public IBlockState getBlockState(BlockPos var1) {
      int var2 = this.getPositionIndex(var1);
      IBlockState var3 = this.blockStates[var2];
      if (var3 == null) {
         var3 = this.R(var1);
         this.blockStates[var2] = var3;
      }

      return var3;
   }

   public IBlockState R(BlockPos var1) {
      return super.getBlockState(var1);
   }

   public int getPositionIndex(BlockPos var1) {
      int var2 = var1.getX() - this.position.getX();
      int var3 = var1.getY() - this.position.getY();
      int var4 = var1.getZ() - this.position.getZ();
      return var2 * 400 + var4 * 20 + var3;
   }

   public void E() {
      m(this.combinedLights);
      Y(this.blockStates);
   }

   public static int[] N(int var0) {
      synchronized(s) {
         int[] var2 = (int[])s.pollLast();
         if (var2 == null || var2.length < var0) {
            var2 = new int[var0];
         }

         return var2;
      }
   }

   public static void m(int[] var0) {
      synchronized(s) {
         if (s.size() < i) {
            s.add(var0);
         }

      }
   }

   public static IBlockState[] s(int var0) {
      synchronized(k) {
         IBlockState[] var3 = (IBlockState[])k.pollLast();
         if (var3 != null && var3.length >= var0) {
            Arrays.fill(var3, (Object)null);
         } else {
            var3 = new IBlockState[var0];
         }

         return var3;
      }
   }

   public static void Y(IBlockState[] var0) {
      synchronized(k) {
         if (k.size() < i) {
            k.add(var0);
         }

      }
   }

   static {
      DEFAULT_STATE = Blocks.air.getDefaultState();
      s = new ArrayDeque();
      k = new ArrayDeque();
      i = Config.clamp(Runtime.getRuntime().availableProcessors(), 1, 32);
   }
}
