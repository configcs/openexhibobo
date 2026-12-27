package net.minecraft.entity.ai;

import java.util.Random;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityAIFleeSun extends EntityAIBase {
   public EntityCreature theCreature;
   public double shelterX;
   public double shelterY;
   public double shelterZ;
   public double movementSpeed;
   public World theWorld;

   public EntityAIFleeSun(EntityCreature var1, double var2) {
      this.theCreature = var1;
      this.movementSpeed = var2;
      this.theWorld = var1.worldObj;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      if (!this.theWorld.b()) {
         return false;
      } else if (!this.theCreature.isBurning()) {
         return false;
      } else if (!this.theWorld.canSeeSky(new BlockPos(this.theCreature.posX, this.theCreature.getEntityBoundingBox().minY, this.theCreature.posZ))) {
         return false;
      } else {
         Vec3 var1 = this.findPossibleShelter();
         if (var1 == null) {
            return false;
         } else {
            this.shelterX = var1.xCoord;
            this.shelterY = var1.yCoord;
            this.shelterZ = var1.zCoord;
            return true;
         }
      }
   }

   public boolean continueExecuting() {
      return !this.theCreature.getNavigator().noPath();
   }

   public void startExecuting() {
      this.theCreature.getNavigator().tryMoveToXYZ(this.shelterX, this.shelterY, this.shelterZ, this.movementSpeed);
   }

   public Vec3 findPossibleShelter() {
      Random var2 = this.theCreature.getRNG();
      BlockPos var3 = new BlockPos(this.theCreature.posX, this.theCreature.getEntityBoundingBox().minY, this.theCreature.posZ);

      for(int var4 = 0; var4 < 10; ++var4) {
         BlockPos var5 = var3.add(var2.nextInt(20) - 10, var2.nextInt(6) - 3, var2.nextInt(20) - 10);
         if (!this.theWorld.canSeeSky(var5) && this.theCreature.getBlockPathWeight(var5) < 0.0F) {
            return new Vec3((double)var5.getX(), (double)var5.getY(), (double)var5.getZ());
         }
      }

      return null;
   }
}
