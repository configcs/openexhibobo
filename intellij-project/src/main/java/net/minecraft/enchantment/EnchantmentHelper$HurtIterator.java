package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public final class EnchantmentHelper$HurtIterator implements EnchantmentHelper$IModifier {
   public EntityLivingBase user;
   public Entity attacker;

   public EnchantmentHelper$HurtIterator() {
   }

   public void calculateModifier(Enchantment var1, int var2) {
      var1.onUserHurt(this.user, this.attacker, var2);
   }
}
