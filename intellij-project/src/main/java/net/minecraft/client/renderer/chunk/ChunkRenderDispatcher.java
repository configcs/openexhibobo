package net.minecraft.client.renderer.chunk;

import client.module.misc.Performance;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;
import net.minecraft.client.renderer.VertexBufferUploader;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.WorldVertexBufferUploader;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class ChunkRenderDispatcher {
   public static final Logger logger = LogManager.getLogger();
   public static final ThreadFactory threadFactory = (new ThreadFactoryBuilder()).setNameFormat("Chunk Batcher %d").setDaemon(true).build();
   public final List k;
   public final BlockingQueue queueChunkUpdates;
   public final BlockingQueue queueFreeRenderBuilders;
   public final WorldVertexBufferUploader worldVertexUploader;
   public final VertexBufferUploader vertexUploader;
   public final Queue queueChunkUploads;
   public final ChunkRenderWorker renderWorker;
   public final int J;
   public List X;
   public static final long b = -7985753515167318016L;

   public ChunkRenderDispatcher() {
      this(-1);
   }

   public ChunkRenderDispatcher(int var1) {
      this.k = Lists.newArrayList();
      this.queueChunkUpdates = Queues.newArrayBlockingQueue(100);
      this.worldVertexUploader = new WorldVertexBufferUploader();
      this.vertexUploader = new VertexBufferUploader();
      this.queueChunkUploads = Queues.newArrayDeque();
      this.X = new ArrayList();
      int var3 = Math.max(1, (int)((double)Runtime.getRuntime().maxMemory() * 0.3) / (int)b);
      int var4 = Math.max(1, MathHelper.clamp_int(Runtime.getRuntime().availableProcessors() - 2, 1, var3 / 5));
      this.J = var1 < 0 ? MathHelper.clamp_int(var4 * 8, 1, var3) : var1;
      int var5 = 0;
      if (var5 < var4) {
         ChunkRenderWorker var6 = new ChunkRenderWorker(this);
         Thread var7 = threadFactory.newThread(var6);
         var7.start();
         this.k.add(var6);
         ++var5;
      }

      this.queueFreeRenderBuilders = Queues.newArrayBlockingQueue(this.J);
      var5 = 0;
      if (var5 < this.J) {
         this.queueFreeRenderBuilders.add(new RegionRenderCacheBuilder());
         ++var5;
      }

      this.renderWorker = new ChunkRenderWorker(this, new RegionRenderCacheBuilder());
   }

   public String getDebugInfo() {
      return String.format("pC: %03d, pU: %1d, aB: %1d", this.queueChunkUpdates.size(), this.queueChunkUploads.size(), this.queueFreeRenderBuilders.size());
   }

   public boolean runChunkUploads(long var1) {
      boolean var4 = false;
      boolean var5 = false;
      ListenableFutureTask var6 = null;
      synchronized(this.queueChunkUploads) {
         var6 = (ListenableFutureTask)this.queueChunkUploads.poll();
      }

      if (var6 != null) {
         var6.run();
         var5 = true;
         var4 = true;
      }

      if (var1 != 0L) {
         if (!var5) {
         }

         long var7 = var1 - System.nanoTime();
         if (var7 < 0L) {
         }
      }

      return var4;
   }

   public boolean updateChunkLater(RenderChunk var1) {
      var1.getLockCompileTask().lock();

      boolean var2;
      try {
         ChunkCompileTaskGenerator var3 = var1.makeCompileTaskChunk();
         var3.addFinishRunnable(new ChunkRenderDispatcher$1(this, var3));
         boolean var4 = this.queueChunkUpdates.offer(var3);
         if (!var4) {
            var3.finish();
         }

         var2 = var4;
      } finally {
         var1.getLockCompileTask().unlock();
      }

      return var2;
   }

   public boolean updateChunkNow(RenderChunk var1) {
      var1.getLockCompileTask().lock();

      boolean var2;
      try {
         ChunkCompileTaskGenerator var3 = var1.makeCompileTaskChunk();

         try {
            this.renderWorker.processTask(var3);
         } catch (InterruptedException var8) {
         }

         var2 = true;
      } finally {
         var1.getLockCompileTask().unlock();
      }

      return var2;
   }

   public void stopChunkUpdates() {
      this.clearChunkUpdates();

      while(this.runChunkUploads(0L)) {
      }

      ArrayList var2 = Lists.newArrayList();

      while(var2.size() != this.J) {
         try {
            var2.add(this.allocateRenderBuilder());
         } catch (InterruptedException var4) {
         }
      }

      this.queueFreeRenderBuilders.addAll(var2);
   }

   public void freeRenderBuilder(RegionRenderCacheBuilder var1) {
      this.queueFreeRenderBuilders.add(var1);
   }

   public RegionRenderCacheBuilder allocateRenderBuilder() throws InterruptedException {
      return (RegionRenderCacheBuilder)this.queueFreeRenderBuilders.take();
   }

   public ChunkCompileTaskGenerator R() throws InterruptedException {
      while(Performance.enabled && (Boolean)Performance.chunklimit.getValue() && RenderChunk.renderChunksUpdated >= ((Number)Performance.chunklimitmax.getValue()).intValue()) {
         Thread.sleep(50L);
      }

      return (ChunkCompileTaskGenerator)this.queueChunkUpdates.take();
   }

   public boolean updateTransparencyLater(RenderChunk var1) {
      var1.getLockCompileTask().lock();

      boolean var5;
      try {
         ChunkCompileTaskGenerator var3 = var1.makeCompileTaskTransparency();
         if (var3 == null) {
            boolean var9 = true;
            boolean var2 = var9;
            return var2;
         }

         var3.addFinishRunnable(new ChunkRenderDispatcher$2(this, var3));
         boolean var4 = this.queueChunkUpdates.offer(var3);
         var5 = var4;
      } finally {
         var1.getLockCompileTask().unlock();
      }

      return var5;
   }

   public ListenableFuture uploadChunk(EnumWorldBlockLayer var1, WorldRenderer var2, RenderChunk var3, CompiledChunk var4) {
      if (Minecraft.getMinecraft().isCallingFromMinecraftThread()) {
         if (OpenGlHelper.useVbo()) {
            this.uploadVertexBuffer(var2, var3.getVertexBufferByLayer(var1.ordinal()));
         } else {
            this.uploadDisplayList(var2, ((ListedRenderChunk)var3).getDisplayList(var1, var4), var3);
         }

         var2.setTranslation((double)0.0F, (double)0.0F, (double)0.0F);
         return Futures.immediateFuture((Object)null);
      } else {
         ListenableFutureTask var6 = ListenableFutureTask.create(new ChunkRenderDispatcher$3(this, var1, var2, var3, var4), (Object)null);
         synchronized(this.queueChunkUploads) {
            this.queueChunkUploads.add(var6);
            return var6;
         }
      }
   }

   public void uploadDisplayList(WorldRenderer var1, int var2, RenderChunk var3) {
      GL11.glNewList(var2, 4864);
      GlStateManager.pushMatrix();
      var3.multModelviewMatrix();
      this.worldVertexUploader.draw(var1);
      GlStateManager.popMatrix();
      GL11.glEndList();
   }

   public void uploadVertexBuffer(WorldRenderer var1, VertexBuffer var2) {
      this.vertexUploader.setVertexBuffer(var2);
      this.vertexUploader.draw(var1);
   }

   public void clearChunkUpdates() {
      while(!this.queueChunkUpdates.isEmpty()) {
         ChunkCompileTaskGenerator var2 = (ChunkCompileTaskGenerator)this.queueChunkUpdates.poll();
         if (var2 != null) {
            var2.finish();
         }
      }

   }

   public boolean U() {
      return this.queueChunkUpdates.isEmpty() && this.queueChunkUploads.isEmpty();
   }

   public void X() {
      while(this.X.size() != this.J) {
         try {
            this.runChunkUploads(Long.MAX_VALUE);
            RegionRenderCacheBuilder var2 = (RegionRenderCacheBuilder)this.queueFreeRenderBuilders.poll(100L, TimeUnit.MILLISECONDS);
            if (var2 != null) {
               this.X.add(var2);
            }
         } catch (InterruptedException var3) {
         }
      }

   }

   public void p() {
      this.queueFreeRenderBuilders.addAll(this.X);
      this.X.clear();
   }
}
