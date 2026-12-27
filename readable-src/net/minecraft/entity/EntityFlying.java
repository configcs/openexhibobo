package net.minecraft.entity;

import net.minecraft.block.Block;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityFlying extends EntityLiving {
   public EntityFlying(World var1) {
      super(var1);
   }

   public void fall(float var1, float var2) {
   }

   public void updateFallState(double var1, boolean var3, Block var4, BlockPos var5) {
   }

   public void moveEntityWithHeading(float var1, float var2) {
      if (this.isInWater()) {
         this.moveFlying(var1, var2, 0.02F);
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= (double)0.8F;
         this.motionY *= (double)0.8F;
         this.motionZ *= (double)0.8F;
      } else if (this.isInLava()) {
         this.moveFlying(var1, var2, 0.02F);
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= (double)0.5F;
         this.motionY *= (double)0.5F;
         this.motionZ *= (double)0.5F;
      } else {
         float var4 = 0.91F;
         if (this.onGround) {
            var4 = this.worldObj.getBlockState(new BlockPos(MathHelper.floorDouble(this.posX), MathHelper.floorDouble(this.getEntityBoundingBox().minY) - 1, MathHelper.floorDouble(this.posZ))).getBlock().slipperiness * 0.91F;
         }

         float var5 = 0.16277136F / (var4 * var4 * var4);
         this.moveFlying(var1, var2, this.onGround ? 0.1F * var5 : 0.02F);
         var4 = 0.91F;
         if (this.onGround) {
            var4 = this.worldObj.getBlockState(new BlockPos(MathHelper.floorDouble(this.posX), MathHelper.floorDouble(this.getEntityBoundingBox().minY) - 1, MathHelper.floorDouble(this.posZ))).getBlock().slipperiness * 0.91F;
         }

         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= (double)var4;
         this.motionY *= (double)var4;
         this.motionZ *= (double)var4;
      }

      this.q9 = this.limbSwingAmount;
      double var10 = this.posX - this.prevPosX;
      double var6 = this.posZ - this.prevPosZ;
      float var8 = MathHelper.sqrt_double(var10 * var10 + var6 * var6) * 4.0F;
      if (var8 > 1.0F) {
         var8 = 1.0F;
      }

      this.limbSwingAmount += (var8 - this.limbSwingAmount) * 0.4F;
      this.limbSwing += this.limbSwingAmount;
   }

   public boolean isOnLadder() {
      return false;
   }
}
