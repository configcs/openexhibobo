package net.minecraft.util;

import com.google.common.base.Objects;

public class Vec3i implements Comparable {
   public static final Vec3i NULL_VECTOR = new Vec3i(0, 0, 0);
   public final int x;
   public final int y;
   public final int z;

   public Vec3i(int var1, int var2, int var3) {
      this.x = var1;
      this.y = var2;
      this.z = var3;
   }

   public Vec3i(double var1, double var3, double var5) {
      this(MathHelper.floorDouble(var1), MathHelper.floorDouble(var3), MathHelper.floorDouble(var5));
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof Vec3i)) {
         return false;
      } else {
         Vec3i var2 = (Vec3i)var1;
         return this.getX() != var2.getX() ? false : (this.getY() != var2.getY() ? false : this.getZ() == var2.getZ());
      }
   }

   public int hashCode() {
      return (this.getY() + this.getZ() * 31) * 31 + this.getX();
   }

   public int compareTo(Vec3i var1) {
      return this.getY() == var1.getY() ? (this.getZ() == var1.getZ() ? this.getX() - var1.getX() : this.getZ() - var1.getZ()) : this.getY() - var1.getY();
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public Vec3i crossProduct(Vec3i var1) {
      return new Vec3i(this.getY() * var1.getZ() - this.getZ() * var1.getY(), this.getZ() * var1.getX() - this.getX() * var1.getZ(), this.getX() * var1.getY() - this.getY() * var1.getX());
   }

   public double X(double var1, double var3, double var5) {
      double var7 = (double)this.getX() - var1;
      double var9 = (double)this.getY() - var3;
      double var11 = (double)this.getZ() - var5;
      return var7 * var7 + var9 * var9 + var11 * var11;
   }

   public double distanceSqToCenter(double var1, double var3, double var5) {
      double var7 = (double)this.getX() + (double)0.5F - var1;
      double var9 = (double)this.getY() + (double)0.5F - var3;
      double var11 = (double)this.getZ() + (double)0.5F - var5;
      return var7 * var7 + var9 * var9 + var11 * var11;
   }

   public double distanceSq(Vec3i var1) {
      return this.X((double)var1.getX(), (double)var1.getY(), (double)var1.getZ());
   }

   public String toString() {
      return Objects.toStringHelper(this).add("x", this.getX()).add("y", this.getY()).add("z", this.getZ()).toString();
   }

   public int compareTo(Object var1) {
      return this.compareTo((Vec3i)var1);
   }
}
