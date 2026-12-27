package net.minecraft.client.renderer.chunk;

import com.google.common.util.concurrent.FutureCallback;
import java.util.List;
import java.util.concurrent.CancellationException;
import net.minecraft.client.Minecraft;
import net.minecraft.crash.CrashReport;

public class ChunkRenderWorker$2 implements FutureCallback {
   final ChunkCompileTaskGenerator x;
   final CompiledChunk l;
   final ChunkRenderWorker I;

   ChunkRenderWorker$2(ChunkRenderWorker var1, ChunkCompileTaskGenerator var2, CompiledChunk var3) {
      this.I = var1;
      this.x = var2;
      this.l = var3;
   }

   public void onSuccess(List var1) {
      this.I.freeRenderBuilder(this.x);
      this.x.getLock().lock();

      label91: {
         Throwable var10000;
         label90: {
            label89: {
               try {
                  if (this.x.getStatus() != ChunkCompileTaskGenerator$Status.UPLOADING) {
                     break label89;
                  }

                  this.x.setStatus(ChunkCompileTaskGenerator$Status.DONE);
               } catch (Throwable var9) {
                  var10000 = var9;
                  boolean var10001 = false;
                  break label90;
               }

               this.x.getLock().unlock();
            }

            label83:
            try {
               if (!this.x.isFinished()) {
                  ChunkRenderWorker.LOGGER.warn("Chunk render task was " + String.valueOf(this.x.getStatus()) + " when I expected it to be uploading; aborting task");
               }
               break label91;
            } catch (Throwable var8) {
               var10000 = var8;
               boolean var10 = false;
               break label83;
            }
         }

         Throwable var3 = var10000;
         this.x.getLock().unlock();
         throw client.util.DecompilerRuntime.sneakyThrow(var3);
      }

      this.x.getLock().unlock();
   }

   public void onFailure(Throwable var1) {
      this.I.freeRenderBuilder(this.x);
      if (!(var1 instanceof CancellationException) && !(var1 instanceof InterruptedException)) {
         Minecraft.getMinecraft().crashed(CrashReport.makeCrashReport(var1, "Rendering chunk"));
      }

   }

   public void onSuccess(Object var1) {
      this.onSuccess((List)var1);
   }
}
