package net.minecraft.client.renderer.chunk;

public class ChunkRenderDispatcher$2 implements Runnable {
   final ChunkCompileTaskGenerator B;
   final ChunkRenderDispatcher K;

   ChunkRenderDispatcher$2(ChunkRenderDispatcher var1, ChunkCompileTaskGenerator var2) {
      this.K = var1;
      this.B = var2;
   }

   public void run() {
      this.K.queueChunkUpdates.remove(this.B);
   }
}
