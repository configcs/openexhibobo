package net.minecraft.entity.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;

public class EntityGuardian$GuardianTargetSelector implements Predicate {
   public EntityGuardian parentEntity;

   public EntityGuardian$GuardianTargetSelector(EntityGuardian var1) {
      this.parentEntity = var1;
   }

   public boolean apply(EntityLivingBase var1) {
      return (var1 instanceof EntityPlayer || var1 instanceof EntitySquid) && var1.getDistanceSqToEntity(this.parentEntity) > (double)9.0F;
   }

   public boolean apply(Object var1) {
      return this.apply((EntityLivingBase)var1);
   }
}
