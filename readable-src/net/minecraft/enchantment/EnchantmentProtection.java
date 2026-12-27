package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class EnchantmentProtection extends Enchantment {
   public static final String[] protectionName = new String[]{"all", "fire", "fall", "explosion", "projectile"};
   public static final int[] baseEnchantability = new int[]{1, 10, 5, 5, 3};
   public static final int[] levelEnchantability = new int[]{11, 8, 6, 8, 6};
   public static final int[] thresholdEnchantability = new int[]{20, 12, 10, 12, 15};
   public final int protectionType;

   public EnchantmentProtection(int var1, ResourceLocation var2, int var3, int var4) {
      super(var1, var2, var3, EnumEnchantmentType.ARMOR);
      this.protectionType = var4;
      if (var4 == 2) {
         this.type = EnumEnchantmentType.ARMOR_FEET;
      }

   }

   public int getMinEnchantability(int var1) {
      return baseEnchantability[this.protectionType] + (var1 - 1) * levelEnchantability[this.protectionType];
   }

   public int getMaxEnchantability(int var1) {
      return this.getMinEnchantability(var1) + thresholdEnchantability[this.protectionType];
   }

   public int getMaxLevel() {
      return 4;
   }

   public int calcModifierDamage(int var1, DamageSource var2) {
      if (var2.R()) {
         return 0;
      } else {
         float var3 = (float)(6 + var1 * var1) / 3.0F;
         return this.protectionType == 0 ? MathHelper.floorFloat(var3 * 0.75F) : (this.protectionType == 1 && var2.b() ? MathHelper.floorFloat(var3 * 1.25F) : (this.protectionType == 2 && var2 == DamageSource.fall ? MathHelper.floorFloat(var3 * 2.5F) : (this.protectionType == 3 && var2.G() ? MathHelper.floorFloat(var3 * 1.5F) : (this.protectionType == 4 && var2.i() ? MathHelper.floorFloat(var3 * 1.5F) : 0))));
      }
   }

   public String getName() {
      return "enchantment.protect." + protectionName[this.protectionType];
   }

   public boolean canApplyTogether(Enchantment var1) {
      if (!(var1 instanceof EnchantmentProtection var2)) {
         return super.canApplyTogether(var1);
      } else {
         return var2.protectionType == this.protectionType ? false : this.protectionType == 2 || var2.protectionType == 2;
      }
   }

   public static int getFireTimeForEntity(Entity var0, int var1) {
      int var2 = EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.fireProtection.effectId, var0.getInventory());
      if (var2 > 0) {
         var1 -= MathHelper.floorFloat((float)var1 * (float)var2 * 0.15F);
      }

      return var1;
   }

   public static double z(Entity var0, double var1) {
      int var3 = EnchantmentHelper.getMaxEnchantmentLevel(Enchantment.i.effectId, var0.getInventory());
      if (var3 > 0) {
         var1 -= (double)MathHelper.floorDouble(var1 * (double)((float)var3 * 0.15F));
      }

      return var1;
   }
}
