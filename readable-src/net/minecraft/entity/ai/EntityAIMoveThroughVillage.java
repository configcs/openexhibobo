package net.minecraft.entity.ai;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.EntityCreature;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

public class EntityAIMoveThroughVillage extends EntityAIBase {
   public EntityCreature theEntity;
   public double movementSpeed;
   public PathEntity entityPathNavigate;
   public VillageDoorInfo doorInfo;
   public boolean isNocturnal;
   public List doorList = Lists.newArrayList();
   public static final String a = "Unsupported mob for MoveThroughVillageGoal";
   public static final long b = 7583824112624074751L;

   public EntityAIMoveThroughVillage(EntityCreature var1, double var2, boolean var4) {
      this.theEntity = var1;
      this.movementSpeed = var2;
      this.isNocturnal = var4;
      this.setMutexBits(1);
      if (!(var1.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob for MoveThroughVillageGoal");
      }
   }

   public boolean shouldExecute() {
      this.resizeDoorList();
      if (this.isNocturnal && this.theEntity.worldObj.b()) {
         return false;
      } else {
         Village var1 = this.theEntity.worldObj.getVillageCollection().getNearestVillage(new BlockPos(this.theEntity), 0);
         if (var1 == null) {
            return false;
         } else {
            this.doorInfo = this.findNearestDoor(var1);
            if (this.doorInfo == null) {
               return false;
            } else {
               PathNavigateGround var2 = (PathNavigateGround)this.theEntity.getNavigator();
               boolean var3 = var2.O();
               var2.p(false);
               this.entityPathNavigate = var2.getPathToPos(this.doorInfo.getDoorBlockPos());
               var2.p(var3);
               if (this.entityPathNavigate != null) {
                  return true;
               } else {
                  Vec3 var4 = RandomPositionGenerator.findRandomTargetBlockTowards(this.theEntity, 10, 7, new Vec3((double)this.doorInfo.getDoorBlockPos().getX(), (double)this.doorInfo.getDoorBlockPos().getY(), (double)this.doorInfo.getDoorBlockPos().getZ()));
                  if (var4 == null) {
                     return false;
                  } else {
                     var2.p(false);
                     this.entityPathNavigate = this.theEntity.getNavigator().getPathToXYZ(var4.xCoord, var4.yCoord, var4.zCoord);
                     var2.p(var3);
                     return this.entityPathNavigate != null;
                  }
               }
            }
         }
      }
   }

   public boolean continueExecuting() {
      if (this.theEntity.getNavigator().noPath()) {
         return false;
      } else {
         float var1 = this.theEntity.width + 4.0F;
         return this.theEntity.getDistanceSq(this.doorInfo.getDoorBlockPos()) > (double)(var1 * var1);
      }
   }

   public void startExecuting() {
      this.theEntity.getNavigator().setPath(this.entityPathNavigate, this.movementSpeed);
   }

   public void resetTask() {
      if (this.theEntity.getNavigator().noPath() || this.theEntity.getDistanceSq(this.doorInfo.getDoorBlockPos()) < (double)16.0F) {
         this.doorList.add(this.doorInfo);
      }

   }

   public VillageDoorInfo findNearestDoor(Village var1) {
      VillageDoorInfo var3 = null;
      int var4 = (int)b;

      for(VillageDoorInfo var6 : client.util.DecompilerRuntime.<VillageDoorInfo>asIterable(var1.getVillageDoorInfoList())) {
         int var7 = var6.getDistanceSquared(MathHelper.floorDouble(this.theEntity.posX), MathHelper.floorDouble(this.theEntity.posY), MathHelper.floorDouble(this.theEntity.posZ));
         if (var7 < var4 && !this.doesDoorListContain(var6)) {
            var3 = var6;
            var4 = var7;
         }
      }

      return var3;
   }

   public boolean doesDoorListContain(VillageDoorInfo var1) {
      for(VillageDoorInfo var4 : client.util.DecompilerRuntime.<VillageDoorInfo>asIterable(this.doorList)) {
         if (var1.getDoorBlockPos().equals(var4.getDoorBlockPos())) {
            return true;
         }
      }

      return false;
   }

   public void resizeDoorList() {
      if (this.doorList.size() > 15) {
         this.doorList.remove(0);
      }

   }
}
