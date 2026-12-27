package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.Item$ToolMaterial;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.stats.AchievementList;

public class SlotCrafting extends Slot {
   public final InventoryCrafting craftMatrix;
   public final EntityPlayer thePlayer;
   public int amountCrafted;

   public SlotCrafting(EntityPlayer var1, InventoryCrafting var2, IInventory var3, int var4, int var5, int var6) {
      super(var3, var4, var5, var6);
      this.thePlayer = var1;
      this.craftMatrix = var2;
   }

   public boolean isItemValid(ItemStack var1) {
      return false;
   }

   public ItemStack decrStackSize(int var1) {
      if (this.getHasStack()) {
         this.amountCrafted += Math.min(var1, this.getStack().stackSize);
      }

      return super.decrStackSize(var1);
   }

   public void onCrafting(ItemStack var1, int var2) {
      this.amountCrafted += var2;
      this.onCrafting(var1);
   }

   public void onCrafting(ItemStack var1) {
      if (this.amountCrafted > 0) {
         var1.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.amountCrafted);
      }

      this.amountCrafted = 0;
      if (var1.getItem() == Item.getItemFromBlock(Blocks.crafting_table)) {
         this.thePlayer.triggerAchievement(AchievementList.X);
      }

      if (var1.getItem() instanceof ItemPickaxe) {
         this.thePlayer.triggerAchievement(AchievementList.y);
      }

      if (var1.getItem() == Item.getItemFromBlock(Blocks.furnace)) {
         this.thePlayer.triggerAchievement(AchievementList.h);
      }

      if (var1.getItem() instanceof ItemHoe) {
         this.thePlayer.triggerAchievement(AchievementList.U);
      }

      if (var1.getItem() == Items.bread) {
         this.thePlayer.triggerAchievement(AchievementList.R);
      }

      if (var1.getItem() == Items.cake) {
         this.thePlayer.triggerAchievement(AchievementList.H);
      }

      if (var1.getItem() instanceof ItemPickaxe && ((ItemPickaxe)var1.getItem()).getToolMaterial() != Item$ToolMaterial.WOOD) {
         this.thePlayer.triggerAchievement(AchievementList.q);
      }

      if (var1.getItem() instanceof ItemSword) {
         this.thePlayer.triggerAchievement(AchievementList.c);
      }

      if (var1.getItem() == Item.getItemFromBlock(Blocks.enchanting_table)) {
         this.thePlayer.triggerAchievement(AchievementList.v);
      }

      if (var1.getItem() == Item.getItemFromBlock(Blocks.bookshelf)) {
         this.thePlayer.triggerAchievement(AchievementList.I);
      }

      if (var1.getItem() == Items.golden_apple && var1.getMetadata() == 1) {
         this.thePlayer.triggerAchievement(AchievementList.j);
      }

   }

   public void onPickupFromSlot(EntityPlayer var1, ItemStack var2) {
      this.onCrafting(var2);
      ItemStack[] var4 = CraftingManager.getInstance().K(this.craftMatrix, var1.worldObj);

      for(int var5 = 0; var5 < var4.length; ++var5) {
         ItemStack var6 = this.craftMatrix.getStackInSlot(var5);
         ItemStack var7 = var4[var5];
         if (var6 != null) {
            this.craftMatrix.decrStackSize(var5, 1);
         }

         if (var7 != null) {
            if (this.craftMatrix.getStackInSlot(var5) == null) {
               this.craftMatrix.setInventorySlotContents(var5, var7);
            } else if (!this.thePlayer.inventory.addItemStackToInventory(var7)) {
               this.thePlayer.dropPlayerItemWithRandomChoice(var7, false);
            }
         }
      }

   }
}
