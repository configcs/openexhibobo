package client.minecraft;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockModelRenderer$AmbientOcclusionFace;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BreakingFour;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;

public class BlockRenderContext {
   public IBlockState iBlockState;
   public BlockPos blockPos;
   public int blockId = -1;
   public int metadata = -1;
   public int breakingAnimation = -1;
   public int smartLeavesState = -1;
   public final float[] amountArray;
   public final BitSet bitSet;
   public final BlockModelRenderer$AmbientOcclusionFace ambientOcclusionFace;
   public CachedBlockPos cachedBlockPos;
   public boolean[] flagArray;
   public boolean[] flagArray_2;
   public boolean[] flagArray_3;
   public EnumFacing[] facingArray;
   public final List quadList;
   public final List quadArrayBuffer;
   public final BakedQuad[] bakedQuadArray;
   public final BakedQuad[] bakedQuadArray_2;
   public final BakedQuad[] bakedQuadArray_3;
   public final BakedQuad[] bakedQuadArray_4;
   public RegionRenderCacheBuilder regionRenderCacheBuilder;
   public final BlockModelList[] blockModelListArray;
   public boolean hasExtraLayerQuads;
   public static final int STATE_UNSET = -1;
   public static final int STATE_FALSE = 0;
   public static final int STATE_TRUE = 1;

   public BlockRenderContext(IBlockState var1, BlockPos var2) {
      this.amountArray = new float[EnumFacing.VALUES.length * 2];
      this.bitSet = new BitSet(3);
      this.ambientOcclusionFace = new BlockModelRenderer$AmbientOcclusionFace();
      this.cachedBlockPos = null;
      this.flagArray = null;
      this.flagArray_2 = null;
      this.flagArray_3 = null;
      this.facingArray = null;
      this.quadList = new ArrayList();
      this.quadArrayBuffer = new ArrayList();
      this.bakedQuadArray = new BakedQuad[1];
      this.bakedQuadArray_2 = new BakedQuad[2];
      this.bakedQuadArray_3 = new BakedQuad[3];
      this.bakedQuadArray_4 = new BakedQuad[4];
      this.regionRenderCacheBuilder = null;
      this.blockModelListArray = new BlockModelList[EnumWorldBlockLayer.values().length];
      this.hasExtraLayerQuads = false;
      this.iBlockState = var1;
      this.blockPos = var2;
   }

   public void reset(IBlockState var1, BlockPos var2) {
      if (this.iBlockState != var1 || this.blockPos != var2) {
         this.iBlockState = var1;
         this.blockPos = var2;
         this.blockId = -1;
         this.metadata = -1;
         this.breakingAnimation = -1;
         this.smartLeavesState = -1;
         this.bitSet.clear();
      }

   }

   public int getBlockId() {
      if (this.blockId < 0) {
         if (this.iBlockState instanceof BlockStateBase) {
            BlockStateBase var2 = (BlockStateBase)this.iBlockState;
            this.blockId = var2.k();
         }

         this.blockId = Block.getIdFromBlock(this.iBlockState.getBlock());
      }

      return this.blockId;
   }

   public int getBlockMetadata() {
      if (this.metadata < 0) {
         if (this.iBlockState instanceof BlockStateBase) {
            BlockStateBase var2 = (BlockStateBase)this.iBlockState;
            this.metadata = var2.e();
         }

         this.metadata = this.iBlockState.getBlock().getMetaFromState(this.iBlockState);
      }

      return this.metadata;
   }

   public float[] getAmountArray() {
      return this.amountArray;
   }

   public BitSet getBitSet() {
      return this.bitSet;
   }

   public BlockModelRenderer$AmbientOcclusionFace getAmbientOcclusionFace() {
      return this.ambientOcclusionFace;
   }

   public boolean hasBreakingQuads(List var1) {
      if (this.breakingAnimation == -1 && var1.size() > 0) {
         if (var1.get(0) instanceof BreakingFour) {
            this.breakingAnimation = 1;
         }

         this.breakingAnimation = 0;
      }

      return this.breakingAnimation == 1;
   }

   public boolean isBakedQuad(BakedQuad var1) {
      if (this.breakingAnimation < 0) {
         if (var1 instanceof BreakingFour) {
            this.breakingAnimation = 1;
         }

         this.breakingAnimation = 0;
      }

      return this.breakingAnimation == 1;
   }

   public boolean isBreaking() {
      return this.breakingAnimation == 1;
   }

   public IBlockState getIBlockState() {
      return this.iBlockState;
   }

   public CachedBlockPos getCachedBlockPos() {
      if (this.cachedBlockPos == null) {
         this.cachedBlockPos = new CachedBlockPos(0, 0, 0);
      }

      return this.cachedBlockPos;
   }

   public boolean[] getFlagArray() {
      if (this.flagArray == null) {
         this.flagArray = new boolean[4];
      }

      return this.flagArray;
   }

   public boolean[] getFlagArray_2() {
      if (this.flagArray_2 == null) {
         this.flagArray_2 = new boolean[4];
      }

      return this.flagArray_2;
   }

   public boolean[] getFlagArray_3() {
      if (this.flagArray_3 == null) {
         this.flagArray_3 = new boolean[4];
      }

      return this.flagArray_3;
   }

   public EnumFacing[] getFacingArray() {
      if (this.facingArray == null) {
         this.facingArray = new EnumFacing[4];
      }

      return this.facingArray;
   }

   public EnumFacing[] computeFacingArray(EnumFacing var1, EnumFacing var2, EnumFacing var3, EnumFacing var4) {
      EnumFacing[] var5 = this.getFacingArray();
      var5[0] = var1;
      var5[1] = var2;
      var5[2] = var3;
      var5[3] = var4;
      return var5;
   }

   public boolean isSmartLeaves() {
      if (this.smartLeavesState == -1) {
         if (Config.isTreesSmart() && this.iBlockState.getBlock() instanceof BlockLeaves) {
            this.smartLeavesState = 1;
         }

         this.smartLeavesState = 0;
      }

      return this.smartLeavesState == 1;
   }

   public List getQuadList() {
      return this.quadList;
   }

   public BakedQuad[] getBakedQuadArrayForBakedQuad(BakedQuad var1) {
      this.bakedQuadArray[0] = var1;
      return this.bakedQuadArray;
   }

   public BakedQuad[] computeBakedQuadArray(BakedQuad var1, BakedQuad var2) {
      this.bakedQuadArray_2[0] = var1;
      this.bakedQuadArray_2[1] = var2;
      return this.bakedQuadArray_2;
   }

   public BakedQuad[] computeBakedQuadArray(BakedQuad var1, BakedQuad var2, BakedQuad var3) {
      this.bakedQuadArray_3[0] = var1;
      this.bakedQuadArray_3[1] = var2;
      this.bakedQuadArray_3[2] = var3;
      return this.bakedQuadArray_3;
   }

   public BakedQuad[] computeBakedQuadArray(BakedQuad var1, BakedQuad var2, BakedQuad var3, BakedQuad var4) {
      this.bakedQuadArray_4[0] = var1;
      this.bakedQuadArray_4[1] = var2;
      this.bakedQuadArray_4[2] = var3;
      this.bakedQuadArray_4[3] = var4;
      return this.bakedQuadArray_4;
   }

   public List toQuadList(BakedQuad[] var1) {
      this.quadArrayBuffer.clear();
      if (var1 != null) {
         Collections.addAll(this.quadArrayBuffer, var1);
      }

      return this.quadArrayBuffer;
   }

   public RegionRenderCacheBuilder getRegionRenderCacheBuilder() {
      return this.regionRenderCacheBuilder;
   }

   public void setRegionRenderCacheBuilder(RegionRenderCacheBuilder var1) {
      this.regionRenderCacheBuilder = var1;
   }

   public BlockModelList computeBlockModelList(EnumWorldBlockLayer var1) {
      BlockModelList var2 = this.blockModelListArray[var1.ordinal()];
      if (var2 == null) {
         var2 = new BlockModelList();
         this.blockModelListArray[var1.ordinal()] = var2;
      }

      return var2;
   }

   public boolean hasExtraLayerQuads() {
      return this.hasExtraLayerQuads;
   }

   public void setHasExtraLayerQuads(boolean var1) {
      this.hasExtraLayerQuads = var1;
   }
}
