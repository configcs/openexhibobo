package net.minecraft.entity.passive;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;

public class EntityRabbit$AIEvilAttack extends EntityAIAttackOnCollide {
   public EntityRabbit$AIEvilAttack(EntityRabbit var1) {
      super(var1, EntityLivingBase.class, 1.4, true);
   }

   public double n(EntityLivingBase var1) {
      return (double)(4.0F + var1.width);
   }
}
