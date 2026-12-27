package net.minecraft.enchantment;

import net.minecraft.entity.EnumCreatureAttribute;

public final class EnchantmentHelper$ModifierLiving implements EnchantmentHelper$IModifier {
   public float livingModifier;
   public EnumCreatureAttribute entityLiving;

   public EnchantmentHelper$ModifierLiving() {
   }

   public void calculateModifier(Enchantment var1, int var2) {
      this.livingModifier += var1.calcDamageByCreature(var2, this.entityLiving);
   }
}
