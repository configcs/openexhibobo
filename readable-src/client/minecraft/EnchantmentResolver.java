package client.minecraft;

import net.minecraft.enchantment.Enchantment;

public class EnchantmentResolver implements EnchantmentLookup {
   public int getEnchantmentId(String var1, int var2) {
      Enchantment var3 = Enchantment.getEnchantmentByLocation(var1);
      return var3 == null ? var2 : var3.effectId;
   }
}
