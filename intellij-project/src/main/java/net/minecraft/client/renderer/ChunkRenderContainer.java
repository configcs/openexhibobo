package net.minecraft.client.renderer;

import client.minecraft.RenderBitsets;
import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;

public abstract class ChunkRenderContainer {
   public double viewEntityX;
   public double viewEntityY;
   public double viewEntityZ;
   public List renderChunks = Lists.newArrayListWithCapacity(17424);
   public boolean initialized;
   public BitSet W;
   public final BitSet Q = new BitSet();

   public void initialize(double var1, double var3, double var5) {
      this.initialized = true;
      this.renderChunks.clear();
      this.viewEntityX = var1;
      this.viewEntityY = var3;
      this.viewEntityZ = var5;
      if (RenderBitsets.isEnabled()) {
         if (this.W != null) {
            RenderBitsets.processBitSet(this.W);
         } else {
            this.W = this.Q;
         }

         this.W.clear();
      } else if (this.W != null) {
         RenderBitsets.processBitSet(this.W);
         this.W = null;
      }

   }

   public void preRenderChunk(RenderChunk var1) {
      BlockPos var2 = var1.getPosition();
      GlStateManager.translate((float)((double)var2.getX() - this.viewEntityX), (float)((double)var2.getY() - this.viewEntityY), (float)((double)var2.getZ() - this.viewEntityZ));
   }

   public void c(RenderChunk var1, EnumWorldBlockLayer var2) {
      this.renderChunks.add(var1);
      if (this.W != null) {
         BitSet var3 = var1.compiledChunk.F(var2);
         if (var3 != null) {
            this.W.or(var3);
         }
      }

   }

   public abstract void renderChunkLayer(EnumWorldBlockLayer var1);
}
