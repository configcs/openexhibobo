package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import net.minecraft.entity.EntityLivingBase;

public class EntityAIFindEntityNearest$1 implements Predicate {
   final EntityAIFindEntityNearest D;

   EntityAIFindEntityNearest$1(EntityAIFindEntityNearest var1) {
      this.D = var1;
   }

   public boolean apply(EntityLivingBase var1) {
      double var2 = this.D.getFollowRange();
      if (var1.isSneaking()) {
         var2 *= (double)0.8F;
      }

      return var1.isInvisible() ? false : ((double)var1.getDistanceToEntity(this.D.mob) > var2 ? false : EntityAITarget.isSuitableTarget(this.D.mob, var1, false, true));
   }

   public boolean apply(Object var1) {
      return this.apply((EntityLivingBase)var1);
   }
}
