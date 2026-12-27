package net.minecraft.client.renderer;

import com.google.common.collect.Maps;
import java.util.LinkedHashMap;
import net.minecraft.block.BlockStoneSlab;
import net.minecraft.block.BlockStoneSlabNew;
import net.minecraft.block.BlockStoneSlabNew$EnumType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.resources.model.ModelResourceLocation;

public class BlockModelShapes$7 extends StateMapperBase {
   BlockModelShapes$7(BlockModelShapes var1) {
   }

   public ModelResourceLocation getModelResourceLocation(IBlockState var1) {
      LinkedHashMap var2 = Maps.newLinkedHashMap(var1.getProperties());
      String var3 = BlockStoneSlabNew.VARIANT.getName((Enum)((BlockStoneSlabNew$EnumType)var2.remove(BlockStoneSlabNew.VARIANT)));
      var2.remove(BlockStoneSlab.SEAMLESS);
      String var4 = (Boolean)var1.getValue(BlockStoneSlabNew.SEAMLESS) ? "all" : "normal";
      return new ModelResourceLocation(var3 + "_double_slab", var4);
   }
}
