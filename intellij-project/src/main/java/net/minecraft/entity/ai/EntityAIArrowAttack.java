package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.util.MathHelper;

public class EntityAIArrowAttack extends EntityAIBase {
   public final EntityLiving entityHost;
   public final IRangedAttackMob rangedAttackEntityHost;
   public EntityLivingBase attackTarget;
   public int rangedAttackTime;
   public double entityMoveSpeed;
   public int h;
   public int B;
   public int u;
   public float O;
   public float maxAttackDistance;
   public static final String a = "ArrowAttackGoal requires Mob implements RangedAttackMob";

   public EntityAIArrowAttack(IRangedAttackMob var1, double var2, int var4, float var5) {
      this(var1, var2, var4, var4, var5);
   }

   public EntityAIArrowAttack(IRangedAttackMob var1, double var2, int var4, int var5, float var6) {
      this.rangedAttackTime = -1;
      if (!(var1 instanceof EntityLivingBase)) {
         throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
      } else {
         this.rangedAttackEntityHost = var1;
         this.entityHost = (EntityLiving)var1;
         this.entityMoveSpeed = var2;
         this.B = var4;
         this.u = var5;
         this.O = var6;
         this.maxAttackDistance = var6 * var6;
         this.setMutexBits(3);
      }
   }

   public boolean shouldExecute() {
      EntityLivingBase var1 = this.entityHost.getAttackTarget();
      if (var1 == null) {
         return false;
      } else {
         this.attackTarget = var1;
         return true;
      }
   }

   public boolean continueExecuting() {
      return this.shouldExecute() || !this.entityHost.getNavigator().noPath();
   }

   public void resetTask() {
      this.attackTarget = null;
      this.h = 0;
      this.rangedAttackTime = -1;
   }

   public void updateTask() {
      double var2 = this.entityHost.getDistanceSq(this.attackTarget.posX, this.attackTarget.getEntityBoundingBox().minY, this.attackTarget.posZ);
      boolean var4 = this.entityHost.getEntitySenses().canSee(this.attackTarget);
      if (var4) {
         ++this.h;
      } else {
         this.h = 0;
      }

      if (var2 <= (double)this.maxAttackDistance && this.h >= 20) {
         this.entityHost.getNavigator().clearPathEntity();
      } else {
         this.entityHost.getNavigator().tryMoveToEntityLiving(this.attackTarget, this.entityMoveSpeed);
      }

      this.entityHost.getLookHelper().setLookPositionWithEntity(this.attackTarget, 30.0F, 30.0F);
      if (--this.rangedAttackTime == 0) {
         if (var2 > (double)this.maxAttackDistance || !var4) {
            return;
         }

         float var5 = MathHelper.sqrt_double(var2) / this.O;
         float var6 = MathHelper.clamp_float(var5, 0.1F, 1.0F);
         this.rangedAttackEntityHost.attackEntityWithRangedAttack(this.attackTarget, var6);
         this.rangedAttackTime = MathHelper.floorFloat(var5 * (float)(this.u - this.B) + (float)this.B);
      } else if (this.rangedAttackTime < 0) {
         float var7 = MathHelper.sqrt_double(var2) / this.O;
         this.rangedAttackTime = MathHelper.floorFloat(var7 * (float)(this.u - this.B) + (float)this.B);
      }

   }
}
