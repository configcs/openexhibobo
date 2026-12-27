package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class ItemBow extends Item {
   public static final String[] bowPullIconNameArray = new String[]{"pulling_0", "pulling_1", "pulling_2"};

   public ItemBow() {
      this.maxStackSize = 1;
      this.setMaxDamage(384);
      this.setCreativeTab(CreativeTabs.tabCombat);
   }

   public void onPlayerStoppedUsing(ItemStack var1, World var2, EntityPlayer var3, int var4) {
      boolean var6 = var3.capabilities.isCreativeMode || EnchantmentHelper.getEnchantmentLevel(Enchantment.k.effectId, var1) > 0;
      if (var6 || var3.inventory.hasItem(Items.arrow)) {
         int var7 = this.getMaxItemUseDuration(var1) - var4;
         float var8 = (float)var7 / 20.0F;
         var8 = (var8 * var8 + var8 * 2.0F) / 3.0F;
         if ((double)var8 < 0.1) {
            return;
         }

         if (var8 > 1.0F) {
            var8 = 1.0F;
         }

         EntityArrow var9 = new EntityArrow(var2, var3, var8 * 2.0F);
         if (var8 == 1.0F) {
            var9.setIsCritical(true);
         }

         int var10 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, var1);
         if (var10 > 0) {
            var9.setDamage(var9.getDamage() + (double)var10 * (double)0.5F + (double)0.5F);
         }

         int var11 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, var1);
         if (var11 > 0) {
            var9.setKnockbackStrength(var11);
         }

         if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, var1) > 0) {
            var9.setFire(100);
         }

         var1.damageItem(1, var3);
         var2.playSoundAtEntity(var3, "random.bow", 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + var8 * 0.5F);
         if (var6) {
            var9.canBePickedUp = 2;
         } else {
            var3.inventory.consumeInventoryItem(Items.arrow);
         }

         var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
         if (!var2.isRemote) {
            var2.spawnEntityInWorld(var9);
         }
      }

   }

   public ItemStack onItemUseFinish(ItemStack var1, World var2, EntityPlayer var3) {
      return var1;
   }

   public int getMaxItemUseDuration(ItemStack var1) {
      return 72000;
   }

   public EnumAction getItemUseAction(ItemStack var1) {
      return EnumAction.BOW;
   }

   public ItemStack onItemRightClick(ItemStack var1, World var2, EntityPlayer var3) {
      if (var3.capabilities.isCreativeMode || var3.inventory.hasItem(Items.arrow)) {
         var3.setItemInUse(var1, this.getMaxItemUseDuration(var1));
      }

      return var1;
   }

   public int getItemEnchantability() {
      return 1;
   }
}
