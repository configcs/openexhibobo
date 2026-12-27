package net.minecraft.entity;

import com.google.common.base.Predicate;

public class EntityLivingBase$1 implements Predicate {
   EntityLivingBase$1(EntityLivingBase var1) {
   }

   public boolean apply(Entity var1) {
      return var1.canBePushed();
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
