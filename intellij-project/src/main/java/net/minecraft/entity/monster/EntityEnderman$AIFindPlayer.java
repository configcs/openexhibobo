package net.minecraft.entity.monster;

import java.util.Collections;
import java.util.List;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;

public class EntityEnderman$AIFindPlayer extends EntityAINearestAttackableTarget {
   public EntityPlayer player;
   public int F;
   public int s;
   public EntityEnderman enderman;
   public static final String a = "mob.endermen.stare";
   public static final long b = -3591745883944779771L;

   public EntityEnderman$AIFindPlayer(EntityEnderman var1) {
      super(var1, EntityPlayer.class, true);
      this.enderman = var1;
   }

   public boolean shouldExecute() {
      double var1 = this.getTargetDistance();
      List var3 = this.taskOwner.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.taskOwner.getEntityBoundingBox().p(var1, (double)4.0F, var1), this.targetEntitySelector);
      Collections.sort(var3, this.theNearestAttackableTargetSorter);
      if (var3.isEmpty()) {
         return false;
      } else {
         this.player = (EntityPlayer)var3.get(0);
         return true;
      }
   }

   public void startExecuting() {
      this.F = (int)b;
      this.s = 0;
   }

   public void resetTask() {
      this.player = null;
      this.enderman.setScreaming(false);
      IAttributeInstance var1 = this.enderman.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      var1.removeModifier(EntityEnderman.attackingSpeedBoostModifier);
      super.resetTask();
   }

   public boolean continueExecuting() {
      if (this.player != null) {
         if (!this.enderman.shouldAttackPlayer(this.player)) {
            return false;
         } else {
            this.enderman.isAggressive = true;
            this.enderman.faceEntity(this.player, 10.0F, 10.0F);
            return true;
         }
      } else {
         return super.continueExecuting();
      }
   }

   public void updateTask() {
      if (this.player != null) {
         if (--this.F <= 0) {
            this.targetEntity = this.player;
            this.player = null;
            super.startExecuting();
            this.enderman.playSound("mob.endermen.stare", 1.0F, 1.0F);
            this.enderman.setScreaming(true);
            IAttributeInstance var2 = this.enderman.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            var2.applyModifier(EntityEnderman.attackingSpeedBoostModifier);
         }
      } else {
         if (this.targetEntity != null) {
            if (this.targetEntity instanceof EntityPlayer && this.enderman.shouldAttackPlayer((EntityPlayer)this.targetEntity)) {
               if (this.targetEntity.getDistanceSqToEntity(this.enderman) < (double)16.0F) {
                  this.enderman.teleportRandomly();
               }

               this.s = 0;
            } else if (this.targetEntity.getDistanceSqToEntity(this.enderman) > (double)256.0F && this.s++ >= 30 && this.enderman.teleportToEntity(this.targetEntity)) {
               this.s = 0;
            }
         }

         super.updateTask();
      }

   }
}
