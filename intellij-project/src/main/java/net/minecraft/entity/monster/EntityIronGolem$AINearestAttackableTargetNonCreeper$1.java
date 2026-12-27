package net.minecraft.entity.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class EntityIronGolem$AINearestAttackableTargetNonCreeper$1 implements Predicate {
   final Predicate R;
   final EntityCreature u;
   final EntityIronGolem$AINearestAttackableTargetNonCreeper M;

   EntityIronGolem$AINearestAttackableTargetNonCreeper$1(EntityIronGolem$AINearestAttackableTargetNonCreeper var1, Predicate var2, EntityCreature var3) {
      this.M = var1;
      this.R = var2;
      this.u = var3;
   }

   public boolean apply(EntityLivingBase var1) {
      if (this.R != null && !this.R.apply(var1)) {
         return false;
      } else if (var1 instanceof EntityCreeper) {
         return false;
      } else {
         if (var1 instanceof EntityPlayer) {
            double var2 = EntityIronGolem$AINearestAttackableTargetNonCreeper.access$000(this.M);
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

            if ((double)var1.getDistanceToEntity(this.u) > var2) {
               return false;
            }
         }

         return EntityIronGolem$AINearestAttackableTargetNonCreeper.access$100(this.M, var1, false);
      }
   }

   public boolean apply(Object var1) {
      return this.apply((EntityLivingBase)var1);
   }
}
