package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.WeightedRandom;

public class EnchantmentHelper {
   public static final Random enchantmentRand = new Random();
   public static final EnchantmentHelper$ModifierDamage enchantmentModifierDamage = new EnchantmentHelper$ModifierDamage();
   public static final EnchantmentHelper$ModifierLiving enchantmentModifierLiving = new EnchantmentHelper$ModifierLiving();
   public static final EnchantmentHelper$HurtIterator ENCHANTMENT_ITERATOR_HURT = new EnchantmentHelper$HurtIterator();
   public static final EnchantmentHelper$DamageIterator ENCHANTMENT_ITERATOR_DAMAGE = new EnchantmentHelper$DamageIterator();
   public static final long b = 4834137480087207961L;

   public static int getEnchantmentLevel(int var0, ItemStack var1) {
      if (var1 == null) {
         return 0;
      } else {
         NBTTagList var3 = var1.getEnchantmentTagList();
         if (var3 == null) {
            return 0;
         } else {
            for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
               short var5 = var3.getCompoundTagAt(var4).getShort("id");
               short var6 = var3.getCompoundTagAt(var4).getShort("lvl");
               if (var5 == var0) {
                  return var6;
               }
            }

            return 0;
         }
      }
   }

   public static Map getEnchantments(ItemStack var0) {
      LinkedHashMap var2 = Maps.newLinkedHashMap();
      NBTTagList var3 = var0.getItem() == Items.enchanted_book ? Items.enchanted_book.getEnchantments(var0) : var0.getEnchantmentTagList();
      if (var3 != null) {
         for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
            short var5 = var3.getCompoundTagAt(var4).getShort("id");
            short var6 = var3.getCompoundTagAt(var4).getShort("lvl");
            var2.put(var5, var6);
         }
      }

      return var2;
   }

   public static void setEnchantments(Map var0, ItemStack var1) {
      NBTTagList var3 = new NBTTagList();

      for(int var5 : client.util.DecompilerRuntime.<Integer>asIterable(var0.keySet())) {
         Enchantment var6 = Enchantment.getEnchantmentById(var5);
         if (var6 != null) {
            NBTTagCompound var7 = new NBTTagCompound();
            var7.setShort("id", (short)var5);
            var7.setShort("lvl", (short)(int)(Integer)var0.get(var5));
            var3.appendTag(var7);
            if (var1.getItem() == Items.enchanted_book) {
               Items.enchanted_book.addEnchantment(var1, new EnchantmentData(var6, (Integer)var0.get(var5)));
            }
         }
      }

      if (var3.tagCount() > 0) {
         if (var1.getItem() != Items.enchanted_book) {
            var1.setTagInfo("ench", var3);
         }
      } else if (var1.hasTagCompound()) {
         var1.getTagCompound().removeTag("ench");
      }

   }

   public static int getMaxEnchantmentLevel(int var0, ItemStack[] var1) {
      if (var1 == null) {
         return 0;
      } else {
         int var3 = 0;

         for(ItemStack var7 : var1) {
            int var8 = getEnchantmentLevel(var0, var7);
            if (var8 > var3) {
               var3 = var8;
            }
         }

         return var3;
      }
   }

   public static void applyEnchantmentModifier(EnchantmentHelper$IModifier var0, ItemStack var1) {
      if (var1 != null) {
         NBTTagList var3 = var1.getEnchantmentTagList();
         if (var3 != null) {
            for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
               short var5 = var3.getCompoundTagAt(var4).getShort("id");
               short var6 = var3.getCompoundTagAt(var4).getShort("lvl");
               if (Enchantment.getEnchantmentById(var5) != null) {
                  var0.calculateModifier(Enchantment.getEnchantmentById(var5), var6);
               }
            }
         }
      }

   }

   public static void applyEnchantmentModifierArray(EnchantmentHelper$IModifier var0, ItemStack[] var1) {
      for(ItemStack var6 : var1) {
         applyEnchantmentModifier(var0, var6);
      }

   }

   public static int getEnchantmentModifierDamage(ItemStack[] var0, DamageSource var1) {
      enchantmentModifierDamage.damageModifier = 0;
      enchantmentModifierDamage.source = var1;
      applyEnchantmentModifierArray(enchantmentModifierDamage, var0);
      if (enchantmentModifierDamage.damageModifier > 25) {
         enchantmentModifierDamage.damageModifier = (int)b;
      } else if (enchantmentModifierDamage.damageModifier < 0) {
         enchantmentModifierDamage.damageModifier = 0;
      }

      return (enchantmentModifierDamage.damageModifier + 1 >> 1) + enchantmentRand.nextInt((enchantmentModifierDamage.damageModifier >> 1) + 1);
   }

   public static float getModifierForCreature(ItemStack var0, EnumCreatureAttribute var1) {
      enchantmentModifierLiving.livingModifier = 0.0F;
      enchantmentModifierLiving.entityLiving = var1;
      applyEnchantmentModifier(enchantmentModifierLiving, var0);
      return enchantmentModifierLiving.livingModifier;
   }

   public static void applyThornEnchantments(EntityLivingBase var0, Entity var1) {
      ENCHANTMENT_ITERATOR_HURT.attacker = var1;
      ENCHANTMENT_ITERATOR_HURT.user = var0;
      if (var0 != null) {
         applyEnchantmentModifierArray(ENCHANTMENT_ITERATOR_HURT, var0.getInventory());
      }

      if (var1 instanceof EntityPlayer) {
         applyEnchantmentModifier(ENCHANTMENT_ITERATOR_HURT, var0.getHeldItem());
      }

   }

   public static void applyArthropodEnchantments(EntityLivingBase var0, Entity var1) {
      ENCHANTMENT_ITERATOR_DAMAGE.user = var0;
      ENCHANTMENT_ITERATOR_DAMAGE.target = var1;
      if (var0 != null) {
         applyEnchantmentModifierArray(ENCHANTMENT_ITERATOR_DAMAGE, var0.getInventory());
      }

      if (var0 instanceof EntityPlayer) {
         applyEnchantmentModifier(ENCHANTMENT_ITERATOR_DAMAGE, var0.getHeldItem());
      }

   }

   public static int K(EntityLivingBase var0) {
      return getEnchantmentLevel(Enchantment.H.effectId, var0.getHeldItem());
   }

   public static int h(EntityLivingBase var0) {
      return getEnchantmentLevel(Enchantment.p.effectId, var0.getHeldItem());
   }

   public static int e(Entity var0) {
      return getMaxEnchantmentLevel(Enchantment.R.effectId, var0.getInventory());
   }

   public static int C(Entity var0) {
      return getMaxEnchantmentLevel(Enchantment.S.effectId, var0.getInventory());
   }

   public static int a(EntityLivingBase var0) {
      return getEnchantmentLevel(Enchantment.X.effectId, var0.getHeldItem());
   }

   public static boolean getSilkTouchModifier(EntityLivingBase var0) {
      return getEnchantmentLevel(Enchantment.silkTouch.effectId, var0.getHeldItem()) > 0;
   }

   public static int P(EntityLivingBase var0) {
      return getEnchantmentLevel(Enchantment.q.effectId, var0.getHeldItem());
   }

   public static int F(EntityLivingBase var0) {
      return getEnchantmentLevel(Enchantment.m.effectId, var0.getHeldItem());
   }

   public static int J(EntityLivingBase var0) {
      return getEnchantmentLevel(Enchantment.P.effectId, var0.getHeldItem());
   }

   public static int c(EntityLivingBase var0) {
      return getEnchantmentLevel(Enchantment.f.effectId, var0.getHeldItem());
   }

   public static boolean getAquaAffinityModifier(EntityLivingBase var0) {
      return getMaxEnchantmentLevel(Enchantment.aquaAffinity.effectId, var0.getInventory()) > 0;
   }

   public static ItemStack getEnchantedItem(Enchantment var0, EntityLivingBase var1) {
      for(ItemStack var6 : var1.getInventory()) {
         if (var6 != null && getEnchantmentLevel(var0.effectId, var6) > 0) {
            return var6;
         }
      }

      return null;
   }

   public static int calcItemStackEnchantability(Random var0, int var1, int var2, ItemStack var3) {
      Item var4 = var3.getItem();
      int var5 = var4.getItemEnchantability();
      if (var5 <= 0) {
         return 0;
      } else {
         if (var2 > 15) {
            var2 = 15;
         }

         int var6 = var0.nextInt(8) + 1 + (var2 >> 1) + var0.nextInt(var2 + 1);
         return var1 == 0 ? Math.max(var6 / 3, 1) : (var1 == 1 ? var6 * 2 / 3 + 1 : Math.max(var6, var2 * 2));
      }
   }

   public static ItemStack addRandomEnchantment(Random var0, ItemStack var1, int var2) {
      List var4 = buildEnchantmentList(var0, var1, var2);
      boolean var5 = var1.getItem() == Items.book;
      if (var5) {
         var1.setItem(Items.enchanted_book);
      }

      if (var4 != null) {
         for(EnchantmentData var7 : client.util.DecompilerRuntime.<EnchantmentData>asIterable(var4)) {
            if (var5) {
               Items.enchanted_book.addEnchantment(var1, var7);
            } else {
               var1.addEnchantment(var7.enchantmentobj, var7.enchantmentLevel);
            }
         }
      }

      return var1;
   }

   public static List buildEnchantmentList(Random var0, ItemStack var1, int var2) {
      Item var4 = var1.getItem();
      int var5 = var4.getItemEnchantability();
      if (var5 <= 0) {
         return null;
      } else {
         var5 /= 2;
         var5 = 1 + var0.nextInt((var5 >> 1) + 1) + var0.nextInt((var5 >> 1) + 1);
         int var6 = var5 + var2;
         float var7 = (var0.nextFloat() + var0.nextFloat() - 1.0F) * 0.15F;
         int var8 = (int)((float)var6 * (1.0F + var7) + 0.5F);
         if (var8 < 1) {
            var8 = 1;
         }

         ArrayList var9 = null;
         Map var10 = mapEnchantmentData(var8, var1);
         if (var10 != null && !var10.isEmpty()) {
            EnchantmentData var11 = (EnchantmentData)WeightedRandom.getRandomItem(var0, var10.values());
            if (var11 != null) {
               var9 = Lists.newArrayList();
               var9.add(var11);

               for(int var12 = var8; var0.nextInt(50) <= var12; var12 >>= 1) {
                  Iterator var13 = var10.keySet().iterator();

                  while(var13.hasNext()) {
                     Integer var14 = (Integer)var13.next();
                     boolean var15 = true;

                     for(EnchantmentData var17 : client.util.DecompilerRuntime.<EnchantmentData>asIterable(var9)) {
                        if (!var17.enchantmentobj.canApplyTogether(Enchantment.getEnchantmentById(var14))) {
                           var15 = false;
                           break;
                        }
                     }

                     if (!var15) {
                        var13.remove();
                     }
                  }

                  if (!var10.isEmpty()) {
                     EnchantmentData var20 = (EnchantmentData)WeightedRandom.getRandomItem(var0, var10.values());
                     var9.add(var20);
                  }
               }
            }
         }

         return var9;
      }
   }

   public static Map mapEnchantmentData(int var0, ItemStack var1) {
      Item var3 = var1.getItem();
      HashMap var4 = null;
      boolean var5 = var1.getItem() == Items.book;

      for(Enchantment var9 : Enchantment.enchantmentsBookList) {
         if (var9 != null && (var9.type.canEnchantItem(var3) || var5)) {
            for(int var10 = var9.P(); var10 <= var9.getMaxLevel(); ++var10) {
               if (var0 >= var9.getMinEnchantability(var10) && var0 <= var9.getMaxEnchantability(var10)) {
                  if (var4 == null) {
                     var4 = Maps.newHashMap();
                  }

                  var4.put(var9.effectId, new EnchantmentData(var9, var10));
               }
            }
         }
      }

      return var4;
   }
}
