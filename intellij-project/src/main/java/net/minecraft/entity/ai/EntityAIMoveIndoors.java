package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

public class EntityAIMoveIndoors extends EntityAIBase {
   public EntityCreature entityObj;
   public VillageDoorInfo doorInfo;
   public int insidePosX = -1;
   public int insidePosZ = -1;

   public EntityAIMoveIndoors(EntityCreature var1) {
      this.entityObj = var1;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      BlockPos var1 = new BlockPos(this.entityObj);
      if ((!this.entityObj.worldObj.b() || this.entityObj.worldObj.isRaining() && !this.entityObj.worldObj.getBiomeGenForCoords(var1).canRain()) && !this.entityObj.worldObj.provider.T()) {
         if (this.entityObj.getRNG().nextInt(50) != 0) {
            return false;
         } else if (this.insidePosX != -1 && this.entityObj.getDistanceSq((double)this.insidePosX, this.entityObj.posY, (double)this.insidePosZ) < (double)4.0F) {
            return false;
         } else {
            Village var2 = this.entityObj.worldObj.getVillageCollection().getNearestVillage(var1, 14);
            if (var2 == null) {
               return false;
            } else {
               this.doorInfo = var2.getDoorInfo(var1);
               return this.doorInfo != null;
            }
         }
      } else {
         return false;
      }
   }

   public boolean continueExecuting() {
      return !this.entityObj.getNavigator().noPath();
   }

   public void startExecuting() {
      this.insidePosX = -1;
      BlockPos var2 = this.doorInfo.k();
      int var3 = var2.getX();
      int var4 = var2.getY();
      int var5 = var2.getZ();
      if (this.entityObj.getDistanceSq(var2) > (double)256.0F) {
         Vec3 var6 = RandomPositionGenerator.findRandomTargetBlockTowards(this.entityObj, 14, 3, new Vec3((double)var3 + (double)0.5F, (double)var4, (double)var5 + (double)0.5F));
         if (var6 != null) {
            this.entityObj.getNavigator().tryMoveToXYZ(var6.xCoord, var6.yCoord, var6.zCoord, (double)1.0F);
         }
      } else {
         this.entityObj.getNavigator().tryMoveToXYZ((double)var3 + (double)0.5F, (double)var4, (double)var5 + (double)0.5F, (double)1.0F);
      }

   }

   public void resetTask() {
      this.insidePosX = this.doorInfo.k().getX();
      this.insidePosZ = this.doorInfo.k().getZ();
      this.doorInfo = null;
   }
}
