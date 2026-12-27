package net.minecraft.entity.passive;

import java.util.Random;
import net.minecraft.util.Tuple;

public class EntityVillager$PriceInfo extends Tuple {
   public EntityVillager$PriceInfo(int var1, int var2) {
      super(var1, var2);
   }

   public int getPrice(Random var1) {
      return (Integer)this.S() >= (Integer)this.H() ? (Integer)this.S() : (Integer)this.S() + var1.nextInt((Integer)this.H() - (Integer)this.S() + 1);
   }
}
