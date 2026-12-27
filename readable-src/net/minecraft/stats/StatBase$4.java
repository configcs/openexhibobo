package net.minecraft.stats;

public class StatBase$4 implements IStatType {
   public String format(int var1) {
      return StatBase.decimalFormat.format((double)var1 * 0.1);
   }
}
