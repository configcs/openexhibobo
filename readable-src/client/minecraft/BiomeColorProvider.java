package client.minecraft;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeColorProvider implements BlockColorizer {
   public int getColorAtPos(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      BiomeGenBase var4 = CustomColors.computeBiomeGenBase(var2, var3);
      return CustomColors.customColormap_5 != null && var4 == BiomeGenBase.swampland ? CustomColors.customColormap_5.getColorForBiome(var4, var3) : var4.getGrassColorAtPos(var3);
   }

   public boolean isUsingDefaultColor() {
      return false;
   }
}
