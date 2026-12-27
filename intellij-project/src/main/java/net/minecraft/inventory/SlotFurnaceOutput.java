package net.minecraft.inventory;

import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.MathHelper;

public class SlotFurnaceOutput extends Slot {
   public EntityPlayer thePlayer;
   public int U;

   public SlotFurnaceOutput(EntityPlayer var1, IInventory var2, int var3, int var4, int var5) {
      super(var2, var3, var4, var5);
      this.thePlayer = var1;
   }

   public boolean isItemValid(ItemStack var1) {
      return false;
   }

   public ItemStack decrStackSize(int var1) {
      if (this.getHasStack()) {
         this.U += Math.min(var1, this.getStack().stackSize);
      }

      return super.decrStackSize(var1);
   }

   public void onPickupFromSlot(EntityPlayer var1, ItemStack var2) {
      this.onCrafting(var2);
      super.onPickupFromSlot(var1, var2);
   }

   public void onCrafting(ItemStack var1, int var2) {
      this.U += var2;
      this.onCrafting(var1);
   }

   public void onCrafting(ItemStack var1) {
      var1.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.U);
      if (!this.thePlayer.worldObj.isRemote) {
         int var3 = this.U;
         float var4 = FurnaceRecipes.instance().getSmeltingExperience(var1);
         if (var4 == 0.0F) {
            var3 = 0;
         } else if (var4 < 1.0F) {
            int var5 = MathHelper.floorFloat((float)var3 * var4);
            if (var5 < MathHelper.ceilFloat((float)var3 * var4) && Math.random() < (double)((float)var3 * var4 - (float)var5)) {
               ++var5;
            }

            var3 = var5;
         }

         while(var3 > 0) {
            int var6 = EntityXPOrb.getXPSplit(var3);
            var3 -= var6;
            this.thePlayer.worldObj.spawnEntityInWorld(new EntityXPOrb(this.thePlayer.worldObj, this.thePlayer.posX, this.thePlayer.posY + (double)0.5F, this.thePlayer.posZ + (double)0.5F, var6));
         }
      }

      this.U = 0;
      if (var1.getItem() == Items.iron_ingot) {
         this.thePlayer.triggerAchievement(AchievementList.z);
      }

      if (var1.getItem() == Items.cooked_fish) {
         this.thePlayer.triggerAchievement(AchievementList.F);
      }

   }
}
