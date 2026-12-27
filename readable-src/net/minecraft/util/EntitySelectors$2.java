package net.minecraft.util;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

public class EntitySelectors$2 implements Predicate {
   public boolean apply(Entity var1) {
      return var1.isEntityAlive() && var1.riddenByEntity == null && var1.ridingEntity == null;
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
