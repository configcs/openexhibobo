package net.minecraft.client.renderer;

import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.EnumFacing;

public class RenderGlobal$ContainerLocalRenderInformation {
   final RenderChunk renderChunk;
   EnumFacing facing;
   int counter;

   public RenderGlobal$ContainerLocalRenderInformation(RenderChunk var1, EnumFacing var2, int var3) {
      this.renderChunk = var1;
      this.facing = var2;
      this.counter = var3;
   }

   public void S(byte var1, EnumFacing var2) {
      this.counter = this.counter | var1 | 1 << var2.ordinal();
   }

   public boolean H(EnumFacing var1) {
      return (this.counter & 1 << var1.ordinal()) > 0;
   }

   public void p(EnumFacing var1, int var2) {
      this.facing = var1;
      this.counter = var2;
   }
}
