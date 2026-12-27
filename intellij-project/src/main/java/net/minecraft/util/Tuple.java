package net.minecraft.util;

public class Tuple {
   public Object X;
   public Object m;

   public Tuple(Object var1, Object var2) {
      this.X = var1;
      this.m = var2;
   }

   public Object S() {
      return this.X;
   }

   public Object H() {
      return this.m;
   }
}
