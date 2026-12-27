package client.minecraft;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;

public class BlockColorProvider implements BlockColorizer {
   public int getColorAtPos(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return CustomColors.customColormap_3 != null ? CustomColors.customColormap_3.getColorAtPosition(var2, var3) : ColorizerFoliage.getFoliageColorBirch();
   }

   public boolean isUsingDefaultColor() {
      return CustomColors.customColormap_3 == null;
   }
}
