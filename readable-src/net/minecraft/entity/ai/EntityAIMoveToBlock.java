package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class EntityAIMoveToBlock extends EntityAIBase {
   public final EntityCreature theEntity;
   public final double movementSpeed;
   public int runDelay;
   public int timeoutCounter;
   public int E;
   public BlockPos destinationBlock;
   public boolean isAboveDestination;
   public int searchLength;

   public EntityAIMoveToBlock(EntityCreature var1, double var2, int var4) {
      this.destinationBlock = BlockPos.ORIGIN;
      this.theEntity = var1;
      this.movementSpeed = var2;
      this.searchLength = var4;
      this.setMutexBits(5);
   }

   public boolean shouldExecute() {
      if (this.runDelay > 0) {
         --this.runDelay;
         return false;
      } else {
         this.runDelay = 200 + this.theEntity.getRNG().nextInt(200);
         return this.searchForDestination();
      }
   }

   public boolean continueExecuting() {
      return this.timeoutCounter >= -this.E && this.timeoutCounter <= 1200 && this.shouldMoveTo(this.theEntity.worldObj, this.destinationBlock);
   }

   public void startExecuting() {
      this.theEntity.getNavigator().tryMoveToXYZ((double)((float)this.destinationBlock.getX()) + (double)0.5F, (double)(this.destinationBlock.getY() + 1), (double)((float)this.destinationBlock.getZ()) + (double)0.5F, this.movementSpeed);
      this.timeoutCounter = 0;
      this.E = this.theEntity.getRNG().nextInt(this.theEntity.getRNG().nextInt(1200) + 1200) + 1200;
   }

   public void resetTask() {
   }

   public void updateTask() {
      if (this.theEntity.getDistanceSqToCenter(this.destinationBlock.up()) > (double)1.0F) {
         this.isAboveDestination = false;
         ++this.timeoutCounter;
         if (this.timeoutCounter % 40 == 0) {
            this.theEntity.getNavigator().tryMoveToXYZ((double)((float)this.destinationBlock.getX()) + (double)0.5F, (double)(this.destinationBlock.getY() + 1), (double)((float)this.destinationBlock.getZ()) + (double)0.5F, this.movementSpeed);
         }
      } else {
         this.isAboveDestination = true;
         --this.timeoutCounter;
      }

   }

   public boolean getIsAboveDestination() {
      return this.isAboveDestination;
   }

   public boolean searchForDestination() {
      int var2 = this.searchLength;
      boolean var3 = true;
      BlockPos var4 = new BlockPos(this.theEntity);

      for(int var5 = 0; var5 <= 1; var5 = var5 > 0 ? -var5 : 1 - var5) {
         for(int var6 = 0; var6 < var2; ++var6) {
            for(int var7 = 0; var7 <= var6; var7 = var7 > 0 ? -var7 : 1 - var7) {
               for(int var8 = var7 < var6 && var7 > -var6 ? var6 : 0; var8 <= var6; var8 = var8 > 0 ? -var8 : 1 - var8) {
                  BlockPos var9 = var4.add(var7, var5 - 1, var8);
                  if (this.theEntity.isWithinHomeDistanceFromPosition(var9) && this.shouldMoveTo(this.theEntity.worldObj, var9)) {
                     this.destinationBlock = var9;
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public abstract boolean shouldMoveTo(World var1, BlockPos var2);
}
