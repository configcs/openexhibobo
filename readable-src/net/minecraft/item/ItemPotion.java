package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemPotion extends Item {
   public Map effectCache = Maps.newHashMap();
   public static final Map SUB_ITEMS_CACHE = Maps.newLinkedHashMap();
   public static final long c = -1684786030911160321L;

   public ItemPotion() {
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
      this.setCreativeTab(CreativeTabs.tabBrewing);
   }

   public List getEffects(ItemStack var1) {
      if (var1.hasTagCompound() && var1.getTagCompound().hasKey("CustomPotionEffects", 9)) {
         ArrayList var8 = Lists.newArrayList();
         NBTTagList var4 = var1.getTagCompound().getTagList("CustomPotionEffects", 10);

         for(int var5 = 0; var5 < var4.tagCount(); ++var5) {
            NBTTagCompound var6 = var4.getCompoundTagAt(var5);
            PotionEffect var7 = PotionEffect.readCustomPotionEffectFromNBT(var6);
            if (var7 != null) {
               var8.add(var7);
            }
         }

         return var8;
      } else {
         List var3 = (List)this.effectCache.get(var1.getMetadata());
         if (var3 == null) {
            var3 = PotionHelper.getPotionEffects(var1.getMetadata(), false);
            this.effectCache.put(var1.getMetadata(), var3);
         }

         return var3;
      }
   }

   public List getEffects(int var1) {
      List var2 = (List)this.effectCache.get(var1);
      if (var2 == null) {
         var2 = PotionHelper.getPotionEffects(var1, false);
         this.effectCache.put(var1, var2);
      }

      return var2;
   }

   public ItemStack onItemUseFinish(ItemStack var1, World var2, EntityPlayer var3) {
      if (!var3.capabilities.isCreativeMode) {
         --var1.stackSize;
      }

      if (!var2.isRemote) {
         List var5 = this.getEffects(var1);
         if (var5 != null) {
            for(PotionEffect var7 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var5)) {
               var3.addPotionEffect(new PotionEffect(var7));
            }
         }
      }

      var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
      if (!var3.capabilities.isCreativeMode) {
         if (var1.stackSize <= 0) {
            return new ItemStack(Items.glass_bottle);
         }

         var3.inventory.addItemStackToInventory(new ItemStack(Items.glass_bottle));
      }

      return var1;
   }

   public int getMaxItemUseDuration(ItemStack var1) {
      return 32;
   }

   public EnumAction getItemUseAction(ItemStack var1) {
      return EnumAction.DRINK;
   }

   public ItemStack onItemRightClick(ItemStack var1, World var2, EntityPlayer var3) {
      if (isSplash(var1.getMetadata())) {
         if (!var3.capabilities.isCreativeMode) {
            --var1.stackSize;
         }

         var2.playSoundAtEntity(var3, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
         if (!var2.isRemote) {
            var2.spawnEntityInWorld(new EntityPotion(var2, var3, var1));
         }

         var3.triggerAchievement(StatList.objectUseStats[Item.getIdFromItem(this)]);
         return var1;
      } else {
         var3.setItemInUse(var1, this.getMaxItemUseDuration(var1));
         return var1;
      }
   }

   public static boolean isSplash(int var0) {
      return (var0 & 16384) != 0;
   }

   public int getColorFromDamage(int var1) {
      return PotionHelper.getLiquidColor(var1, false);
   }

   public int getColorFromItemStack(ItemStack var1, int var2) {
      return var2 > 0 ? (int)c : this.getColorFromDamage(var1.getMetadata());
   }

   public boolean isEffectInstant(int var1) {
      List var3 = this.getEffects(var1);
      if (var3 != null && !var3.isEmpty()) {
         for(PotionEffect var5 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var3)) {
            if (Potion.potionTypes[var5.getPotionID()].isInstant()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public String getItemStackDisplayName(ItemStack var1) {
      if (var1.getMetadata() == 0) {
         return StatCollector.translateToLocal("item.emptyPotion.name").trim();
      } else {
         String var2 = "";
         if (isSplash(var1.getMetadata())) {
            var2 = StatCollector.translateToLocal("potion.prefix.grenade").trim() + " ";
         }

         List var3 = Items.potionitem.getEffects(var1);
         if (var3 != null && !var3.isEmpty()) {
            String var5 = ((PotionEffect)var3.get(0)).getEffectName();
            var5 = var5 + ".postfix";
            return var2 + StatCollector.translateToLocal(var5).trim();
         } else {
            String var4 = PotionHelper.getPotionPrefix(var1.getMetadata());
            String var10000 = StatCollector.translateToLocal(var4).trim();
            return var10000 + " " + super.getItemStackDisplayName(var1);
         }
      }
   }

   public void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4) {
      if (var1.getMetadata() != 0) {
         List var6 = Items.potionitem.getEffects(var1);
         HashMultimap var7 = HashMultimap.create();
         if (var6 != null && !var6.isEmpty()) {
            for(PotionEffect var9 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var6)) {
               String var10 = StatCollector.translateToLocal(var9.getEffectName()).trim();
               Potion var11 = Potion.potionTypes[var9.getPotionID()];
               Map var12 = var11.getAttributeModifierMap();
               if (var12 != null && var12.size() > 0) {
                  for(Map.Entry var14 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var12.entrySet())) {
                     AttributeModifier var15 = (AttributeModifier)var14.getValue();
                     AttributeModifier var16 = new AttributeModifier(var15.getName(), var11.getAttributeModifierAmount(var9.getAmplifier(), var15), var15.getOperation());
                     var7.put(((IAttribute)var14.getKey()).getAttributeUnlocalizedName(), var16);
                  }
               }

               if (var9.getAmplifier() > 0) {
                  var10 = var10 + " " + StatCollector.translateToLocal("potion.potency." + var9.getAmplifier()).trim();
               }

               if (var9.getDuration() > 20) {
                  var10 = var10 + " (" + Potion.getDurationString(var9) + ")";
               }

               if (var11.isBadEffect()) {
                  String var24 = String.valueOf(EnumChatFormatting.RED);
                  var3.add(var24 + var10);
               } else {
                  String var25 = String.valueOf(EnumChatFormatting.GRAY);
                  var3.add(var25 + var10);
               }
            }
         } else {
            String var8 = StatCollector.translateToLocal("potion.empty").trim();
            String var10001 = String.valueOf(EnumChatFormatting.GRAY);
            var3.add(var10001 + var8);
         }

         if (!var7.isEmpty()) {
            var3.add("");
            String var26 = String.valueOf(EnumChatFormatting.DARK_PURPLE);
            var3.add(var26 + StatCollector.translateToLocal("potion.effects.whenDrank"));

            for(Map.Entry var19 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var7.entries())) {
               AttributeModifier var20 = (AttributeModifier)var19.getValue();
               double var21 = var20.getAmount();
               double var22;
               if (var20.getOperation() != 1 && var20.getOperation() != 2) {
                  var22 = var20.getAmount();
               } else {
                  var22 = var20.getAmount() * (double)100.0F;
               }

               if (var21 > (double)0.0F) {
                  var26 = String.valueOf(EnumChatFormatting.BLUE);
                  var3.add(var26 + StatCollector.translateToLocalFormatted("attribute.modifier.plus." + var20.getOperation(), new Object[]{ItemStack.DECIMALFORMAT.format(var22), StatCollector.translateToLocal("attribute.name." + (String)var19.getKey())}));
               } else if (var21 < (double)0.0F) {
                  var22 *= (double)-1.0F;
                  var26 = String.valueOf(EnumChatFormatting.RED);
                  var3.add(var26 + StatCollector.translateToLocalFormatted("attribute.modifier.take." + var20.getOperation(), new Object[]{ItemStack.DECIMALFORMAT.format(var22), StatCollector.translateToLocal("attribute.name." + (String)var19.getKey())}));
               }
            }
         }
      }

   }

   public boolean hasEffect(ItemStack var1) {
      List var2 = this.getEffects(var1);
      return var2 != null && !var2.isEmpty();
   }

   public void getSubItems(Item var1, CreativeTabs var2, List var3) {
      super.getSubItems(var1, var2, var3);
      if (SUB_ITEMS_CACHE.isEmpty()) {
         for(int var5 = 0; var5 <= 15; ++var5) {
            for(int var6 = 0; var6 <= 1; ++var6) {
               int var7;
               if (var6 == 0) {
                  var7 = var5 | 8192;
               } else {
                  var7 = var5 | 16384;
               }

               for(int var8 = 0; var8 <= 2; ++var8) {
                  int var9 = var7;
                  if (var8 != 0) {
                     if (var8 == 1) {
                        var9 = var7 | 32;
                     } else if (var8 == 2) {
                        var9 = var7 | 64;
                     }
                  }

                  List var10 = PotionHelper.getPotionEffects(var9, false);
                  if (var10 != null && !var10.isEmpty()) {
                     SUB_ITEMS_CACHE.put(var10, var9);
                  }
               }
            }
         }
      }

      for(int var12 : client.util.DecompilerRuntime.<Integer>asIterable(SUB_ITEMS_CACHE.values())) {
         var3.add(new ItemStack(var1, 1, var12));
      }

   }
}
