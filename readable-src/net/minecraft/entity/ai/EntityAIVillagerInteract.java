package net.minecraft.entity.ai;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

public class EntityAIVillagerInteract extends EntityAIWatchClosest2 {
   public int interactionDelay;
   public EntityVillager villager;
   public static final long a = 221327485898326026L;

   public EntityAIVillagerInteract(EntityVillager var1) {
      super(var1, EntityVillager.class, 3.0F, 0.02F);
      this.villager = var1;
   }

   public void startExecuting() {
      super.startExecuting();
      if (this.villager.canAbondonItems() && this.closestEntity instanceof EntityVillager && ((EntityVillager)this.closestEntity).Al()) {
         this.interactionDelay = (int)a;
      } else {
         this.interactionDelay = 0;
      }

   }

   public void updateTask() {
      super.updateTask();
      if (this.interactionDelay > 0) {
         --this.interactionDelay;
         if (this.interactionDelay == 0) {
            InventoryBasic var2 = this.villager.getVillagerInventory();

            for(int var3 = 0; var3 < var2.getSizeInventory(); ++var3) {
               ItemStack var4 = var2.getStackInSlot(var3);
               ItemStack var5 = null;
               if (var4 != null) {
                  Item var6 = var4.getItem();
                  if ((var6 == Items.bread || var6 == Items.potato || var6 == Items.carrot) && var4.stackSize > 3) {
                     int var13 = var4.stackSize / 2;
                     var4.stackSize -= var13;
                     var5 = new ItemStack(var6, var13, var4.getMetadata());
                  } else if (var6 == Items.wheat && var4.stackSize > 5) {
                     int var7 = var4.stackSize / 2 / 3 * 3;
                     int var8 = var7 / 3;
                     var4.stackSize -= var7;
                     var5 = new ItemStack(Items.bread, var8, 0);
                  }

                  if (var4.stackSize <= 0) {
                     var2.setInventorySlotContents(var3, (ItemStack)null);
                  }
               }

               if (var5 != null) {
                  double var12 = this.villager.posY - (double)0.3F + (double)this.villager.getEyeHeight();
                  EntityItem var14 = new EntityItem(this.villager.worldObj, this.villager.posX, var12, this.villager.posZ, var5);
                  float var9 = 0.3F;
                  float var10 = this.villager.rotationYawHead;
                  float var11 = this.villager.rotationPitch;
                  var14.motionX = (double)(-MathHelper.sin(var10 / 180.0F * (float)Math.PI) * MathHelper.cos(var11 / 180.0F * (float)Math.PI) * var9);
                  var14.motionZ = (double)(MathHelper.cos(var10 / 180.0F * (float)Math.PI) * MathHelper.cos(var11 / 180.0F * (float)Math.PI) * var9);
                  var14.motionY = (double)(-MathHelper.sin(var11 / 180.0F * (float)Math.PI) * var9 + 0.1F);
                  var14.setDefaultPickupDelay();
                  this.villager.worldObj.spawnEntityInWorld(var14);
                  break;
               }
            }
         }
      }

   }
}
