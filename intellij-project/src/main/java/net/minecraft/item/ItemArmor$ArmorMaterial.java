package net.minecraft.item;

import net.minecraft.init.Items;

public enum ItemArmor$ArmorMaterial {
   LEATHER("leather", 5, new int[]{1, 3, 2, 1}, 15),
   CHAIN("chainmail", 15, new int[]{2, 5, 4, 1}, 12),
   IRON("iron", 15, new int[]{2, 6, 5, 2}, 9),
   GOLD("gold", 7, new int[]{2, 5, 3, 1}, 25),
   DIAMOND("diamond", 33, new int[]{3, 8, 6, 3}, 10);

   public final String name;
   public final int j;
   public final int[] damageReductionAmountArray;
   public final int enchantability;
   public static final ItemArmor$ArmorMaterial[] $VALUES = d();

   ItemArmor$ArmorMaterial(String arg2, int arg3, int[] arg4, int arg5) {
      this.name = arg2;
      this.j = arg3;
      this.damageReductionAmountArray = arg4;
      this.enchantability = arg5;
   }

   public int S(int var1) {
      return ItemArmor.maxDamageArray[var1] * this.j;
   }

   public int getDamageReductionAmount(int var1) {
      return this.damageReductionAmountArray[var1];
   }

   public int getEnchantability() {
      return this.enchantability;
   }

   public Item getRepairItem() {
      return this == LEATHER
         ? Items.leather
         : (this == CHAIN ? Items.iron_ingot : (this == GOLD ? Items.gold_ingot : (this == IRON ? Items.iron_ingot : (this == DIAMOND ? Items.diamond : null))));
   }

   public String getName() {
      return this.name;
   }

   public static ItemArmor$ArmorMaterial[] d() {
      return new ItemArmor$ArmorMaterial[]{LEATHER, CHAIN, IRON, GOLD, DIAMOND};
   }
}
