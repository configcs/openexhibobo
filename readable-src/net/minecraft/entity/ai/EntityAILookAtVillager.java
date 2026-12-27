package net.minecraft.entity.ai;

import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;

public class EntityAILookAtVillager extends EntityAIBase {
   public EntityIronGolem theGolem;
   public EntityVillager theVillager;
   public int lookTime;
   public static final long a = 4944016010672865680L;

   public EntityAILookAtVillager(EntityIronGolem var1) {
      this.theGolem = var1;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      if (!this.theGolem.worldObj.b()) {
         return false;
      } else if (this.theGolem.getRNG().nextInt(8000) != 0) {
         return false;
      } else {
         this.theVillager = (EntityVillager)this.theGolem.worldObj.findNearestEntityWithinAABB(EntityVillager.class, this.theGolem.getEntityBoundingBox().p((double)6.0F, (double)2.0F, (double)6.0F), this.theGolem);
         return this.theVillager != null;
      }
   }

   public boolean continueExecuting() {
      return this.lookTime > 0;
   }

   public void startExecuting() {
      this.lookTime = (int)a;
      this.theGolem.setHoldingRose(true);
   }

   public void resetTask() {
      this.theGolem.setHoldingRose(false);
      this.theVillager = null;
   }

   public void updateTask() {
      this.theGolem.getLookHelper().setLookPositionWithEntity(this.theVillager, 30.0F, 30.0F);
      --this.lookTime;
   }
}
