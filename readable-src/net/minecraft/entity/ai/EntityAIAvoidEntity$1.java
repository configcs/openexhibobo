package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

public class EntityAIAvoidEntity$1 implements Predicate {
   final EntityAIAvoidEntity v;

   EntityAIAvoidEntity$1(EntityAIAvoidEntity var1) {
      this.v = var1;
   }

   public boolean apply(Entity var1) {
      return var1.isEntityAlive() && this.v.theEntity.getEntitySenses().canSee(var1);
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
