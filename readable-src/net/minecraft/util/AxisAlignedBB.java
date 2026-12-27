package net.minecraft.util;

public class AxisAlignedBB {
   public final double minX;
   public final double minY;
   public final double minZ;
   public final double maxX;
   public final double maxY;
   public final double maxZ;

   public AxisAlignedBB(double var1, double var3, double var5, double var7, double var9, double var11) {
      this.minX = Math.min(var1, var7);
      this.minY = Math.min(var3, var9);
      this.minZ = Math.min(var5, var11);
      this.maxX = Math.max(var1, var7);
      this.maxY = Math.max(var3, var9);
      this.maxZ = Math.max(var5, var11);
   }

   public AxisAlignedBB(BlockPos var1, BlockPos var2) {
      this.minX = (double)var1.getX();
      this.minY = (double)var1.getY();
      this.minZ = (double)var1.getZ();
      this.maxX = (double)var2.getX();
      this.maxY = (double)var2.getY();
      this.maxZ = (double)var2.getZ();
   }

   public AxisAlignedBB addCoord(double var1, double var3, double var5) {
      double var8 = this.minX;
      double var10 = this.minY;
      double var12 = this.minZ;
      double var14 = this.maxX;
      double var16 = this.maxY;
      double var18 = this.maxZ;
      if (var1 < (double)0.0F) {
         var8 += var1;
      } else if (var1 > (double)0.0F) {
         var14 += var1;
      }

      if (var3 < (double)0.0F) {
         var10 += var3;
      } else if (var3 > (double)0.0F) {
         var16 += var3;
      }

      if (var5 < (double)0.0F) {
         var12 += var5;
      } else if (var5 > (double)0.0F) {
         var18 += var5;
      }

      return new AxisAlignedBB(var8, var10, var12, var14, var16, var18);
   }

   public AxisAlignedBB p(double var1, double var3, double var5) {
      double var7 = this.minX - var1;
      double var9 = this.minY - var3;
      double var11 = this.minZ - var5;
      double var13 = this.maxX + var1;
      double var15 = this.maxY + var3;
      double var17 = this.maxZ + var5;
      return new AxisAlignedBB(var7, var9, var11, var13, var15, var17);
   }

   public AxisAlignedBB union(AxisAlignedBB var1) {
      double var2 = Math.min(this.minX, var1.minX);
      double var4 = Math.min(this.minY, var1.minY);
      double var6 = Math.min(this.minZ, var1.minZ);
      double var8 = Math.max(this.maxX, var1.maxX);
      double var10 = Math.max(this.maxY, var1.maxY);
      double var12 = Math.max(this.maxZ, var1.maxZ);
      return new AxisAlignedBB(var2, var4, var6, var8, var10, var12);
   }

   public static AxisAlignedBB fromBounds(double var0, double var2, double var4, double var6, double var8, double var10) {
      double var12 = Math.min(var0, var6);
      double var14 = Math.min(var2, var8);
      double var16 = Math.min(var4, var10);
      double var18 = Math.max(var0, var6);
      double var20 = Math.max(var2, var8);
      double var22 = Math.max(var4, var10);
      return new AxisAlignedBB(var12, var14, var16, var18, var20, var22);
   }

   public AxisAlignedBB B(BlockPos var1) {
      return new AxisAlignedBB(this.minX + (double)var1.getX(), this.minY + (double)var1.getY(), this.minZ + (double)var1.getZ(), this.maxX + (double)var1.getX(), this.maxY + (double)var1.getY(), this.maxZ + (double)var1.getZ());
   }

   public AxisAlignedBB offset(double var1, double var3, double var5) {
      return new AxisAlignedBB(this.minX + var1, this.minY + var3, this.minZ + var5, this.maxX + var1, this.maxY + var3, this.maxZ + var5);
   }

   public double u(AxisAlignedBB var1, double var2) {
      if (var1.maxY > this.minY && var1.minY < this.maxY && var1.maxZ > this.minZ && var1.minZ < this.maxZ) {
         if (var2 > (double)0.0F && var1.maxX <= this.minX) {
            double var7 = this.minX - var1.maxX;
            if (var7 < var2) {
               var2 = var7;
            }
         } else if (var2 < (double)0.0F && var1.minX >= this.maxX) {
            double var5 = this.maxX - var1.minX;
            if (var5 > var2) {
               var2 = var5;
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public double X(AxisAlignedBB var1, double var2) {
      if (var1.maxX > this.minX && var1.minX < this.maxX && var1.maxZ > this.minZ && var1.minZ < this.maxZ) {
         if (var2 > (double)0.0F && var1.maxY <= this.minY) {
            double var7 = this.minY - var1.maxY;
            if (var7 < var2) {
               var2 = var7;
            }
         } else if (var2 < (double)0.0F && var1.minY >= this.maxY) {
            double var5 = this.maxY - var1.minY;
            if (var5 > var2) {
               var2 = var5;
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public double p(AxisAlignedBB var1, double var2) {
      if (var1.maxX > this.minX && var1.minX < this.maxX && var1.maxY > this.minY && var1.minY < this.maxY) {
         if (var2 > (double)0.0F && var1.maxZ <= this.minZ) {
            double var7 = this.minZ - var1.maxZ;
            if (var7 < var2) {
               var2 = var7;
            }
         } else if (var2 < (double)0.0F && var1.minZ >= this.maxZ) {
            double var5 = this.maxZ - var1.minZ;
            if (var5 > var2) {
               var2 = var5;
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public boolean intersectsWith(AxisAlignedBB var1) {
      return var1.maxX > this.minX && var1.minX < this.maxX ? (var1.maxY > this.minY && var1.minY < this.maxY ? var1.maxZ > this.minZ && var1.minZ < this.maxZ : false) : false;
   }

   public boolean g(Vec3 var1) {
      return var1.xCoord > this.minX && var1.xCoord < this.maxX ? (var1.yCoord > this.minY && var1.yCoord < this.maxY ? var1.zCoord > this.minZ && var1.zCoord < this.maxZ : false) : false;
   }

   public double getAverageEdgeLength() {
      double var1 = this.maxX - this.minX;
      double var3 = this.maxY - this.minY;
      double var5 = this.maxZ - this.minZ;
      return (var1 + var3 + var5) / (double)3.0F;
   }

   public AxisAlignedBB D(double var1, double var3, double var5) {
      double var7 = this.minX + var1;
      double var9 = this.minY + var3;
      double var11 = this.minZ + var5;
      double var13 = this.maxX - var1;
      double var15 = this.maxY - var3;
      double var17 = this.maxZ - var5;
      return new AxisAlignedBB(var7, var9, var11, var13, var15, var17);
   }

   public MovingObjectPosition calculateIntercept(Vec3 var1, Vec3 var2) {
      Vec3 var3 = var1.j(var2, this.minX);
      Vec3 var4 = var1.j(var2, this.maxX);
      Vec3 var5 = var1.u(var2, this.minY);
      Vec3 var6 = var1.u(var2, this.maxY);
      Vec3 var7 = var1.i(var2, this.minZ);
      Vec3 var8 = var1.i(var2, this.maxZ);
      if (!this.Z(var3)) {
         var3 = null;
      }

      if (!this.Z(var4)) {
         var4 = null;
      }

      if (!this.y(var5)) {
         var5 = null;
      }

      if (!this.y(var6)) {
         var6 = null;
      }

      if (!this.m(var7)) {
         var7 = null;
      }

      if (!this.m(var8)) {
         var8 = null;
      }

      Vec3 var9 = null;
      if (var3 != null) {
         var9 = var3;
      }

      if (var4 != null && (var9 == null || var1.b(var4) < var1.b(var9))) {
         var9 = var4;
      }

      if (var5 != null && (var9 == null || var1.b(var5) < var1.b(var9))) {
         var9 = var5;
      }

      if (var6 != null && (var9 == null || var1.b(var6) < var1.b(var9))) {
         var9 = var6;
      }

      if (var7 != null && (var9 == null || var1.b(var7) < var1.b(var9))) {
         var9 = var7;
      }

      if (var8 != null && (var9 == null || var1.b(var8) < var1.b(var9))) {
         var9 = var8;
      }

      if (var9 == null) {
         return null;
      } else {
         EnumFacing var10 = null;
         if (var9 == var3) {
            var10 = EnumFacing.WEST;
         } else if (var9 == var4) {
            var10 = EnumFacing.EAST;
         } else if (var9 == var5) {
            var10 = EnumFacing.DOWN;
         } else if (var9 == var6) {
            var10 = EnumFacing.UP;
         } else if (var9 == var7) {
            var10 = EnumFacing.NORTH;
         } else {
            var10 = EnumFacing.SOUTH;
         }

         return new MovingObjectPosition(var9, var10);
      }
   }

   public boolean Z(Vec3 var1) {
      return var1 == null ? false : var1.yCoord >= this.minY && var1.yCoord <= this.maxY && var1.zCoord >= this.minZ && var1.zCoord <= this.maxZ;
   }

   public boolean y(Vec3 var1) {
      return var1 == null ? false : var1.xCoord >= this.minX && var1.xCoord <= this.maxX && var1.zCoord >= this.minZ && var1.zCoord <= this.maxZ;
   }

   public boolean m(Vec3 var1) {
      return var1 == null ? false : var1.xCoord >= this.minX && var1.xCoord <= this.maxX && var1.yCoord >= this.minY && var1.yCoord <= this.maxY;
   }

   public String toString() {
      double var1 = this.maxZ;
      double var3 = this.maxY;
      double var5 = this.maxX;
      double var7 = this.minZ;
      double var9 = this.minY;
      double var11 = this.minX;
      return "box[" + var11 + ", " + var9 + ", " + var7 + " -> " + var5 + ", " + var3 + ", " + var1 + "]";
   }

   public boolean hasNaN() {
      return Double.isNaN(this.minX) || Double.isNaN(this.minY) || Double.isNaN(this.minZ) || Double.isNaN(this.maxX) || Double.isNaN(this.maxY) || Double.isNaN(this.maxZ);
   }
}
