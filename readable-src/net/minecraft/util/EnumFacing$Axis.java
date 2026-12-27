package net.minecraft.util;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import java.util.Map;

public enum EnumFacing$Axis implements Predicate, IStringSerializable {
   X("x", EnumFacing$Plane.HORIZONTAL),
   Y("y", EnumFacing$Plane.VERTICAL),
   Z("z", EnumFacing$Plane.HORIZONTAL);

   public static final Map NAME_LOOKUP = Maps.newHashMap();
   public final String name;
   public final EnumFacing$Plane plane;
   public static final EnumFacing$Axis[] $VALUES = s();

   EnumFacing$Axis(String arg2, EnumFacing$Plane arg3) {
      this.name = arg2;
      this.plane = arg3;
   }

   public static EnumFacing$Axis byName(String var0) {
      return var0 == null ? null : (EnumFacing$Axis)NAME_LOOKUP.get(var0.toLowerCase());
   }

   public String I() {
      return this.name;
   }

   public boolean j() {
      return this.plane == EnumFacing$Plane.VERTICAL;
   }

   public boolean h() {
      return this.plane == EnumFacing$Plane.HORIZONTAL;
   }

   @Override
   public String toString() {
      return this.name;
   }

   public boolean apply(EnumFacing var1) {
      return var1 != null && var1.getAxis() == this;
   }

   public EnumFacing$Plane getPlane() {
      return this.plane;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public boolean apply(Object param1) {
      return this.apply((EnumFacing)param1);
   }

   public static EnumFacing$Axis[] s() {
      return new EnumFacing$Axis[]{X, Y, Z};
   }

   static {
      for (EnumFacing$Axis var3 : values()) {
         NAME_LOOKUP.put(var3.I().toLowerCase(), var3);
      }
   }
}
