package client.util;

import client.minecraft.BlockColorizer;
import client.minecraft.CustomColors;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;

public class BlockColorResolver implements BlockColorizer {
   public int getColorAtPos(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      return CustomColors.customColormap_2 != null ? CustomColors.customColormap_2.getColorAtPosition(var2, var3) : ColorizerFoliage.getFoliageColorPine();
   }

   public boolean isUsingDefaultColor() {
      return CustomColors.customColormap_2 == null;
   }
}
