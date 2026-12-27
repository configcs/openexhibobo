package net.minecraft.village;

import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.PacketBuffer;

public class MerchantRecipeList extends ArrayList {
   public MerchantRecipeList() {
   }

   public MerchantRecipeList(NBTTagCompound var1) {
      this.readRecipiesFromTags(var1);
   }

   public MerchantRecipe canRecipeBeUsed(ItemStack var1, ItemStack var2, int var3) {
      if (var3 > 0 && var3 < this.size()) {
         MerchantRecipe var7 = (MerchantRecipe)this.get(var3);
         return this.s(var1, var7.getItemToBuy()) && (var2 == null && !var7.hasSecondItemToBuy() || var7.hasSecondItemToBuy() && this.s(var2, var7.getSecondItemToBuy())) && var1.stackSize >= var7.getItemToBuy().stackSize && (!var7.hasSecondItemToBuy() || var2.stackSize >= var7.getSecondItemToBuy().stackSize) ? var7 : null;
      } else {
         for(int var5 = 0; var5 < this.size(); ++var5) {
            MerchantRecipe var6 = (MerchantRecipe)this.get(var5);
            if (this.s(var1, var6.getItemToBuy()) && var1.stackSize >= var6.getItemToBuy().stackSize && (!var6.hasSecondItemToBuy() && var2 == null || var6.hasSecondItemToBuy() && this.s(var2, var6.getSecondItemToBuy()) && var2.stackSize >= var6.getSecondItemToBuy().stackSize)) {
               return var6;
            }
         }

         return null;
      }
   }

   public boolean s(ItemStack var1, ItemStack var2) {
      return ItemStack.areItemsEqual(var1, var2) && (!var2.hasTagCompound() || var1.hasTagCompound() && NBTUtil.W(var2.getTagCompound(), var1.getTagCompound(), false));
   }

   public void writeToBuf(PacketBuffer var1) {
      var1.writeByte((byte)(this.size() & 255));

      for(int var3 = 0; var3 < this.size(); ++var3) {
         MerchantRecipe var4 = (MerchantRecipe)this.get(var3);
         var1.writeItemStackToBuffer(var4.getItemToBuy());
         var1.writeItemStackToBuffer(var4.getItemToSell());
         ItemStack var5 = var4.getSecondItemToBuy();
         var1.writeBoolean(var5 != null);
         if (var5 != null) {
            var1.writeItemStackToBuffer(var5);
         }

         var1.writeBoolean(var4.isRecipeDisabled());
         var1.writeInt(var4.getToolUses());
         var1.writeInt(var4.getMaxTradeUses());
      }

   }

   public static MerchantRecipeList readFromBuf(PacketBuffer var0) throws IOException {
      MerchantRecipeList var2 = new MerchantRecipeList();
      int var3 = var0.readByte() & 255;

      for(int var4 = 0; var4 < var3; ++var4) {
         ItemStack var5 = var0.readItemStackFromBuffer();
         ItemStack var6 = var0.readItemStackFromBuffer();
         ItemStack var7 = null;
         if (var0.readBoolean()) {
            var7 = var0.readItemStackFromBuffer();
         }

         boolean var8 = var0.readBoolean();
         int var9 = var0.readInt();
         int var10 = var0.readInt();
         MerchantRecipe var11 = new MerchantRecipe(var5, var7, var6, var9, var10);
         if (var8) {
            var11.compensateToolUses();
         }

         var2.add(var11);
      }

      return var2;
   }

   public void readRecipiesFromTags(NBTTagCompound var1) {
      NBTTagList var3 = var1.getTagList("Recipes", 10);

      for(int var4 = 0; var4 < var3.tagCount(); ++var4) {
         NBTTagCompound var5 = var3.getCompoundTagAt(var4);
         this.add(new MerchantRecipe(var5));
      }

   }

   public NBTTagCompound getRecipiesAsTags() {
      NBTTagCompound var2 = new NBTTagCompound();
      NBTTagList var3 = new NBTTagList();

      for(int var4 = 0; var4 < this.size(); ++var4) {
         MerchantRecipe var5 = (MerchantRecipe)this.get(var4);
         var3.appendTag(var5.writeToTags());
      }

      var2.setTag("Recipes", var3);
      return var2;
   }
}
