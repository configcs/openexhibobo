package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;
import net.minecraft.crash.CrashReport;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumWorldBlockLayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkRenderWorker implements Runnable {
   public static final Logger LOGGER = LogManager.getLogger();
   public final ChunkRenderDispatcher chunkRenderDispatcher;
   public final RegionRenderCacheBuilder regionRenderCacheBuilder;

   public ChunkRenderWorker(ChunkRenderDispatcher var1) {
      this(var1, (RegionRenderCacheBuilder)null);
   }

   public ChunkRenderWorker(ChunkRenderDispatcher var1, RegionRenderCacheBuilder var2) {
      this.chunkRenderDispatcher = var1;
      this.regionRenderCacheBuilder = var2;
   }

   public void run() {
      while(true) {
         try {
            this.processTask(this.chunkRenderDispatcher.R());
         } catch (InterruptedException var3) {
            LOGGER.debug("Stopping due to interrupt");
            return;
         } catch (Throwable var4) {
            CrashReport var2 = CrashReport.makeCrashReport(var4, "Batching chunks");
            Minecraft.getMinecraft().crashed(Minecraft.getMinecraft().addGraphicsAndWorldToCrashReport(var2));
            return;
         }
      }
   }

   public void processTask(ChunkCompileTaskGenerator var1) throws InterruptedException {
      var1.getLock().lock();

      try {
         if (var1.getStatus() != ChunkCompileTaskGenerator$Status.PENDING) {
            if (!var1.isFinished()) {
               LOGGER.warn("Chunk render task was " + String.valueOf(var1.getStatus()) + " when I expected it to be pending; ignoring task");
            }

            return;
         }

         var1.setStatus(ChunkCompileTaskGenerator$Status.COMPILING);
      } finally {
         var1.getLock().unlock();
      }

      Entity var3 = Minecraft.getMinecraft().getRenderViewEntity();
      if (var3 == null) {
         var1.finish();
      }

      var1.setRegionRenderCacheBuilder(this.getRegionRenderCacheBuilder());
      float var4 = (float)var3.posX;
      float var5 = (float)var3.posY + var3.getEyeHeight();
      float var6 = (float)var3.posZ;
      ChunkCompileTaskGenerator$Type var7 = var1.getType();
      if (var7 == ChunkCompileTaskGenerator$Type.REBUILD_CHUNK) {
         var1.getRenderChunk().rebuildChunk(var4, var5, var6, var1);
      }

      if (var7 == ChunkCompileTaskGenerator$Type.RESORT_TRANSPARENCY) {
         var1.getRenderChunk().resortTransparency(var4, var5, var6, var1);
      }

      var1.getLock().lock();

      try {
         if (var1.getStatus() != ChunkCompileTaskGenerator$Status.COMPILING) {
            if (!var1.isFinished()) {
               LOGGER.warn("Chunk render task was " + String.valueOf(var1.getStatus()) + " when I expected it to be compiling; aborting task");
            }

            this.freeRenderBuilder(var1);
            return;
         }

         var1.setStatus(ChunkCompileTaskGenerator$Status.UPLOADING);
      } finally {
         var1.getLock().unlock();
      }

      CompiledChunk var8 = var1.getCompiledChunk();
      ArrayList var9 = Lists.newArrayList();
      if (var7 == ChunkCompileTaskGenerator$Type.REBUILD_CHUNK) {
         EnumWorldBlockLayer[] var10 = EnumWorldBlockLayer.values();
         int var11 = var10.length;
         int var12 = 0;
         if (var12 < var11) {
            EnumWorldBlockLayer var13 = var10[var12];
            if (var8.isLayerStarted(var13)) {
               var9.add(this.chunkRenderDispatcher.uploadChunk(var13, var1.getRegionRenderCacheBuilder().getWorldRendererByLayer(var13), var1.getRenderChunk(), var8));
            }

            ++var12;
         }
      }

      if (var7 == ChunkCompileTaskGenerator$Type.RESORT_TRANSPARENCY) {
         var9.add(this.chunkRenderDispatcher.uploadChunk(EnumWorldBlockLayer.TRANSLUCENT, var1.getRegionRenderCacheBuilder().getWorldRendererByLayer(EnumWorldBlockLayer.TRANSLUCENT), var1.getRenderChunk(), var8));
      }

      ListenableFuture var20 = Futures.allAsList(var9);
      var1.addFinishRunnable(new ChunkRenderWorker$1(this, var20));
      Futures.addCallback(var20, new ChunkRenderWorker$2(this, var1, var8));
   }

   public RegionRenderCacheBuilder getRegionRenderCacheBuilder() throws InterruptedException {
      return this.regionRenderCacheBuilder != null ? this.regionRenderCacheBuilder : this.chunkRenderDispatcher.allocateRenderBuilder();
   }

   public void freeRenderBuilder(ChunkCompileTaskGenerator var1) {
      if (this.regionRenderCacheBuilder == null) {
         this.chunkRenderDispatcher.freeRenderBuilder(var1.getRegionRenderCacheBuilder());
      }

   }
}
