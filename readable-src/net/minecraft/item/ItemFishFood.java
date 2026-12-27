package net.minecraft.item;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemFishFood extends ItemFood {
   public final boolean cooked;

   public ItemFishFood(boolean var1) {
      super(0, 0.0F, false);
      this.cooked = var1;
   }

   public int getHealAmount(ItemStack var1) {
      ItemFishFood$FishType var2 = ItemFishFood$FishType.byItemStack(var1);
      return this.cooked && var2.canCook() ? var2.getCookedHealAmount() : var2.getUncookedHealAmount();
   }

   public float getSaturationModifier(ItemStack var1) {
      ItemFishFood$FishType var2 = ItemFishFood$FishType.byItemStack(var1);
      return this.cooked && var2.canCook() ? var2.getCookedSaturationModifier() : var2.getUncookedSaturationModifier();
   }

   public String getPotionEffect(ItemStack var1) {
      return ItemFishFood$FishType.byItemStack(var1) == ItemFishFood$FishType.PUFFERFISH ? "+0-1+2+3+13&4-4" : null;
   }

   public void onFoodEaten(ItemStack var1, World var2, EntityPlayer var3) {
      ItemFishFood$FishType var4 = ItemFishFood$FishType.byItemStack(var1);
      if (var4 == ItemFishFood$FishType.PUFFERFISH) {
         var3.addPotionEffect(new PotionEffect(Potion.poison.id, 1200, 3));
         var3.addPotionEffect(new PotionEffect(Potion.hunger.id, 300, 2));
         var3.addPotionEffect(new PotionEffect(Potion.confusion.id, 300, 1));
      }

      super.onFoodEaten(var1, var2, var3);
   }

   public void getSubItems(Item var1, CreativeTabs var2, List var3) {
      for(ItemFishFood$FishType var8 : ItemFishFood$FishType.values()) {
         if (!this.cooked || var8.canCook()) {
            var3.add(new ItemStack(this, 1, var8.getMetadata()));
         }
      }

   }

   public String getUnlocalizedName(ItemStack var1) {
      ItemFishFood$FishType var2 = ItemFishFood$FishType.byItemStack(var1);
      String var10000 = this.getUnlocalizedName();
      return var10000 + "." + var2.getUnlocalizedName() + "." + (this.cooked && var2.canCook() ? "cooked" : "raw");
   }
}
