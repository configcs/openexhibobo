package net.minecraft.stats;

public class StatBase$2 implements IStatType {
   public String format(int var1) {
      double var3 = (double)var1 / (double)20.0F;
      double var5 = var3 / (double)60.0F;
      double var7 = var5 / (double)60.0F;
      double var9 = var7 / (double)24.0F;
      double var11 = var9 / (double)365.0F;
      return var11 > (double)0.5F ? StatBase.decimalFormat.format(var11) + " y" : (var9 > (double)0.5F ? StatBase.decimalFormat.format(var9) + " d" : (var7 > (double)0.5F ? StatBase.decimalFormat.format(var7) + " h" : (var5 > (double)0.5F ? StatBase.decimalFormat.format(var5) + " m" : var3 + " s")));
   }
}
