package net.minecraft.entity.ai;

import com.google.common.base.Predicate;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class EntityAINearestAttackableTarget$1 implements Predicate {
   final Predicate Z;
   final EntityAINearestAttackableTarget u;

   EntityAINearestAttackableTarget$1(EntityAINearestAttackableTarget var1, Predicate var2) {
      this.u = var1;
      this.Z = var2;
   }

   public boolean apply(EntityLivingBase var1) {
      if (this.Z != null && !this.Z.apply(var1)) {
         return false;
      } else {
         if (var1 instanceof EntityPlayer) {
            double var2 = this.u.getTargetDistance();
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

            if ((double)var1.getDistanceToEntity(this.u.taskOwner) > var2) {
               return false;
            }
         }

         return this.u.isSuitableTarget(var1, false);
      }
   }

   public boolean apply(Object var1) {
      return this.apply((EntityLivingBase)var1);
   }
}
