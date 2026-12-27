package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.entity.passive.EntityAnimal;

public class EntityAIFollowParent extends EntityAIBase {
   EntityAnimal childAnimal;
   EntityAnimal parentAnimal;
   double moveSpeed;
   public int delayCounter;
   public static final long b = -2424888365808615414L;

   public EntityAIFollowParent(EntityAnimal var1, double var2) {
      this.childAnimal = var1;
      this.moveSpeed = var2;
   }

   public boolean shouldExecute() {
      if (this.childAnimal.getGrowingAge() >= 0) {
         return false;
      } else {
         List var2 = this.childAnimal.worldObj.getEntitiesWithinAABB(this.childAnimal.getClass(), this.childAnimal.getEntityBoundingBox().p((double)8.0F, (double)4.0F, (double)8.0F));
         EntityAnimal var3 = null;
         double var4 = Double.MAX_VALUE;

         for(EntityAnimal var7 : client.util.DecompilerRuntime.<EntityAnimal>asIterable(var2)) {
            if (var7.getGrowingAge() >= 0) {
               double var8 = this.childAnimal.getDistanceSqToEntity(var7);
               if (var8 <= var4) {
                  var4 = var8;
                  var3 = var7;
               }
            }
         }

         if (var3 == null) {
            return false;
         } else if (var4 < (double)9.0F) {
            return false;
         } else {
            this.parentAnimal = var3;
            return true;
         }
      }
   }

   public boolean continueExecuting() {
      if (this.childAnimal.getGrowingAge() >= 0) {
         return false;
      } else if (!this.parentAnimal.isEntityAlive()) {
         return false;
      } else {
         double var1 = this.childAnimal.getDistanceSqToEntity(this.parentAnimal);
         return var1 >= (double)9.0F && var1 <= (double)256.0F;
      }
   }

   public void startExecuting() {
      this.delayCounter = 0;
   }

   public void resetTask() {
      this.parentAnimal = null;
   }

   public void updateTask() {
      if (--this.delayCounter <= 0) {
         this.delayCounter = (int)b;
         this.childAnimal.getNavigator().tryMoveToEntityLiving(this.parentAnimal, this.moveSpeed);
      }

   }
}
