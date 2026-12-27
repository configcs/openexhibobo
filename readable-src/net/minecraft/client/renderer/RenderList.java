package net.minecraft.client.renderer;

import java.nio.IntBuffer;
import net.minecraft.client.renderer.chunk.ListedRenderChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.src.Config;
import net.minecraft.util.EnumWorldBlockLayer;
import org.lwjgl.opengl.GL11;

public class RenderList extends ChunkRenderContainer {
   public double q;
   public double l;
   public double k;
   IntBuffer e = GLAllocation.createDirectIntBuffer(16);

   public void renderChunkLayer(EnumWorldBlockLayer var1) {
      if (this.initialized) {
         if (!Config.isRenderRegions()) {
            for(RenderChunk var10 : client.util.DecompilerRuntime.<RenderChunk>asIterable(this.renderChunks)) {
               ListedRenderChunk var11 = (ListedRenderChunk)var10;
               GlStateManager.pushMatrix();
               this.preRenderChunk(var10);
               GL11.glCallList(var11.getDisplayList(var1, var11.getCompiledChunk()));
               GlStateManager.popMatrix();
            }
         } else {
            int var3 = Integer.MIN_VALUE;
            int var4 = Integer.MIN_VALUE;

            for(RenderChunk var6 : client.util.DecompilerRuntime.<RenderChunk>asIterable(this.renderChunks)) {
               ListedRenderChunk var7 = (ListedRenderChunk)var6;
               if (var3 != var6.a || var4 != var6.s) {
                  if (this.e.position() > 0) {
                     this.N(var3, var4, this.e);
                  }

                  var3 = var6.a;
                  var4 = var6.s;
               }

               if (this.e.position() >= this.e.capacity()) {
                  IntBuffer var8 = GLAllocation.createDirectIntBuffer(this.e.capacity() * 2);
                  this.e.flip();
                  var8.put(this.e);
                  this.e = var8;
               }

               this.e.put(var7.getDisplayList(var1, var7.getCompiledChunk()));
            }

            if (this.e.position() > 0) {
               this.N(var3, var4, this.e);
            }
         }

         if (Config.isTextureFilteringEnhanced()) {
            GlStateManager.rebindTexture();
         }

         GlStateManager.resetColor();
         this.renderChunks.clear();
      }

   }

   public void initialize(double var1, double var3, double var5) {
      this.q = var1;
      this.l = var3;
      this.k = var5;
      super.initialize(var1, var3, var5);
   }

   public void N(int var1, int var2, IntBuffer var3) {
      GlStateManager.pushMatrix();
      this.S(var1, 0, var2);
      var3.flip();
      GlStateManager.callLists(var3);
      var3.clear();
      GlStateManager.popMatrix();
   }

   public void S(int var1, int var2, int var3) {
      GlStateManager.translate((float)((double)var1 - this.q), (float)((double)var2 - this.l), (float)((double)var3 - this.k));
   }
}
