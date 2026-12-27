package net.minecraft.entity.monster;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class EntityBlaze$AIFireballAttack extends EntityAIBase {
   public EntityBlaze blaze;
   public int h;
   public int M;

   public EntityBlaze$AIFireballAttack(EntityBlaze var1) {
      this.blaze = var1;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      EntityLivingBase var1 = this.blaze.getAttackTarget();
      return var1 != null && var1.isEntityAlive();
   }

   public void startExecuting() {
      this.h = 0;
   }

   public void resetTask() {
      this.blaze.setOnFire(false);
   }

   public void updateTask() {
      --this.M;
      EntityLivingBase var2 = this.blaze.getAttackTarget();
      double var3 = this.blaze.getDistanceSqToEntity(var2);
      if (var3 < (double)4.0F) {
         if (this.M <= 0) {
            this.M = 20;
            this.blaze.attackEntityAsMob(var2);
         }

         this.blaze.getMoveHelper().setMoveTo(var2.posX, var2.posY, var2.posZ, (double)1.0F);
      } else if (var3 < (double)256.0F) {
         double var5 = var2.posX - this.blaze.posX;
         double var7 = var2.getEntityBoundingBox().minY + (double)(var2.height / 2.0F) - (this.blaze.posY + (double)(this.blaze.height / 2.0F));
         double var9 = var2.posZ - this.blaze.posZ;
         if (this.M <= 0) {
            ++this.h;
            if (this.h == 1) {
               this.M = 60;
               this.blaze.setOnFire(true);
            } else if (this.h <= 4) {
               this.M = 6;
            } else {
               this.M = 100;
               this.h = 0;
               this.blaze.setOnFire(false);
            }

            if (this.h > 1) {
               float var11 = MathHelper.sqrt_float(MathHelper.sqrt_double(var3)) * 0.5F;
               this.blaze.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1009, new BlockPos((int)this.blaze.posX, (int)this.blaze.posY, (int)this.blaze.posZ), 0);

               for(int var12 = 0; var12 < 1; ++var12) {
                  EntitySmallFireball var13 = new EntitySmallFireball(this.blaze.worldObj, this.blaze, var5 + this.blaze.getRNG().nextGaussian() * (double)var11, var7, var9 + this.blaze.getRNG().nextGaussian() * (double)var11);
                  var13.posY = this.blaze.posY + (double)(this.blaze.height / 2.0F) + (double)0.5F;
                  this.blaze.worldObj.spawnEntityInWorld(var13);
               }
            }
         }

         this.blaze.getLookHelper().setLookPositionWithEntity(var2, 10.0F, 10.0F);
      } else {
         this.blaze.getNavigator().clearPathEntity();
         this.blaze.getMoveHelper().setMoveTo(var2.posX, var2.posY, var2.posZ, (double)1.0F);
      }

      super.updateTask();
   }
}
