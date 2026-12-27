package client.minecraft;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.Vec3;

public class BlockStateEntry {
   final Vec3 vec3;
   int updateVersion;
   IBlockState iBlockState;

   BlockStateEntry(int var1, IBlockState var2, Vec3 var3) {
      this.updateVersion = var1;
      this.iBlockState = var2;
      this.vec3 = var3;
   }

   BlockStateEntry computeBlockStateEntry(int var1) {
      this.updateVersion = var1;
      return this;
   }

   void setIBlockState(IBlockState var1) {
      this.iBlockState = var1;
   }
}
