package net.minecraft.client.entity;

public record PlayerInputFlags(boolean g, boolean c, boolean i, boolean r, boolean t, boolean v, boolean p) {
   public byte C() {
      byte var1 = 0;
      if (this.g) {
         var1 = (byte)(var1 | 1);
      }

      if (this.c) {
         var1 = (byte)(var1 | 2);
      }

      if (this.i) {
         var1 = (byte)(var1 | 4);
      }

      if (this.r) {
         var1 = (byte)(var1 | 8);
      }

      if (this.t) {
         var1 = (byte)(var1 | 16);
      }

      if (this.v) {
         var1 = (byte)(var1 | 32);
      }

      if (this.p) {
         var1 = (byte)(var1 | 64);
      }

      return var1;
   }

   public boolean G() {
      return this.g;
   }

   public boolean I() {
      return this.i;
   }

   public boolean R() {
      return this.r;
   }

   public boolean T() {
      return this.t;
   }

   public boolean V() {
      return this.v;
   }
}
