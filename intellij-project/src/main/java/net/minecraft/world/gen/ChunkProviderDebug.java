package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;

public class ChunkProviderDebug implements IChunkProvider {
   public static final List Z = Lists.newArrayList();
   public static int J = 0;
   public static int R = 0;
   public final World world;
   public static final String a = "DebugLevelSource";

   public ChunkProviderDebug(World var1) {
      this.world = var1;
   }

   public Chunk provideChunk(int var1, int var2) {
      ChunkPrimer var4 = new ChunkPrimer();

      for(int var5 = 0; var5 < 16; ++var5) {
         for(int var6 = 0; var6 < 16; ++var6) {
            int var7 = var1 * 16 + var5;
            int var8 = var2 * 16 + var6;
            var4.setBlockState(var5, 60, var6, Blocks.barrier.getDefaultState());
            IBlockState var9 = f(var7, var8);
            if (var9 != null) {
               var4.setBlockState(var5, 70, var6, var9);
            }
         }
      }

      Chunk var10 = new Chunk(this.world, var4, var1, var2);
      var10.generateSkylightMap();
      BiomeGenBase[] var11 = this.world.getWorldChunkManager().loadBlockGeneratorData((BiomeGenBase[])null, var1 * 16, var2 * 16, 16, 16);
      byte[] var12 = var10.getBiomeArray();

      for(int var13 = 0; var13 < var12.length; ++var13) {
         var12[var13] = (byte)var11[var13].biomeID;
      }

      var10.generateSkylightMap();
      return var10;
   }

   public static IBlockState f(int var0, int var1) {
      IBlockState var2 = null;
      if (var0 > 0 && var1 > 0 && var0 % 2 != 0 && var1 % 2 != 0) {
         var0 /= 2;
         var1 /= 2;
         if (var0 <= J && var1 <= R) {
            int var3 = MathHelper.abs_int(var0 * J + var1);
            if (var3 < Z.size()) {
               var2 = (IBlockState)Z.get(var3);
            }
         }
      }

      return var2;
   }

   public boolean chunkExists(int var1, int var2) {
      return true;
   }

   public void populate(IChunkProvider var1, int var2, int var3) {
   }

   public boolean populateChunk(IChunkProvider var1, Chunk var2, int var3, int var4) {
      return false;
   }

   public boolean saveChunks(boolean var1, IProgressUpdate var2) {
      return true;
   }

   public void saveExtraData() {
   }

   public boolean unloadQueuedChunks() {
      return false;
   }

   public boolean canSave() {
      return true;
   }

   public String makeString() {
      return "DebugLevelSource";
   }

   public List getPossibleCreatures(EnumCreatureType var1, BlockPos var2) {
      BiomeGenBase var3 = this.world.getBiomeGenForCoords(var2);
      return var3.getSpawnableList(var1);
   }

   public BlockPos getStrongholdGen(World var1, String var2, BlockPos var3) {
      return null;
   }

   public int getLoadedChunkCount() {
      return 0;
   }

   public void recreateStructures(Chunk var1, int var2, int var3) {
   }

   public Chunk provideChunk(BlockPos var1) {
      return this.provideChunk(var1.getX() >> 4, var1.getZ() >> 4);
   }

   static {
      for(Block var1 : client.util.DecompilerRuntime.<Block>asIterable(Block.blockRegistry)) {
         Z.addAll(var1.getBlockState().getValidStates());
      }

      J = MathHelper.ceilFloat(MathHelper.sqrt_float((float)Z.size()));
      R = MathHelper.ceilFloat((float)Z.size() / (float)J);
   }
}
