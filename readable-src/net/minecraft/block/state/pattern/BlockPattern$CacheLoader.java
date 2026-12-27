package net.minecraft.block.state.pattern;

import com.google.common.cache.CacheLoader;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class BlockPattern$CacheLoader extends CacheLoader {
   public final World world;
   public final boolean e;

   public BlockPattern$CacheLoader(World var1, boolean var2) {
      this.world = var1;
      this.e = var2;
   }

   public BlockWorldState load(BlockPos var1) throws Exception {
      return new BlockWorldState(this.world, var1, this.e);
   }

   public Object load(Object var1) throws Exception {
      return this.load((BlockPos)var1);
   }
}
