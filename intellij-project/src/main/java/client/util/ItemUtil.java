package client.util;

import client.minecraft.MinecraftHolder;
import client.misc.PotionEffectIdList;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.Item$ToolMaterial;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;

public class ItemUtil implements MinecraftHolder {
   public static final ArrayList arrayList = new PotionEffectIdList();

   public static void clickSlot(int var0, int var1, boolean var2) {
      mc.playerController.windowClick(mc.currentScreen == null ? 0 : mc.thePlayer.inventoryContainer.windowId, var0, var1, var2 ? 1 : 0, mc.thePlayer);
   }

   public static void clickSlot(int var0, boolean var1) {
      mc.playerController.windowClick(mc.currentScreen == null ? 0 : mc.thePlayer.inventoryContainer.windowId, var0, 0, var1 ? 1 : 0, mc.thePlayer);
   }

   public static void doubleClickSlot(int var0) {
      mc.playerController.windowClick(mc.currentScreen == null ? 0 : mc.thePlayer.inventoryContainer.windowId, var0, 0, 0, mc.thePlayer);
      mc.playerController.windowClick(mc.currentScreen == null ? 0 : mc.thePlayer.inventoryContainer.windowId, var0, 0, 6, mc.thePlayer);
      mc.playerController.windowClick(mc.currentScreen == null ? 0 : mc.thePlayer.inventoryContainer.windowId, var0, 0, 0, mc.thePlayer);
   }

   public static boolean isHoldingPlaceableBlock() {
      return BlockUtils.isItemStack(mc.thePlayer.getHeldItem());
   }

   public static boolean isHoldingBlock() {
      ItemStack var0 = mc.thePlayer.getHeldItem();
      return var0 != null && var0.stackSize >= 1 ? var0.getItem() instanceof ItemBlock : false;
   }

   public static boolean isHoldingFireball() {
      ItemStack var0 = mc.thePlayer.getHeldItem();
      return var0 != null && var0.stackSize >= 1 ? var0.getItem() instanceof ItemFireball : false;
   }

   public static boolean isHoldingBow() {
      ItemStack var0 = mc.thePlayer.getHeldItem();
      return var0 == null ? false : var0.getItem() instanceof ItemBow;
   }

   public static double getDoubleForItemStack(ItemStack var0) {
      double var1 = (double)0.0F;
      if (var0 == null) {
         return (double)0.0F;
      } else {
         Multimap var3 = var0.getAttributeModifiers();

         for(String var5 : client.util.DecompilerRuntime.<String>asIterable(var3.keySet())) {
            if (var5.equals("generic.attackDamage")) {
               Iterator var6 = var3.get(var5).iterator();
               if (var6.hasNext()) {
                  var1 += ((AttributeModifier)var6.next()).getAmount();
               }
               break;
            }
         }

         if (var0.isItemEnchanted()) {
            var1 = var1 + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.p.effectId, var0) + (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.h.effectId, var0) * (double)1.25F;
         }

         return var1;
      }
   }

   public static int findBestSword(int var0, boolean var1) {
      int var3 = -1;
      double var4 = (double)0.0F;
      int var6 = 0;
      if (var6 < 36) {
         int var7 = ((var0 + var6) % 36 + 36) % 36;
         ItemStack var8 = mc.thePlayer.inventory.getStackInSlot(var7);
         if (var8 != null && var8.getItem() instanceof ItemSword) {
            if (var1 && var8.isItemDamaged() && var8.getMaxDamage() - var8.getItemDamage() < 30) {
            }

            double var9 = getDoubleForItemStack(var8);
            if (var9 > var4) {
               var3 = var7;
            }
         }

         ++var6;
      }

      return var3;
   }

   public static int findBestPickaxe(int var0, boolean var1) {
      int var3 = -1;
      double var4 = (double)0.0F;
      int var6 = 0;
      if (var6 < 36) {
         int var7 = ((var0 + var6) % 36 + 36) % 36;
         ItemStack var8 = mc.thePlayer.inventory.getStackInSlot(var7);
         if (var8 != null && var8.getItem() instanceof ItemPickaxe) {
            if (var1 && var8.isItemDamaged() && var8.getMaxDamage() - var8.getItemDamage() < 30) {
            }

            double var9 = getDoubleForItemStack(var8);
            if (var9 > var4) {
               var3 = var7;
            }
         }

         ++var6;
      }

      return var3;
   }

   public static int findBestAxe(int var0, boolean var1) {
      int var3 = -1;
      double var4 = (double)0.0F;
      int var6 = 0;
      if (var6 < 36) {
         int var7 = ((var0 + var6) % 36 + 36) % 36;
         ItemStack var8 = mc.thePlayer.inventory.getStackInSlot(var7);
         if (var8 != null && var8.getItem() instanceof ItemAxe) {
            if (var1 && var8.isItemDamaged() && var8.getMaxDamage() - var8.getItemDamage() < 30) {
            }

            double var9 = getDoubleForItemStack(var8);
            if (var9 > var4) {
               var3 = var7;
            }
         }

         ++var6;
      }

      return var3;
   }

   public static int findBestShovel(int var0, boolean var1) {
      int var3 = -1;
      double var4 = (double)0.0F;
      int var6 = 0;
      if (var6 < 36) {
         int var7 = ((var0 + var6) % 36 + 36) % 36;
         ItemStack var8 = mc.thePlayer.inventory.getStackInSlot(var7);
         if (var8 != null && var8.getItem().getUnlocalizedName().equalsIgnoreCase("shovel")) {
            if (var1 && var8.isItemDamaged() && var8.getMaxDamage() - var8.getItemDamage() < 30) {
            }

            double var9 = getDoubleForItemStack(var8);
            if (var9 > var4) {
               var3 = var7;
            }
         }

         ++var6;
      }

      return var3;
   }

   public static int findBestToolForBlock(int var0, Block var1) {
      ItemStack var3 = mc.thePlayer.inventory.getStackInSlot(var0);
      int var4 = var0;
      float var5 = var3 != null ? var3.getStrVsBlock(var1) : 1.0F;
      int var6 = 0;
      if (var6 < 9) {
         ItemStack var7 = mc.thePlayer.inventory.getStackInSlot(var6);
         if (var7 != null) {
            float var8 = var7.getStrVsBlock(var1);
            if (var8 > var5) {
               var4 = var6;
            }
         }

         ++var6;
      }

      return var4;
   }

   public static double getDoubleForItemStack_2(ItemStack var0) {
      double var1 = (double)0.0F;
      if (var0 != null && var0.getItem() instanceof ItemArmor) {
         var1 = (double)0.0F + (double)((ItemArmor)var0.getItem()).damageReduceAmount;
         if (var0.isItemEnchanted()) {
            var1 += (double)EnchantmentHelper.getEnchantmentLevel(Enchantment.o.effectId, var0) * (double)0.25F;
         }
      }

      return var1;
   }

   public static boolean isItemStack(ItemStack var0) {
      if (var0 == null) {
         return false;
      } else {
         Item var1 = var0.getItem();
         if (var1 instanceof ItemBlock) {
            return !BlockUtils.isItemBlock((ItemBlock)var1);
         } else if (var1 instanceof ItemPotion) {
            Stream var10000 = ((ItemPotion)var1).getEffects(var0).stream().map((java.lang.Object p0) -> ((net.minecraft.potion.PotionEffect) p0).getPotionID());
            ArrayList var10001 = arrayList;
            Objects.requireNonNull(var10001);
            return var10000.noneMatch(var10001::contains);
         } else if (var1 instanceof ItemEnderPearl) {
            return false;
         } else if (var1 instanceof ItemFood && var1 != Items.spider_eye) {
            return false;
         } else {
            return var1 != Items.nether_star;
         }
      }
   }

   public static int findBestArmor(int var0, boolean var1) {
      int var3 = -1;
      double var4 = (double)0.0F;
      int var6 = 0;
      if (var6 < 40) {
         ItemStack var7 = mc.thePlayer.inventory.getStackInSlot(var6);
         if (var7 != null && var7.getItem() instanceof ItemArmor) {
            if (((ItemArmor)var7.getItem()).armorType != var0) {
            }

            if (var1 && var7.isItemDamaged() && var7.getMaxDamage() - var7.getItemDamage() < 30) {
            }

            double var8 = getDoubleForItemStack_2(var7);
            if (var8 >= var4) {
               var3 = var6;
            }
         }

         ++var6;
      }

      return var3;
   }

   public static int findBestPlaceableSlot(int var0) {
      int var2 = -1;
      int var3 = 0;

      for(int var4 = 0; var4 < 36; ++var4) {
         int var5 = ((var0 + var4) % 36 + 36) % 36;
         ItemStack var6 = mc.thePlayer.inventory.getStackInSlot(var5);
         if (var6 != null && BlockUtils.isItemStack(var6) && var3 < var6.stackSize) {
            var2 = var5;
            var3 = var6.stackSize;
         }
      }

      return var2;
   }

   public static boolean isHoldingWeapon() {
      ItemStack var0 = mc.thePlayer.getHeldItem();
      if (var0 == null) {
         return false;
      } else {
         if (var0.hasTagCompound()) {
            NBTTagCompound var1 = var0.getTagCompound();
            if (var1.hasKey("ExtraAttributes")) {
               NBTTagCompound var2 = var1.getCompoundTag("ExtraAttributes");
               if (var2.hasKey("UHCid")) {
                  long var3 = var2.getLong("UHCid");
                  if (var3 == 50006L || var3 == 50009L) {
                     return true;
                  }
               }
            }

            if (var1.hasKey("HideFlags") && var0.getItem() instanceof ItemSpade && ((ItemSpade)var0.getItem()).getToolMaterial() == Item$ToolMaterial.EMERALD) {
               return true;
            }
         }

         if (var0.getItem() instanceof ItemEnchantedBook) {
            return false;
         } else if (EnchantmentHelper.getEnchantments(var0).containsKey(19)) {
            return true;
         } else {
            return var0.getItem() instanceof ItemSword;
         }
      }
   }

   public static boolean isHoldingTool() {
      ItemStack var0 = mc.thePlayer.getHeldItem();
      return var0 == null ? false : var0.getItem() instanceof ItemTool;
   }

   public static int getIntForItem(Item var0) {
      for(int var2 = 9; var2 < 45; ++var2) {
         ItemStack var3 = mc.thePlayer.inventoryContainer.getSlot(var2).getStack();
         if (var3 != null && var3.getItem().equals(var0)) {
            return var2;
         }
      }

      return -1;
   }

   public static int getIntForItem_2(Item var0) {
      int var2 = 36;
      if (var2 < 45) {
         ItemStack var3 = mc.thePlayer.inventoryContainer.getSlot(var2).getStack();
         if (var3 != null && var3.getItem().equals(var0)) {
            return var2;
         }

         ++var2;
      }

      return -1;
   }

   public static boolean isHoldingSword() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         ItemStack var0 = mc.thePlayer.getHeldItem();
         return var0 == null ? false : var0.getItem() instanceof ItemSword;
      } else {
         return false;
      }
   }

   public static boolean isHoldingFoodOrPotion() {
      ItemStack var0 = mc.thePlayer.getHeldItem();
      if (var0 == null) {
         return false;
      } else if (ItemPotion.isSplash(var0.getItemDamage())) {
         return false;
      } else {
         return var0.getItem() instanceof ItemPotion || var0.getItem() instanceof ItemFood;
      }
   }

   public static boolean isHoldingConsumable() {
      ItemStack var0 = mc.thePlayer.getHeldItem();
      if (var0 == null) {
         return false;
      } else if (ItemPotion.isSplash(var0.getItem().u(var0))) {
         return false;
      } else {
         return var0.getItemUseAction() == EnumAction.EAT || var0.getItemUseAction() == EnumAction.DRINK;
      }
   }
}
