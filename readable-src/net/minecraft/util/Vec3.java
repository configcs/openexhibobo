package net.minecraft.util;

public class Vec3 {
   public final double xCoord;
   public final double yCoord;
   public final double zCoord;

   public double k() {
      return this.xCoord;
   }

   public double u() {
      return this.yCoord;
   }

   public double j() {
      return this.zCoord;
   }

   public Vec3(double var1, double var3, double var5) {
      if (var1 == (double)-0.0F) {
         var1 = (double)0.0F;
      }

      if (var3 == (double)-0.0F) {
         var3 = (double)0.0F;
      }

      if (var5 == (double)-0.0F) {
         var5 = (double)0.0F;
      }

      this.xCoord = var1;
      this.yCoord = var3;
      this.zCoord = var5;
   }

   public double t() {
      return this.xCoord * this.xCoord + this.zCoord * this.zCoord;
   }

   public Vec3 O(double var1, double var3, double var5) {
      return new Vec3(this.xCoord * var1, this.yCoord * var3, this.zCoord * var5);
   }

   public Vec3(Vec3i var1) {
      this((double)var1.getX(), (double)var1.getY(), (double)var1.getZ());
   }

   public Vec3 subtractReverse(Vec3 var1) {
      return new Vec3(var1.xCoord - this.xCoord, var1.yCoord - this.yCoord, var1.zCoord - this.zCoord);
   }

   public Vec3 normalize() {
      double var1 = (double)MathHelper.sqrt_double(this.xCoord * this.xCoord + this.yCoord * this.yCoord + this.zCoord * this.zCoord);
      return var1 < 1.0E-4 ? new Vec3((double)0.0F, (double)0.0F, (double)0.0F) : new Vec3(this.xCoord / var1, this.yCoord / var1, this.zCoord / var1);
   }

   public double dotProduct(Vec3 var1) {
      return this.xCoord * var1.xCoord + this.yCoord * var1.yCoord + this.zCoord * var1.zCoord;
   }

   public Vec3 crossProduct(Vec3 var1) {
      return new Vec3(this.yCoord * var1.zCoord - this.zCoord * var1.yCoord, this.zCoord * var1.xCoord - this.xCoord * var1.zCoord, this.xCoord * var1.yCoord - this.yCoord * var1.xCoord);
   }

   public Vec3 subtract(Vec3 var1) {
      return this.subtract(var1.xCoord, var1.yCoord, var1.zCoord);
   }

   public Vec3 subtract(double var1, double var3, double var5) {
      return this.addVector(-var1, -var3, -var5);
   }

   public Vec3 add(Vec3 var1) {
      return this.addVector(var1.xCoord, var1.yCoord, var1.zCoord);
   }

   public Vec3 addVector(double var1, double var3, double var5) {
      return new Vec3(this.xCoord + var1, this.yCoord + var3, this.zCoord + var5);
   }

   public double distanceTo(Vec3 var1) {
      double var2 = var1.xCoord - this.xCoord;
      double var4 = var1.yCoord - this.yCoord;
      double var6 = var1.zCoord - this.zCoord;
      return (double)MathHelper.sqrt_double(var2 * var2 + var4 * var4 + var6 * var6);
   }

   public double b(Vec3 var1) {
      double var2 = var1.xCoord - this.xCoord;
      double var4 = var1.yCoord - this.yCoord;
      double var6 = var1.zCoord - this.zCoord;
      return var2 * var2 + var4 * var4 + var6 * var6;
   }

   public double lengthVector() {
      return (double)MathHelper.sqrt_double(this.xCoord * this.xCoord + this.yCoord * this.yCoord + this.zCoord * this.zCoord);
   }

   public Vec3 j(Vec3 var1, double var2) {
      double var4 = var1.xCoord - this.xCoord;
      double var6 = var1.yCoord - this.yCoord;
      double var8 = var1.zCoord - this.zCoord;
      if (var4 * var4 < (double)1.0E-7F) {
         return null;
      } else {
         double var10 = (var2 - this.xCoord) / var4;
         return var10 >= (double)0.0F && var10 <= (double)1.0F ? new Vec3(this.xCoord + var4 * var10, this.yCoord + var6 * var10, this.zCoord + var8 * var10) : null;
      }
   }

   public Vec3 u(Vec3 var1, double var2) {
      double var4 = var1.xCoord - this.xCoord;
      double var6 = var1.yCoord - this.yCoord;
      double var8 = var1.zCoord - this.zCoord;
      if (var6 * var6 < (double)1.0E-7F) {
         return null;
      } else {
         double var10 = (var2 - this.yCoord) / var6;
         return var10 >= (double)0.0F && var10 <= (double)1.0F ? new Vec3(this.xCoord + var4 * var10, this.yCoord + var6 * var10, this.zCoord + var8 * var10) : null;
      }
   }

   public Vec3 i(Vec3 var1, double var2) {
      double var4 = var1.xCoord - this.xCoord;
      double var6 = var1.yCoord - this.yCoord;
      double var8 = var1.zCoord - this.zCoord;
      if (var8 * var8 < (double)1.0E-7F) {
         return null;
      } else {
         double var10 = (var2 - this.zCoord) / var8;
         return var10 >= (double)0.0F && var10 <= (double)1.0F ? new Vec3(this.xCoord + var4 * var10, this.yCoord + var6 * var10, this.zCoord + var8 * var10) : null;
      }
   }

   public String toString() {
      double var1 = this.zCoord;
      double var3 = this.yCoord;
      double var5 = this.xCoord;
      return "(" + var5 + ", " + var3 + ", " + var1 + ")";
   }

   public Vec3 d(float var1) {
      float var2 = MathHelper.cos(var1);
      float var3 = MathHelper.sin(var1);
      double var4 = this.xCoord;
      double var6 = this.yCoord * (double)var2 + this.zCoord * (double)var3;
      double var8 = this.zCoord * (double)var2 - this.yCoord * (double)var3;
      return new Vec3(var4, var6, var8);
   }

   public Vec3 W(float var1) {
      float var2 = MathHelper.cos(var1);
      float var3 = MathHelper.sin(var1);
      double var4 = this.xCoord * (double)var2 + this.zCoord * (double)var3;
      double var6 = this.yCoord;
      double var8 = this.zCoord * (double)var2 - this.xCoord * (double)var3;
      return new Vec3(var4, var6, var8);
   }
}
