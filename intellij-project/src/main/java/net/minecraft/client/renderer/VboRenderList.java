package net.minecraft.client.renderer;

import client.minecraft.ShadersRender;
import client.minecraft.VboBuffer;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.src.Config;
import net.minecraft.util.EnumWorldBlockLayer;
import org.lwjgl.opengl.GL11;

public class VboRenderList extends ChunkRenderContainer {
   public double Y;
   public double q;
   public double I;

   public void renderChunkLayer(EnumWorldBlockLayer var1) {
      if (this.initialized) {
         if (!Config.isRenderRegions()) {
            for(RenderChunk var11 : client.util.DecompilerRuntime.<RenderChunk>asIterable(this.renderChunks)) {
               VertexBuffer var12 = var11.getVertexBufferByLayer(var1.ordinal());
               GlStateManager.pushMatrix();
               this.preRenderChunk(var11);
               var11.multModelviewMatrix();
               var12.bindBuffer();
               this.setupArrayPointers();
               var12.drawArrays(7);
               GlStateManager.popMatrix();
            }
         } else {
            int var3 = Integer.MIN_VALUE;
            int var4 = Integer.MIN_VALUE;
            VboBuffer var5 = null;

            for(RenderChunk var7 : client.util.DecompilerRuntime.<RenderChunk>asIterable(this.renderChunks)) {
               VertexBuffer var8 = var7.getVertexBufferByLayer(var1.ordinal());
               VboBuffer var9 = var8.M();
               if (var9 != var5 || var3 != var7.a || var4 != var7.s) {
                  if (var5 != null) {
                     this.k(var3, var4, var5);
                  }

                  var3 = var7.a;
                  var4 = var7.s;
                  var5 = var9;
               }

               var8.drawArrays(7);
            }

            if (var5 != null) {
               this.k(var3, var4, var5);
            }
         }

         OpenGlHelper.glBindBuffer(OpenGlHelper.GL_ARRAY_BUFFER, 0);
         GlStateManager.resetColor();
         this.renderChunks.clear();
      }

   }

   public void setupArrayPointers() {
      if (Config.isShaders()) {
         ShadersRender.setupArrayPointersVbo();
      } else {
         GL11.glVertexPointer(3, 5126, 28, 0L);
         GL11.glColorPointer(4, 5121, 28, 12L);
         GL11.glTexCoordPointer(2, 5126, 28, 16L);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
         GL11.glTexCoordPointer(2, 5122, 28, 24L);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
      }

   }

   public void initialize(double var1, double var3, double var5) {
      this.Y = var1;
      this.q = var3;
      this.I = var5;
      super.initialize(var1, var3, var5);
   }

   public void k(int var1, int var2, VboBuffer var3) {
      GlStateManager.pushMatrix();
      this.I(var1, 0, var2);
      var3.processVboRenderList(this);
      GlStateManager.popMatrix();
   }

   public void I(int var1, int var2, int var3) {
      GlStateManager.translate((float)((double)var1 - this.Y), (float)((double)var2 - this.q), (float)((double)var3 - this.I));
   }
}
