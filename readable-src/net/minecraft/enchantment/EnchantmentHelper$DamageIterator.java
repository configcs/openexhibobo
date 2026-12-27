package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public final class EnchantmentHelper$DamageIterator implements EnchantmentHelper$IModifier {
   public EntityLivingBase user;
   public Entity target;

   public EnchantmentHelper$DamageIterator() {
   }

   public void calculateModifier(Enchantment var1, int var2) {
      var1.onEntityDamaged(this.user, this.target, var2);
   }
}
