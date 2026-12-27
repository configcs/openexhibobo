package net.minecraft.entity.projectile;

import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityPotion extends EntityThrowable {
   public ItemStack potionDamage;

   public EntityPotion(World var1) {
      super(var1);
   }

   public EntityPotion(World var1, EntityLivingBase var2, int var3) {
      this(var1, var2, new ItemStack(Items.potionitem, 1, var3));
   }

   public EntityPotion(World var1, EntityLivingBase var2, ItemStack var3) {
      super(var1, var2);
      this.potionDamage = var3;
   }

   public EntityPotion(World var1, double var2, double var4, double var6, int var8) {
      this(var1, var2, var4, var6, new ItemStack(Items.potionitem, 1, var8));
   }

   public EntityPotion(World var1, double var2, double var4, double var6, ItemStack var8) {
      super(var1, var2, var4, var6);
      this.potionDamage = var8;
   }

   public float getGravityVelocity() {
      return 0.05F;
   }

   public float getVelocity() {
      return 0.5F;
   }

   public float getInaccuracy() {
      return -20.0F;
   }

   public void setPotionDamage(int var1) {
      if (this.potionDamage == null) {
         this.potionDamage = new ItemStack(Items.potionitem, 1, 0);
      }

      this.potionDamage.setItemDamage(var1);
   }

   public int getPotionDamage() {
      if (this.potionDamage == null) {
         this.potionDamage = new ItemStack(Items.potionitem, 1, 0);
      }

      return this.potionDamage.getMetadata();
   }

   public void onImpact(MovingObjectPosition var1) {
      if (!this.worldObj.isRemote) {
         List var3 = Items.potionitem.getEffects(this.potionDamage);
         if (var3 != null && !var3.isEmpty()) {
            AxisAlignedBB var4 = this.getEntityBoundingBox().p((double)4.0F, (double)2.0F, (double)4.0F);
            List var5 = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, var4);
            if (!var5.isEmpty()) {
               Iterator var6 = var5.iterator();
               if (var6.hasNext()) {
                  EntityLivingBase var7 = (EntityLivingBase)var6.next();
                  double var8 = this.getDistanceSqToEntity(var7);
                  if (var8 < (double)16.0F) {
                     double var10 = (double)1.0F - Math.sqrt(var8) / (double)4.0F;
                     if (var7 == var1.entityHit) {
                        var10 = (double)1.0F;
                     }

                     Iterator var12 = var3.iterator();
                     if (var12.hasNext()) {
                        PotionEffect var13 = (PotionEffect)var12.next();
                        int var14 = var13.getPotionID();
                        if (Potion.potionTypes[var14].isInstant()) {
                           Potion.potionTypes[var14].affectEntity(this, this.getThrower(), var7, var13.getAmplifier(), var10);
                        }

                        int var15 = (int)(var10 * (double)var13.getDuration() + (double)0.5F);
                        if (var15 > 20) {
                           var7.addPotionEffect(new PotionEffect(var14, var15, var13.getAmplifier()));
                        }
                     }
                  }
               }
            }
         }

         this.worldObj.playAuxSFX(2002, new BlockPos(this), this.getPotionDamage());
         this.setDead();
      }

   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      if (var1.hasKey("Potion", 10)) {
         this.potionDamage = ItemStack.loadItemStackFromNBT(var1.getCompoundTag("Potion"));
      }

      this.setPotionDamage(var1.getInteger("potionValue"));
      if (this.potionDamage == null) {
         this.setDead();
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      if (this.potionDamage != null) {
         var1.setTag("Potion", this.potionDamage.writeToNBT(new NBTTagCompound()));
      }

   }
}
