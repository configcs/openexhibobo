package net.minecraft.stats;

public class StatBase$3 implements IStatType {
   public String format(int var1) {
      double var2 = (double)var1 / (double)100.0F;
      double var4 = var2 / (double)1000.0F;
      return var4 > (double)0.5F ? StatBase.decimalFormat.format(var4) + " km" : (var2 > (double)0.5F ? StatBase.decimalFormat.format(var2) + " m" : var1 + " cm");
   }
}
