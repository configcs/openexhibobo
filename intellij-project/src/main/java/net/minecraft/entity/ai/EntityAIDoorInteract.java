package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos;

public abstract class EntityAIDoorInteract extends EntityAIBase {
   public EntityLiving theEntity;
   public BlockPos doorPosition;
   public BlockDoor doorBlock;
   boolean hasStoppedDoorInteraction;
   float entityPositionX;
   float entityPositionZ;
   public static final String a = "Unsupported mob type for DoorInteractGoal";

   public EntityAIDoorInteract(EntityLiving var1) {
      this.doorPosition = BlockPos.ORIGIN;
      this.theEntity = var1;
      if (!(var1.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob type for DoorInteractGoal");
      }
   }

   public boolean shouldExecute() {
      if (!this.theEntity.isCollidedHorizontally) {
         return false;
      } else {
         PathNavigateGround var2 = (PathNavigateGround)this.theEntity.getNavigator();
         PathEntity var3 = var2.getPath();
         if (var3 != null && !var3.isFinished() && var2.O()) {
            for(int var4 = 0; var4 < Math.min(var3.getCurrentPathIndex() + 2, var3.getCurrentPathLength()); ++var4) {
               PathPoint var5 = var3.getPathPointFromIndex(var4);
               this.doorPosition = new BlockPos(var5.xCoord, var5.yCoord + 1, var5.zCoord);
               if (this.theEntity.getDistanceSq((double)this.doorPosition.getX(), this.theEntity.posY, (double)this.doorPosition.getZ()) <= (double)2.25F) {
                  this.doorBlock = this.getBlockDoor(this.doorPosition);
                  if (this.doorBlock != null) {
                     return true;
                  }
               }
            }

            this.doorPosition = (new BlockPos(this.theEntity)).up();
            this.doorBlock = this.getBlockDoor(this.doorPosition);
            return this.doorBlock != null;
         } else {
            return false;
         }
      }
   }

   public boolean continueExecuting() {
      return !this.hasStoppedDoorInteraction;
   }

   public void startExecuting() {
      this.hasStoppedDoorInteraction = false;
      this.entityPositionX = (float)((double)((float)this.doorPosition.getX() + 0.5F) - this.theEntity.posX);
      this.entityPositionZ = (float)((double)((float)this.doorPosition.getZ() + 0.5F) - this.theEntity.posZ);
   }

   public void updateTask() {
      float var1 = (float)((double)((float)this.doorPosition.getX() + 0.5F) - this.theEntity.posX);
      float var2 = (float)((double)((float)this.doorPosition.getZ() + 0.5F) - this.theEntity.posZ);
      float var3 = this.entityPositionX * var1 + this.entityPositionZ * var2;
      if (var3 < 0.0F) {
         this.hasStoppedDoorInteraction = true;
      }

   }

   public BlockDoor getBlockDoor(BlockPos var1) {
      Block var2 = this.theEntity.worldObj.getBlockState(var1).getBlock();
      return var2 instanceof BlockDoor && var2.getMaterial() == Material.wood ? (BlockDoor)var2 : null;
   }
}
