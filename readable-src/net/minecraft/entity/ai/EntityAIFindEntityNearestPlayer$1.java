package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class EntityAIFindEntityNearestPlayer$1 implements Predicate {
   final EntityAIFindEntityNearestPlayer G;

   EntityAIFindEntityNearestPlayer$1(EntityAIFindEntityNearestPlayer var1) {
      this.G = var1;
   }

   public boolean apply(Entity var1) {
      if (!(var1 instanceof EntityPlayer)) {
         return false;
      } else if (((EntityPlayer)var1).capabilities.disableDamage) {
         return false;
      } else {
         double var2 = this.G.maxTargetRange();
         if (var1.isSneaking()) {
            var2 *= (double)0.8F;
         }

         if (var1.isInvisible()) {
            float var4 = ((EntityPlayer)var1).getArmorVisibility();
            if (var4 < 0.1F) {
               var4 = 0.1F;
            }

            var2 *= (double)(0.7F * var4);
         }

         return (double)var1.getDistanceToEntity(this.G.entityLiving) > var2 ? false : EntityAITarget.isSuitableTarget(this.G.entityLiving, (EntityLivingBase)var1, false, true);
      }
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
