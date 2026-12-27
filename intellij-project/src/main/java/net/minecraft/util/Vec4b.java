package net.minecraft.util;

public class Vec4b {
   public byte b;
   public byte i;
   public byte a;
   public byte I;

   public Vec4b(byte var1, byte var2, byte var3, byte var4) {
      this.b = var1;
      this.i = var2;
      this.a = var3;
      this.I = var4;
   }

   public Vec4b(Vec4b var1) {
      this.b = var1.b;
      this.i = var1.i;
      this.a = var1.a;
      this.I = var1.I;
   }

   public byte B() {
      return this.b;
   }

   public byte f() {
      return this.i;
   }

   public byte U() {
      return this.a;
   }

   public byte b() {
      return this.I;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof Vec4b)) {
         return false;
      } else {
         Vec4b var2 = (Vec4b)var1;
         return this.b != var2.b ? false : (this.I != var2.I ? false : (this.i != var2.i ? false : this.a == var2.a));
      }
   }

   public int hashCode() {
      int var1 = this.b;
      var1 = 31 * var1 + this.i;
      var1 = 31 * var1 + this.a;
      var1 = 31 * var1 + this.I;
      return var1;
   }
}
