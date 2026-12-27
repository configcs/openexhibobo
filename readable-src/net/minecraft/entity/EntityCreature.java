package net.minecraft.entity;

import java.util.UUID;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public abstract class EntityCreature extends EntityLiving {
   public static final UUID FLEEING_SPEED_MODIFIER_UUID = UUID.fromString("E199AD21-BA8A-4C53-8D13-6182D5C69D3A");
   public static final AttributeModifier FLEEING_SPEED_MODIFIER;
   public BlockPos homePosition;
   public float maximumHomeDistance;
   public EntityAIBase aiBase;
   public boolean isMovementAITaskSet;

   public EntityCreature(World var1) {
      super(var1);
      this.homePosition = BlockPos.ORIGIN;
      this.maximumHomeDistance = -1.0F;
      this.aiBase = new EntityAIMoveTowardsRestriction(this, (double)1.0F);
   }

   public float getBlockPathWeight(BlockPos var1) {
      return 0.0F;
   }

   public boolean getCanSpawnHere() {
      return super.getCanSpawnHere() && this.getBlockPathWeight(new BlockPos(this.posX, this.getEntityBoundingBox().minY, this.posZ)) >= 0.0F;
   }

   public boolean hasPath() {
      return !this.navigator.noPath();
   }

   public boolean isWithinHomeDistanceCurrentPosition() {
      return this.isWithinHomeDistanceFromPosition(new BlockPos(this));
   }

   public boolean isWithinHomeDistanceFromPosition(BlockPos var1) {
      return this.maximumHomeDistance == -1.0F ? true : this.homePosition.distanceSq(var1) < (double)(this.maximumHomeDistance * this.maximumHomeDistance);
   }

   public void setHomePosAndDistance(BlockPos var1, int var2) {
      this.homePosition = var1;
      this.maximumHomeDistance = (float)var2;
   }

   public BlockPos getHomePosition() {
      return this.homePosition;
   }

   public float getMaximumHomeDistance() {
      return this.maximumHomeDistance;
   }

   public void detachHome() {
      this.maximumHomeDistance = -1.0F;
   }

   public boolean hasHome() {
      return this.maximumHomeDistance != -1.0F;
   }

   public void updateLeashedState() {
      super.updateLeashedState();
      if (this.getLeashed() && this.getLeashedToEntity() != null && this.getLeashedToEntity().worldObj == this.worldObj) {
         Entity var2 = this.getLeashedToEntity();
         this.setHomePosAndDistance(new BlockPos((int)var2.posX, (int)var2.posY, (int)var2.posZ), 5);
         float var3 = this.getDistanceToEntity(var2);
         if (this instanceof EntityTameable && ((EntityTameable)this)._w()) {
            if (var3 > 10.0F) {
               this.clearLeashed(true, true);
            }

            return;
         }

         if (!this.isMovementAITaskSet) {
            this.tasks.addTask(2, this.aiBase);
            if (this.getNavigator() instanceof PathNavigateGround) {
               ((PathNavigateGround)this.getNavigator()).setAvoidsWater(false);
            }

            this.isMovementAITaskSet = true;
         }

         this.X(var3);
         if (var3 > 4.0F) {
            this.getNavigator().tryMoveToEntityLiving(var2, (double)1.0F);
         }

         if (var3 > 6.0F) {
            double var4 = (var2.posX - this.posX) / (double)var3;
            double var6 = (var2.posY - this.posY) / (double)var3;
            double var8 = (var2.posZ - this.posZ) / (double)var3;
            this.motionX += var4 * Math.abs(var4) * 0.4;
            this.motionY += var6 * Math.abs(var6) * 0.4;
            this.motionZ += var8 * Math.abs(var8) * 0.4;
         }

         if (var3 > 10.0F) {
            this.clearLeashed(true, true);
         }
      } else if (!this.getLeashed() && this.isMovementAITaskSet) {
         this.isMovementAITaskSet = false;
         this.tasks.removeTask(this.aiBase);
         if (this.getNavigator() instanceof PathNavigateGround) {
            ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
         }

         this.detachHome();
      }

   }

   public void X(float var1) {
   }

   static {
      FLEEING_SPEED_MODIFIER = (new AttributeModifier(FLEEING_SPEED_MODIFIER_UUID, "Fleeing speed bonus", (double)2.0F, 2)).setSaved(false);
   }
}
