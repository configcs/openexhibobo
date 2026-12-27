package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.Vec3;

public class EntityAIPlay extends EntityAIBase {
   public EntityVillager villagerObj;
   public EntityLivingBase targetVillager;
   public double speed;
   public int playTime;
   public static final long a = -4102996431260875800L;

   public EntityAIPlay(EntityVillager var1, double var2) {
      this.villagerObj = var1;
      this.speed = var2;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      if (this.villagerObj.getGrowingAge() >= 0) {
         return false;
      } else if (this.villagerObj.getRNG().nextInt(400) != 0) {
         return false;
      } else {
         List var2 = this.villagerObj.worldObj.getEntitiesWithinAABB(EntityVillager.class, this.villagerObj.getEntityBoundingBox().p((double)6.0F, (double)3.0F, (double)6.0F));
         double var3 = Double.MAX_VALUE;

         for(EntityVillager var6 : client.util.DecompilerRuntime.<EntityVillager>asIterable(var2)) {
            if (var6 != this.villagerObj && !var6.Af() && var6.getGrowingAge() < 0) {
               double var7 = var6.getDistanceSqToEntity(this.villagerObj);
               if (var7 <= var3) {
                  var3 = var7;
                  this.targetVillager = var6;
               }
            }
         }

         if (this.targetVillager == null) {
            Vec3 var9 = RandomPositionGenerator.findRandomTarget(this.villagerObj, 16, 3);
            if (var9 == null) {
               return false;
            }
         }

         return true;
      }
   }

   public boolean continueExecuting() {
      return this.playTime > 0;
   }

   public void startExecuting() {
      if (this.targetVillager != null) {
         this.villagerObj.F(true);
      }

      this.playTime = (int)a;
   }

   public void resetTask() {
      this.villagerObj.F(false);
      this.targetVillager = null;
   }

   public void updateTask() {
      --this.playTime;
      if (this.targetVillager != null) {
         if (this.villagerObj.getDistanceSqToEntity(this.targetVillager) > (double)4.0F) {
            this.villagerObj.getNavigator().tryMoveToEntityLiving(this.targetVillager, this.speed);
         }
      } else if (this.villagerObj.getNavigator().noPath()) {
         Vec3 var2 = RandomPositionGenerator.findRandomTarget(this.villagerObj, 16, 3);
         if (var2 == null) {
            return;
         }

         this.villagerObj.getNavigator().tryMoveToXYZ(var2.xCoord, var2.yCoord, var2.zCoord, this.speed);
      }

   }
}
