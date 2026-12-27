package net.minecraft.entity.boss;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;

public class EntityWither$1 implements Predicate {
   public boolean apply(Entity var1) {
      return var1 instanceof EntityLivingBase && ((EntityLivingBase)var1).getCreatureAttribute() != EnumCreatureAttribute.UNDEAD;
   }

   public boolean apply(Object var1) {
      return this.apply((Entity)var1);
   }
}
