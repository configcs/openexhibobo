package net.minecraft.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityAgeable extends EntityCreature {
   public int growingAge;
   public int TE;
   public int TD;
   public float ageWidth = -1.0F;
   public float ageHeight;
   public static final long lb = -1789149729016250328L;

   public EntityAgeable(World var1) {
      super(var1);
   }

   public abstract EntityAgeable createChild(EntityAgeable var1);

   public boolean interact(EntityPlayer var1) {
      ItemStack var2 = var1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.spawn_egg) {
         if (!this.worldObj.isRemote) {
            Class var3 = EntityList.getClassFromID(var2.getMetadata());
            if (var3 != null && this.getClass() == var3) {
               EntityAgeable var4 = this.createChild(this);
               if (var4 != null) {
                  var4.setGrowingAge(-24000);
                  var4.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0F, 0.0F);
                  this.worldObj.spawnEntityInWorld(var4);
                  if (var2.hasDisplayName()) {
                     var4.setCustomNameTag(var2.getDisplayName());
                  }

                  if (!var1.capabilities.isCreativeMode) {
                     --var2.stackSize;
                     if (var2.stackSize <= 0) {
                        var1.inventory.setInventorySlotContents(var1.inventory.currentItem, (ItemStack)null);
                     }
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(12, (byte)0);
   }

   public int getGrowingAge() {
      return this.worldObj.isRemote ? this.dataWatcher.getWatchableObjectByte(12) : this.growingAge;
   }

   public void v(int var1, boolean var2) {
      int var3 = this.getGrowingAge();
      int var4 = var3;
      var3 += var1 * 20;
      if (var3 > 0) {
         var3 = 0;
         if (var4 < 0) {
            this.onGrowingAdult();
         }
      }

      int var5 = var3 - var4;
      this.setGrowingAge(var3);
      if (var2) {
         this.TE += var5;
         if (this.TD == 0) {
            this.TD = (int)lb;
         }
      }

      if (this.getGrowingAge() == 0) {
         this.setGrowingAge(this.TE);
      }

   }

   public void addGrowth(int var1) {
      this.v(var1, false);
   }

   public void setGrowingAge(int var1) {
      this.dataWatcher.updateObject(12, (byte)MathHelper.clamp_int(var1, -1, 1));
      this.growingAge = var1;
      this.setScaleForAge(this.isChild());
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setInteger("Age", this.getGrowingAge());
      var1.setInteger("ForcedAge", this.TE);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      this.setGrowingAge(var1.getInteger("Age"));
      this.TE = var1.getInteger("ForcedAge");
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (this.worldObj.isRemote) {
         if (this.TD > 0) {
            if (this.TD % 4 == 0) {
               this.worldObj.spawnParticle(EnumParticleTypes.VILLAGER_HAPPY, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, this.posY + (double)0.5F + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }

            --this.TD;
         }

         this.setScaleForAge(this.isChild());
      } else {
         int var2 = this.getGrowingAge();
         if (var2 < 0) {
            ++var2;
            this.setGrowingAge(var2);
            if (var2 == 0) {
               this.onGrowingAdult();
            }
         } else if (var2 > 0) {
            --var2;
            this.setGrowingAge(var2);
         }
      }

   }

   public void onGrowingAdult() {
   }

   public boolean isChild() {
      return this.getGrowingAge() < 0;
   }

   public void setScaleForAge(boolean var1) {
      this.setScale(var1 ? 0.5F : 1.0F);
   }

   public final void setSize(float var1, float var2) {
      boolean var3 = this.ageWidth > 0.0F;
      this.ageWidth = var1;
      this.ageHeight = var2;
      if (!var3) {
         this.setScale(1.0F);
      }

   }

   public final void setScale(float var1) {
      super.setSize(this.ageWidth * var1, this.ageHeight * var1);
   }
}
