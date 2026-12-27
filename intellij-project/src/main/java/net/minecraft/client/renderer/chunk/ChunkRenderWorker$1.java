package net.minecraft.client.renderer.chunk;

import com.google.common.util.concurrent.ListenableFuture;

public class ChunkRenderWorker$1 implements Runnable {
   final ListenableFuture j;

   ChunkRenderWorker$1(ChunkRenderWorker var1, ListenableFuture var2) {
      this.j = var2;
   }

   public void run() {
      this.j.cancel(false);
   }
}
