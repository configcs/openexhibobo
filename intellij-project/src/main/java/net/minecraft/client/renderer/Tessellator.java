package net.minecraft.client.renderer;

import client.minecraft.RenderBitsets;

public class Tessellator {
   public WorldRenderer worldRenderer;
   public WorldVertexBufferUploader vboUploader = new WorldVertexBufferUploader();
   public static final Tessellator instance;

   public static Tessellator getInstance() {
      return instance;
   }

   public Tessellator(int var1) {
      this.worldRenderer = new WorldRenderer(var1);
   }

   public void draw() {
      if (this.worldRenderer.J != null) {
         RenderBitsets.processBitSet(this.worldRenderer.J);
      }

      this.worldRenderer.finishDrawing();
      this.vboUploader.draw(this.worldRenderer);
   }

   public WorldRenderer getWorldRenderer() {
      return this.worldRenderer;
   }

   static {
      long var0 = -7181051401829613568L;
      instance = new Tessellator((int)var0);
   }
}
