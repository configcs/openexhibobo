package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;

public class EntityAIFollowGolem extends EntityAIBase {
   public EntityVillager theVillager;
   public EntityIronGolem theGolem;
   public int takeGolemRoseTick;
   public boolean tookGolemRose;

   public EntityAIFollowGolem(EntityVillager var1) {
      this.theVillager = var1;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (this.theVillager.getGrowingAge() >= 0) {
         return false;
      } else if (!this.theVillager.worldObj.b()) {
         return false;
      } else {
         List var2 = this.theVillager.worldObj.getEntitiesWithinAABB(EntityIronGolem.class, this.theVillager.getEntityBoundingBox().p((double)6.0F, (double)2.0F, (double)6.0F));
         if (var2.isEmpty()) {
            return false;
         } else {
            for(EntityIronGolem var4 : client.util.DecompilerRuntime.<EntityIronGolem>asIterable(var2)) {
               if (var4.getHoldRoseTick() > 0) {
                  this.theGolem = var4;
                  break;
               }
            }

            return this.theGolem != null;
         }
      }
   }

   public boolean continueExecuting() {
      return this.theGolem.getHoldRoseTick() > 0;
   }

   public void startExecuting() {
      this.takeGolemRoseTick = this.theVillager.getRNG().nextInt(320);
      this.tookGolemRose = false;
      this.theGolem.getNavigator().clearPathEntity();
   }

   public void resetTask() {
      this.theGolem = null;
      this.theVillager.getNavigator().clearPathEntity();
   }

   public void updateTask() {
      this.theVillager.getLookHelper().setLookPositionWithEntity(this.theGolem, 30.0F, 30.0F);
      if (this.theGolem.getHoldRoseTick() == this.takeGolemRoseTick) {
         this.theVillager.getNavigator().tryMoveToEntityLiving(this.theGolem, (double)0.5F);
         this.tookGolemRose = true;
      }

      if (this.tookGolemRose && this.theVillager.getDistanceSqToEntity(this.theGolem) < (double)4.0F) {
         this.theGolem.setHoldingRose(false);
         this.theVillager.getNavigator().clearPathEntity();
      }

   }
}
