package client.minecraft;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.init.Blocks;

public class BlockModelList {
   public final List bakedQuads = new ArrayList();
   public final List blockStates = new ArrayList();
   public final List singleQuadList = Arrays.asList();

   public void add(BakedQuad var1, IBlockState var2) {
      if (var1 != null) {
         this.bakedQuads.add(var1);
         this.blockStates.add(var2);
      }

   }

   public int size() {
      return this.bakedQuads.size();
   }

   public BakedQuad computeBakedQuad(int var1) {
      return (BakedQuad)this.bakedQuads.get(var1);
   }

   public IBlockState computeIBlockState(int var1) {
      return var1 >= 0 && var1 < this.blockStates.size() ? (IBlockState)this.blockStates.get(var1) : Blocks.air.getDefaultState();
   }

   public List getListForBakedQuad(BakedQuad var1) {
      this.singleQuadList.set(0, var1);
      return this.singleQuadList;
   }

   public void clear() {
      this.bakedQuads.clear();
      this.blockStates.clear();
   }
}
