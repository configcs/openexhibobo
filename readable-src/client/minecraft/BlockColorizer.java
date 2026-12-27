package client.minecraft;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;

public interface BlockColorizer {
   int getColorAtPos(IBlockState var1, IBlockAccess var2, BlockPos var3);

   boolean isUsingDefaultColor();
}
