package net.minecraft.entity.monster;

import com.google.common.base.Predicate;

public class EntityEnderman$1 implements Predicate {
   EntityEnderman$1(EntityEnderman var1) {
   }

   public boolean apply(EntityEndermite var1) {
      return var1.isSpawnedByPlayer();
   }

   public boolean apply(Object var1) {
      return this.apply((EntityEndermite)var1);
   }
}
