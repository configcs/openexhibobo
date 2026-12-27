package net.minecraft.util;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.Random;

public enum EnumFacing$Plane implements Predicate, Iterable {
   HORIZONTAL,
   VERTICAL;

   public static final EnumFacing$Plane[] $VALUES = X();

   public EnumFacing[] facings() {
      switch (this) {
         case HORIZONTAL:
            return new EnumFacing[]{EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST};
         case VERTICAL:
            return new EnumFacing[]{EnumFacing.UP, EnumFacing.DOWN};
         default:
            throw new Error("Someone's been tampering with the universe!");
      }
   }

   public EnumFacing random(Random var1) {
      EnumFacing[] var2 = this.facings();
      return var2[var1.nextInt(var2.length)];
   }

   public boolean apply(EnumFacing var1) {
      return var1 != null && var1.getAxis().getPlane() == this;
   }

   @Override
   public Iterator iterator() {
      return Iterators.forArray(this.facings());
   }

   public boolean apply(Object param1) {
      return this.apply((EnumFacing)param1);
   }

   public static EnumFacing$Plane[] X() {
      return new EnumFacing$Plane[]{HORIZONTAL, VERTICAL};
   }
}
