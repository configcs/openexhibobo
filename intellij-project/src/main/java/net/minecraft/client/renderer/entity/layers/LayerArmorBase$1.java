package net.minecraft.client.renderer.entity.layers;

import net.minecraft.item.ItemArmor$ArmorMaterial;

// $FF: synthetic class
public class LayerArmorBase$1 {
   static final int[] H = new int[ItemArmor$ArmorMaterial.values().length];

   static {
      try {
         H[ItemArmor$ArmorMaterial.LEATHER.ordinal()] = 1;
      } catch (NoSuchFieldError var5) {
      }

      try {
         H[ItemArmor$ArmorMaterial.CHAIN.ordinal()] = 2;
      } catch (NoSuchFieldError var4) {
      }

      try {
         H[ItemArmor$ArmorMaterial.IRON.ordinal()] = 3;
      } catch (NoSuchFieldError var3) {
      }

      try {
         H[ItemArmor$ArmorMaterial.GOLD.ordinal()] = 4;
      } catch (NoSuchFieldError var2) {
      }

      try {
         H[ItemArmor$ArmorMaterial.DIAMOND.ordinal()] = 5;
      } catch (NoSuchFieldError var1) {
      }

   }
}
