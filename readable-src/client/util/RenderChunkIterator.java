package client.util;

import client.minecraft.CachedBlockPos;
import java.util.Iterator;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.BlockPos;

public class RenderChunkIterator implements Iterator {
   public final ViewFrustum viewFrustum;
   public final BlockRegionIterator blockRegionIterator;
   public final CachedBlockPos cachedBlockPos = new CachedBlockPos(0, 0, 0);
   public static final String NOT_IMPLEMENTED_MESSAGE = "Not implemented";

   public RenderChunkIterator(ViewFrustum var1, BlockPos var2, BlockPos var3, int var4, int var5) {
      this.viewFrustum = var1;
      this.blockRegionIterator = new BlockRegionIterator(var2, var3, var4, var5);
   }

   public boolean hasNext() {
      return this.blockRegionIterator.hasNext();
   }

   public RenderChunk getRenderChunk() {
      BlockPos var1 = this.blockRegionIterator.getBlockPos();
      this.cachedBlockPos.setPosition(var1.getX() << 4, var1.getY() << 4, var1.getZ() << 4);
      RenderChunk var2 = this.viewFrustum.getRenderChunk(this.cachedBlockPos);
      return var2;
   }

   public void remove() {
      throw new RuntimeException("Not implemented");
   }

   public Object next() {
      return this.getRenderChunk();
   }
}
