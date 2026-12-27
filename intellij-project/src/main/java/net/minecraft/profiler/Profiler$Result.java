package net.minecraft.profiler;

public final class Profiler$Result implements Comparable {
   public double k;
   public double A;
   public String r;

   public Profiler$Result(String var1, double var2, double var4) {
      this.r = var1;
      this.k = var2;
      this.A = var4;
   }

   public int compareTo(Profiler$Result var1) {
      return var1.k < this.k ? -1 : (var1.k > this.k ? 1 : var1.r.compareTo(this.r));
   }

   public int getColor() {
      return (this.r.hashCode() & 11184810) + 4473924;
   }

   public int compareTo(Object var1) {
      return this.compareTo((Profiler$Result)var1);
   }
}
