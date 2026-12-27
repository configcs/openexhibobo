package net.minecraft.entity.monster;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;

public class EntitySpider$AISpiderAttack extends EntityAIAttackOnCollide {
   public EntitySpider$AISpiderAttack(EntitySpider var1, Class var2) {
      super(var1, var2, (double)1.0F, true);
   }

   public boolean continueExecuting() {
      float var1 = this.attacker.getBrightness(1.0F);
      if (var1 >= 0.5F && this.attacker.getRNG().nextInt(100) == 0) {
         this.attacker.setAttackTarget((EntityLivingBase)null);
         return false;
      } else {
         return super.continueExecuting();
      }
   }

   public double n(EntityLivingBase var1) {
      return (double)(4.0F + var1.width);
   }
}
