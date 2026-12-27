package net.minecraft.client.renderer.block.model;

public class ItemModelGenerator$Span {
   public final ItemModelGenerator$SpanFacing spanFacing;
   public int c;
   public int s;
   public final int U;

   public ItemModelGenerator$Span(ItemModelGenerator$SpanFacing var1, int var2, int var3) {
      this.spanFacing = var1;
      this.c = var2;
      this.s = var2;
      this.U = var3;
   }

   public void j(int var1) {
      if (var1 < this.c) {
         this.c = var1;
      } else if (var1 > this.s) {
         this.s = var1;
      }

   }

   public ItemModelGenerator$SpanFacing r() {
      return this.spanFacing;
   }

   public int a() {
      return this.c;
   }

   public int w() {
      return this.s;
   }

   public int C() {
      return this.U;
   }
}
