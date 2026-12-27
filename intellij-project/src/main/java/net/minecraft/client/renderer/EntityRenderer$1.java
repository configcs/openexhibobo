package net.minecraft.client.renderer;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

public class EntityRenderer$1 implements Predicate {
   EntityRenderer$1(EntityRenderer var1) {
   }

   public boolean apply(Entity var1) {
      return var1.canBeCollidedWith();
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
