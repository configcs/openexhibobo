package net.minecraft.client.renderer;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.resources.model.ModelResourceLocation;

public class BlockModelShapes$2 extends StateMapperBase {
   BlockModelShapes$2(BlockModelShapes var1) {
   }

   public ModelResourceLocation getModelResourceLocation(IBlockState var1) {
      return new ModelResourceLocation("dead_bush", "normal");
   }
}
