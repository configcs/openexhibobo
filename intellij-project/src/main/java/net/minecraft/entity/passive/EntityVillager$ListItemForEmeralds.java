package net.minecraft.entity.passive;

import java.util.Random;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

public class EntityVillager$ListItemForEmeralds implements EntityVillager$ITradeList {
   public ItemStack itemToBuy;
   public EntityVillager$PriceInfo priceInfo;

   public EntityVillager$ListItemForEmeralds(Item var1, EntityVillager$PriceInfo var2) {
      this.itemToBuy = new ItemStack(var1);
      this.priceInfo = var2;
   }

   public EntityVillager$ListItemForEmeralds(ItemStack var1, EntityVillager$PriceInfo var2) {
      this.itemToBuy = var1;
      this.priceInfo = var2;
   }

   public void modifyMerchantRecipeList(MerchantRecipeList var1, Random var2) {
      int var4 = 1;
      if (this.priceInfo != null) {
         var4 = this.priceInfo.getPrice(var2);
      }

      ItemStack var5;
      ItemStack var6;
      if (var4 < 0) {
         var5 = new ItemStack(Items.emerald, 1, 0);
         var6 = new ItemStack(this.itemToBuy.getItem(), -var4, this.itemToBuy.getMetadata());
      } else {
         var5 = new ItemStack(Items.emerald, var4, 0);
         var6 = new ItemStack(this.itemToBuy.getItem(), 1, this.itemToBuy.getMetadata());
      }

      var1.add(new MerchantRecipe(var5, var6));
   }
}
