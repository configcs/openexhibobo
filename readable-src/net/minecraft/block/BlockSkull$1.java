package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntitySkull;

public class BlockSkull$1 implements Predicate {
   public boolean apply(BlockWorldState var1) {
      return var1.getBlockState() != null && var1.getBlockState().getBlock() == Blocks.skull && var1.getTileEntity() instanceof TileEntitySkull && ((TileEntitySkull)var1.getTileEntity()).getSkullType() == 1;
   }

   public boolean apply(Object var1) {
      return this.apply((BlockWorldState)var1);
   }
}
