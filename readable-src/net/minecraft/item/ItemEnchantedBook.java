package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.WeightedRandomChestContent;

public class ItemEnchantedBook extends Item {
   public boolean hasEffect(ItemStack var1) {
      return true;
   }

   public boolean isItemTool(ItemStack var1) {
      return false;
   }

   public EnumRarity getRarity(ItemStack var1) {
      return this.getEnchantments(var1).tagCount() > 0 ? EnumRarity.UNCOMMON : super.getRarity(var1);
   }

   public NBTTagList getEnchantments(ItemStack var1) {
      NBTTagCompound var2 = var1.getTagCompound();
      return var2 != null && var2.hasKey("StoredEnchantments", 9) ? (NBTTagList)var2.getTag("StoredEnchantments") : new NBTTagList();
   }

   public void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4) {
      super.addInformation(var1, var2, var3, var4);
      NBTTagList var6 = this.getEnchantments(var1);
      if (var6 != null) {
         for(int var7 = 0; var7 < var6.tagCount(); ++var7) {
            short var8 = var6.getCompoundTagAt(var7).getShort("id");
            short var9 = var6.getCompoundTagAt(var7).getShort("lvl");
            if (Enchantment.getEnchantmentById(var8) != null) {
               var3.add(Enchantment.getEnchantmentById(var8).getTranslatedName(var9));
            }
         }
      }

   }

   public void addEnchantment(ItemStack var1, EnchantmentData var2) {
      NBTTagList var4 = this.getEnchantments(var1);
      boolean var5 = true;

      for(int var6 = 0; var6 < var4.tagCount(); ++var6) {
         NBTTagCompound var7 = var4.getCompoundTagAt(var6);
         if (var7.getShort("id") == var2.enchantmentobj.effectId) {
            if (var7.getShort("lvl") < var2.enchantmentLevel) {
               var7.setShort("lvl", (short)var2.enchantmentLevel);
            }

            var5 = false;
            break;
         }
      }

      if (var5) {
         NBTTagCompound var8 = new NBTTagCompound();
         var8.setShort("id", (short)var2.enchantmentobj.effectId);
         var8.setShort("lvl", (short)var2.enchantmentLevel);
         var4.appendTag(var8);
      }

      if (!var1.hasTagCompound()) {
         var1.setTagCompound(new NBTTagCompound());
      }

      var1.getTagCompound().setTag("StoredEnchantments", var4);
   }

   public ItemStack getEnchantedItemStack(EnchantmentData var1) {
      ItemStack var2 = new ItemStack(this);
      this.addEnchantment(var2, var1);
      return var2;
   }

   public void getAll(Enchantment var1, List var2) {
      for(int var4 = var1.P(); var4 <= var1.getMaxLevel(); ++var4) {
         var2.add(this.getEnchantedItemStack(new EnchantmentData(var1, var4)));
      }

   }

   public WeightedRandomChestContent getRandom(Random var1) {
      return this.getRandom(var1, 1, 1, 1);
   }

   public WeightedRandomChestContent getRandom(Random var1, int var2, int var3, int var4) {
      ItemStack var5 = new ItemStack(Items.book, 1, 0);
      EnchantmentHelper.addRandomEnchantment(var1, var5, 30);
      return new WeightedRandomChestContent(var5, var2, var3, var4);
   }
}
