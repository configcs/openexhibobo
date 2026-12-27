package net.minecraft.util;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;

public enum EnumFacing implements IStringSerializable {
   DOWN(0, 1, -1, "down", EnumFacing$AxisDirection.NEGATIVE, EnumFacing$Axis.Y, new Vec3i(0, -1, 0)),
   UP(1, 0, -1, "up", EnumFacing$AxisDirection.POSITIVE, EnumFacing$Axis.Y, new Vec3i(0, 1, 0)),
   NORTH(2, 3, 2, "north", EnumFacing$AxisDirection.NEGATIVE, EnumFacing$Axis.Z, new Vec3i(0, 0, -1)),
   SOUTH(3, 2, 0, "south", EnumFacing$AxisDirection.POSITIVE, EnumFacing$Axis.Z, new Vec3i(0, 0, 1)),
   WEST(4, 5, 1, "west", EnumFacing$AxisDirection.NEGATIVE, EnumFacing$Axis.X, new Vec3i(-1, 0, 0)),
   EAST(5, 4, 3, "east", EnumFacing$AxisDirection.POSITIVE, EnumFacing$Axis.X, new Vec3i(1, 0, 0));

   public final int index;
   public final int opposite;
   public final int horizontalIndex;
   public final String name;
   public final EnumFacing$Axis axis;
   public final EnumFacing$AxisDirection axisDirection;
   public final Vec3i directionVec;
   public static final EnumFacing[] VALUES = new EnumFacing[6];
   public static final EnumFacing[] HORIZONTALS = new EnumFacing[4];
   public static final Map NAME_LOOKUP = Maps.newHashMap();
   public static final EnumFacing[] v = w();

   EnumFacing(int arg2, int arg3, int arg4, String arg5, EnumFacing$AxisDirection arg6, EnumFacing$Axis arg7, Vec3i arg8) {
      this.index = arg2;
      this.horizontalIndex = arg4;
      this.opposite = arg3;
      this.name = arg5;
      this.axis = arg7;
      this.axisDirection = arg6;
      this.directionVec = arg8;
   }

   public int getIndex() {
      return this.index;
   }

   public int getHorizontalIndex() {
      return this.horizontalIndex;
   }

   public EnumFacing$AxisDirection getAxisDirection() {
      return this.axisDirection;
   }

   public EnumFacing getOpposite() {
      return VALUES[this.opposite];
   }

   public EnumFacing rotateAround(EnumFacing$Axis var1) {
      switch (var1) {
         case X:
            if (this != WEST && this != EAST) {
               return this.rotateX();
            }

            return this;
         case Y:
            if (this != UP && this != DOWN) {
               return this.rotateY();
            }

            return this;
         case Z:
            if (this != NORTH && this != SOUTH) {
               return this.rotateZ();
            }

            return this;
         default:
            throw new IllegalStateException("Unable to get CW facing for axis " + var1);
      }
   }

   public EnumFacing rotateY() {
      switch (this) {
         case NORTH:
            return EAST;
         case SOUTH:
            return WEST;
         case WEST:
            return NORTH;
         case EAST:
            return SOUTH;
         default:
            throw new IllegalStateException("Unable to get Y-rotated facing of " + this);
      }
   }

   public EnumFacing rotateX() {
      switch (this) {
         case DOWN:
            return SOUTH;
         case UP:
            return NORTH;
         case NORTH:
            return DOWN;
         case SOUTH:
            return UP;
         case WEST:
         case EAST:
         default:
            throw new IllegalStateException("Unable to get X-rotated facing of " + this);
      }
   }

   public EnumFacing rotateZ() {
      switch (this) {
         case DOWN:
            return WEST;
         case UP:
            return EAST;
         case NORTH:
         case SOUTH:
         default:
            throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
         case WEST:
            return UP;
         case EAST:
            return DOWN;
      }
   }

   public EnumFacing rotateYCCW() {
      switch (this) {
         case NORTH:
            return WEST;
         case SOUTH:
            return EAST;
         case WEST:
            return SOUTH;
         case EAST:
            return NORTH;
         default:
            throw new IllegalStateException("Unable to get CCW facing of " + this);
      }
   }

   public int G() {
      return this.axis == EnumFacing$Axis.X ? this.axisDirection.getOffset() : 0;
   }

   public int W() {
      return this.axis == EnumFacing$Axis.Y ? this.axisDirection.getOffset() : 0;
   }

   public int m() {
      return this.axis == EnumFacing$Axis.Z ? this.axisDirection.getOffset() : 0;
   }

   public String W2() {
      return this.name;
   }

   public EnumFacing$Axis getAxis() {
      return this.axis;
   }

   public static EnumFacing byName(String var0) {
      return var0 == null ? null : (EnumFacing)NAME_LOOKUP.get(var0.toLowerCase());
   }

   public static EnumFacing a(int var0) {
      return VALUES[MathHelper.abs_int(var0 % VALUES.length)];
   }

   public static EnumFacing getHorizontal(int var0) {
      return HORIZONTALS[MathHelper.abs_int(var0 % HORIZONTALS.length)];
   }

   public static EnumFacing fromAngle(double var0) {
      return getHorizontal(MathHelper.floorDouble(var0 / 90.0 + 0.5) & 3);
   }

   public static EnumFacing random(Random var0) {
      return values()[var0.nextInt(values().length)];
   }

   public static EnumFacing getFacingFromVector(float var0, float var1, float var2) {
      EnumFacing var4 = NORTH;
      float var5 = Float.MIN_VALUE;

      for (EnumFacing var9 : values()) {
         float var10 = var0 * var9.directionVec.getX() + var1 * var9.directionVec.getY() + var2 * var9.directionVec.getZ();
         if (var10 > var5) {
            var5 = var10;
            var4 = var9;
         }
      }

      return var4;
   }

   @Override
   public String toString() {
      return this.name;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public static EnumFacing getFacingFromAxis(EnumFacing$AxisDirection var0, EnumFacing$Axis var1) {
      for (EnumFacing var6 : values()) {
         if (var6.getAxisDirection() == var0 && var6.getAxis() == var1) {
            return var6;
         }
      }

      throw new IllegalArgumentException("No such direction: " + var0 + " " + var1);
   }

   public Vec3i getDirectionVec() {
      return this.directionVec;
   }

   public static EnumFacing[] w() {
      return new EnumFacing[]{DOWN, UP, NORTH, SOUTH, WEST, EAST};
   }

   static {
      for (EnumFacing var9 : values()) {
         VALUES[var9.index] = var9;
         if (var9.getAxis().h()) {
            HORIZONTALS[var9.horizontalIndex] = var9;
         }

         NAME_LOOKUP.put(var9.W2().toLowerCase(), var9);
      }
   }
}
