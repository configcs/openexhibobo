package net.minecraft.entity.passive;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

public class EntityHorse$1 implements Predicate {
   public boolean apply(Entity var1) {
      return var1 instanceof EntityHorse && ((EntityHorse)var1).isBreeding();
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
