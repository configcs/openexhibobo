package client.minecraft.optifine;

import client.minecraft.BlockColorizer;
import client.minecraft.CustomColors;
import client.minecraft.Reflector;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;

public class FoliageColorizer implements BlockColorizer {
   public int getColorAtPos(IBlockState var1, IBlockAccess var2, BlockPos var3) {
      BiomeGenBase var4 = CustomColors.computeBiomeGenBase(var2, var3);
      return CustomColors.customColormap != null ? CustomColors.customColormap.getColorForBiome(var4, var3) : (Reflector.reflectorMethod_18.exists() ? Reflector.invokeInt(var4, Reflector.reflectorMethod_18, new Object[0]) : var4.g);
   }

   public boolean isUsingDefaultColor() {
      return false;
   }
}
