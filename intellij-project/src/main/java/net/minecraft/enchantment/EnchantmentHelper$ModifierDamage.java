package net.minecraft.enchantment;

import net.minecraft.util.DamageSource;

public final class EnchantmentHelper$ModifierDamage implements EnchantmentHelper$IModifier {
   public int damageModifier;
   public DamageSource source;

   public EnchantmentHelper$ModifierDamage() {
   }

   public void calculateModifier(Enchantment var1, int var2) {
      this.damageModifier += var1.calcModifierDamage(var2, this.source);
   }
}
