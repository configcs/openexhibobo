package net.minecraft.client.renderer.chunk;

import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.util.EnumWorldBlockLayer;

public class ChunkRenderDispatcher$3 implements Runnable {
   final EnumWorldBlockLayer b;
   final WorldRenderer g;
   final RenderChunk D;
   final CompiledChunk H;
   final ChunkRenderDispatcher B;

   ChunkRenderDispatcher$3(ChunkRenderDispatcher var1, EnumWorldBlockLayer var2, WorldRenderer var3, RenderChunk var4, CompiledChunk var5) {
      this.B = var1;
      this.b = var2;
      this.g = var3;
      this.D = var4;
      this.H = var5;
   }

   public void run() {
      this.B.uploadChunk(this.b, this.g, this.D, this.H);
   }
}
