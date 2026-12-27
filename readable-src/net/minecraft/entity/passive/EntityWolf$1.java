package net.minecraft.entity.passive;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

public class EntityWolf$1 implements Predicate {
   EntityWolf$1(EntityWolf var1) {
   }

   public boolean apply(Entity var1) {
      return var1 instanceof EntitySheep || var1 instanceof EntityRabbit;
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
