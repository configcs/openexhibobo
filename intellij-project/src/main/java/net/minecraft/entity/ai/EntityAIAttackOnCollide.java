package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityAIAttackOnCollide extends EntityAIBase {
   World worldObj;
   public EntityCreature attacker;
   int v;
   double speedTowardsTarget;
   boolean longMemory;
   PathEntity entityPathEntity;
   Class classTarget;
   public int delayCounter;
   public double targetX;
   public double targetY;
   public double targetZ;
   public static final long a = 6664508076122439700L;

   public EntityAIAttackOnCollide(EntityCreature var1, Class var2, double var3, boolean var5) {
      this(var1, var3, var5);
      this.classTarget = var2;
   }

   public EntityAIAttackOnCollide(EntityCreature var1, double var2, boolean var4) {
      this.attacker = var1;
      this.worldObj = var1.worldObj;
      this.speedTowardsTarget = var2;
      this.longMemory = var4;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      EntityLivingBase var1 = this.attacker.getAttackTarget();
      if (var1 == null) {
         return false;
      } else if (!var1.isEntityAlive()) {
         return false;
      } else if (this.classTarget != null && !this.classTarget.isAssignableFrom(var1.getClass())) {
         return false;
      } else {
         this.entityPathEntity = this.attacker.getNavigator().getPathToEntityLiving(var1);
         return this.entityPathEntity != null;
      }
   }

   public boolean continueExecuting() {
      EntityLivingBase var1 = this.attacker.getAttackTarget();
      return var1 == null ? false : (!var1.isEntityAlive() ? false : (!this.longMemory ? !this.attacker.getNavigator().noPath() : this.attacker.isWithinHomeDistanceFromPosition(new BlockPos(var1))));
   }

   public void startExecuting() {
      this.attacker.getNavigator().setPath(this.entityPathEntity, this.speedTowardsTarget);
      this.delayCounter = 0;
   }

   public void resetTask() {
      this.attacker.getNavigator().clearPathEntity();
   }

   public void updateTask() {
      EntityLivingBase var2 = this.attacker.getAttackTarget();
      this.attacker.getLookHelper().setLookPositionWithEntity(var2, 30.0F, 30.0F);
      double var3 = this.attacker.getDistanceSq(var2.posX, var2.getEntityBoundingBox().minY, var2.posZ);
      double var5 = this.n(var2);
      --this.delayCounter;
      if ((this.longMemory || this.attacker.getEntitySenses().canSee(var2)) && this.delayCounter <= 0 && (this.targetX == (double)0.0F && this.targetY == (double)0.0F && this.targetZ == (double)0.0F || var2.getDistanceSq(this.targetX, this.targetY, this.targetZ) >= (double)1.0F || this.attacker.getRNG().nextFloat() < 0.05F)) {
         this.targetX = var2.posX;
         this.targetY = var2.getEntityBoundingBox().minY;
         this.targetZ = var2.posZ;
         this.delayCounter = 4 + this.attacker.getRNG().nextInt(7);
         if (var3 > (double)1024.0F) {
            this.delayCounter += 10;
         } else if (var3 > (double)256.0F) {
            this.delayCounter += 5;
         }

         if (!this.attacker.getNavigator().tryMoveToEntityLiving(var2, this.speedTowardsTarget)) {
            this.delayCounter += 15;
         }
      }

      this.v = Math.max(this.v - 1, 0);
      if (var3 <= var5 && this.v <= 0) {
         this.v = (int)a;
         if (this.attacker.getHeldItem() != null) {
            this.attacker.swingItem();
         }

         this.attacker.attackEntityAsMob(var2);
      }

   }

   public double n(EntityLivingBase var1) {
      return (double)(this.attacker.width * 2.0F * this.attacker.width * 2.0F + var1.width);
   }
}
