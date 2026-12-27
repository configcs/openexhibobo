package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

public class EntityAIRestrictOpenDoor extends EntityAIBase {
   public EntityCreature entityObj;
   public VillageDoorInfo frontDoor;
   public static final String a = "Unsupported mob type for RestrictOpenDoorGoal";

   public EntityAIRestrictOpenDoor(EntityCreature var1) {
      this.entityObj = var1;
      if (!(var1.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob type for RestrictOpenDoorGoal");
      }
   }

   public boolean shouldExecute() {
      if (this.entityObj.worldObj.b()) {
         return false;
      } else {
         BlockPos var1 = new BlockPos(this.entityObj);
         Village var2 = this.entityObj.worldObj.getVillageCollection().getNearestVillage(var1, 16);
         if (var2 == null) {
            return false;
         } else {
            this.frontDoor = var2.getNearestDoor(var1);
            return this.frontDoor == null ? false : (double)this.frontDoor.u(var1) < (double)2.25F;
         }
      }
   }

   public boolean continueExecuting() {
      return this.entityObj.worldObj.b() ? false : !this.frontDoor.getIsDetachedFromVillageFlag() && this.frontDoor.Y(new BlockPos(this.entityObj));
   }

   public void startExecuting() {
      ((PathNavigateGround)this.entityObj.getNavigator()).p(false);
      ((PathNavigateGround)this.entityObj.getNavigator()).M(false);
   }

   public void resetTask() {
      ((PathNavigateGround)this.entityObj.getNavigator()).p(true);
      ((PathNavigateGround)this.entityObj.getNavigator()).M(true);
      this.frontDoor = null;
   }

   public void updateTask() {
      this.frontDoor.incrementDoorOpeningRestrictionCounter();
   }
}
