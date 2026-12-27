package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityAIFollowOwner extends EntityAIBase {
   public EntityTameable thePet;
   public EntityLivingBase theOwner;
   World theWorld;
   public double followSpeed;
   public PathNavigate petPathfinder;
   public int j;
   float maxDist;
   float minDist;
   public boolean O;
   public static final String b = "Unsupported mob type for FollowOwnerGoal";
   public static final long c = 5079714883914694666L;

   public EntityAIFollowOwner(EntityTameable var1, double var2, float var4, float var5) {
      this.thePet = var1;
      this.theWorld = var1.worldObj;
      this.followSpeed = var2;
      this.petPathfinder = var1.getNavigator();
      this.minDist = var4;
      this.maxDist = var5;
      this.setMutexBits(3);
      if (!(var1.getNavigator() instanceof PathNavigateGround)) {
         throw new IllegalArgumentException("Unsupported mob type for FollowOwnerGoal");
      }
   }

   public boolean shouldExecute() {
      EntityLivingBase var1 = this.thePet.getOwner();
      if (var1 == null) {
         return false;
      } else if (var1 instanceof EntityPlayer && ((EntityPlayer)var1).isSpectator()) {
         return false;
      } else if (this.thePet._w()) {
         return false;
      } else if (this.thePet.getDistanceSqToEntity(var1) < (double)(this.minDist * this.minDist)) {
         return false;
      } else {
         this.theOwner = var1;
         return true;
      }
   }

   public boolean continueExecuting() {
      return !this.petPathfinder.noPath() && this.thePet.getDistanceSqToEntity(this.theOwner) > (double)(this.maxDist * this.maxDist) && !this.thePet._w();
   }

   public void startExecuting() {
      this.j = 0;
      this.O = ((PathNavigateGround)this.thePet.getNavigator()).getAvoidsWater();
      ((PathNavigateGround)this.thePet.getNavigator()).setAvoidsWater(false);
   }

   public void resetTask() {
      this.theOwner = null;
      this.petPathfinder.clearPathEntity();
      ((PathNavigateGround)this.thePet.getNavigator()).setAvoidsWater(true);
   }

   public boolean N(BlockPos var1) {
      IBlockState var2 = this.theWorld.getBlockState(var1);
      Block var3 = var2.getBlock();
      return var3 == Blocks.air ? true : !var3.isFullCube();
   }

   public void updateTask() {
      this.thePet.getLookHelper().setLookPositionWithEntity(this.theOwner, 10.0F, (float)this.thePet.getVerticalFaceSpeed());
      if (!this.thePet._w() && --this.j <= 0) {
         this.j = (int)c;
         if (!this.petPathfinder.tryMoveToEntityLiving(this.theOwner, this.followSpeed) && !this.thePet.getLeashed() && this.thePet.getDistanceSqToEntity(this.theOwner) >= (double)144.0F) {
            int var2 = MathHelper.floorDouble(this.theOwner.posX) - 2;
            int var3 = MathHelper.floorDouble(this.theOwner.posZ) - 2;
            int var4 = MathHelper.floorDouble(this.theOwner.getEntityBoundingBox().minY);

            for(int var5 = 0; var5 <= 4; ++var5) {
               for(int var6 = 0; var6 <= 4; ++var6) {
                  if ((var5 < 1 || var6 < 1 || var5 > 3 || var6 > 3) && World.P(this.theWorld, new BlockPos(var2 + var5, var4 - 1, var3 + var6)) && this.N(new BlockPos(var2 + var5, var4, var3 + var6)) && this.N(new BlockPos(var2 + var5, var4 + 1, var3 + var6))) {
                     this.thePet.setLocationAndAngles((double)((float)(var2 + var5) + 0.5F), (double)var4, (double)((float)(var3 + var6) + 0.5F), this.thePet.rotationYaw, this.thePet.rotationPitch);
                     this.petPathfinder.clearPathEntity();
                     return;
                  }
               }
            }
         }
      }

   }
}
