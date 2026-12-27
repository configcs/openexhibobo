package net.minecraft.client.renderer.chunk;

public class ChunkRenderDispatcher$1 implements Runnable {
   final ChunkCompileTaskGenerator u;
   final ChunkRenderDispatcher L;

   ChunkRenderDispatcher$1(ChunkRenderDispatcher var1, ChunkCompileTaskGenerator var2) {
      this.L = var1;
      this.u = var2;
   }

   public void run() {
      this.L.queueChunkUpdates.remove(this.u);
   }
}
