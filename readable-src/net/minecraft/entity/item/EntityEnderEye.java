package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityEnderEye extends Entity {
   public double targetX;
   public double targetY;
   public double targetZ;
   public int despawnTimer;
   public boolean shatterOrDrop;
   public static final long bb = -447120316134588176L;

   public EntityEnderEye(World var1) {
      super(var1);
      this.setSize(0.25F, 0.25F);
   }

   public void entityInit() {
   }

   public boolean isInRangeToRenderDist(double var1) {
      double var3 = this.getEntityBoundingBox().getAverageEdgeLength() * (double)4.0F;
      if (Double.isNaN(var3)) {
         var3 = (double)4.0F;
      }

      var3 *= (double)64.0F;
      return var1 < var3 * var3;
   }

   public EntityEnderEye(World var1, double var2, double var4, double var6) {
      super(var1);
      this.despawnTimer = 0;
      this.setSize(0.25F, 0.25F);
      this.setPosition(var2, var4, var6);
   }

   public void moveTowards(BlockPos var1) {
      double var3 = (double)var1.getX();
      int var5 = var1.getY();
      double var6 = (double)var1.getZ();
      double var8 = var3 - this.posX;
      double var10 = var6 - this.posZ;
      float var12 = MathHelper.sqrt_double(var8 * var8 + var10 * var10);
      if (var12 > 12.0F) {
         this.targetX = this.posX + var8 / (double)var12 * (double)12.0F;
         this.targetZ = this.posZ + var10 / (double)var12 * (double)12.0F;
         this.targetY = this.posY + (double)8.0F;
      }

      this.targetX = var3;
      this.targetY = (double)var5;
      this.targetZ = var6;
      this.despawnTimer = 0;
      this.shatterOrDrop = this.rand.nextInt(5) > 0;
   }

   public void setVelocity(double var1, double var3, double var5) {
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var7 = MathHelper.sqrt_double(var1 * var1 + var5 * var5);
         this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(var1, var5) * (double)180.0F / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(var3, (double)var7) * (double)180.0F / Math.PI);
      }

   }

   public void onUpdate() {
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      super.onUpdate();
      this.posX += this.motionX;
      this.posY += this.motionY;
      this.posZ += this.motionZ;
      float var2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * (double)180.0F / Math.PI);

      for(this.rotationPitch = (float)(MathHelper.atan2(this.motionY, (double)var2) * (double)180.0F / Math.PI); this.rotationPitch - this.prevRotationPitch < -180.0F; this.prevRotationPitch -= 360.0F) {
      }

      while(this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while(this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while(this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
      if (!this.worldObj.isRemote) {
         double var3 = this.targetX - this.posX;
         double var5 = this.targetZ - this.posZ;
         float var7 = (float)Math.sqrt(var3 * var3 + var5 * var5);
         float var8 = (float)MathHelper.atan2(var5, var3);
         double var9 = (double)var2 + (double)(var7 - var2) * 0.0025;
         if (var7 < 1.0F) {
            var9 *= 0.8;
            this.motionY *= 0.8;
         }

         this.motionX = Math.cos((double)var8) * var9;
         this.motionZ = Math.sin((double)var8) * var9;
         if (this.posY < this.targetY) {
            this.motionY += ((double)1.0F - this.motionY) * (double)0.015F;
         } else {
            this.motionY += ((double)-1.0F - this.motionY) * (double)0.015F;
         }
      }

      float var11 = 0.25F;
      if (this.isInWater()) {
         for(int var4 = 0; var4 < 4; ++var4) {
            this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX - this.motionX * (double)var11, this.posY - this.motionY * (double)var11, this.posZ - this.motionZ * (double)var11, this.motionX, this.motionY, this.motionZ, new int[0]);
         }
      } else {
         this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, this.posX - this.motionX * (double)var11 + this.rand.nextDouble() * 0.6 - 0.3, this.posY - this.motionY * (double)var11 - (double)0.5F, this.posZ - this.motionZ * (double)var11 + this.rand.nextDouble() * 0.6 - 0.3, this.motionX, this.motionY, this.motionZ, new int[0]);
      }

      if (!this.worldObj.isRemote) {
         this.setPosition(this.posX, this.posY, this.posZ);
         ++this.despawnTimer;
         if (this.despawnTimer > 80 && !this.worldObj.isRemote) {
            this.setDead();
            if (this.shatterOrDrop) {
               this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.posX, this.posY, this.posZ, new ItemStack(Items.ender_eye)));
            } else {
               this.worldObj.playAuxSFX(2003, new BlockPos(this), 0);
            }
         }
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
   }

   public float getBrightness(float var1) {
      return 1.0F;
   }

   public int getBrightnessForRender(float var1) {
      return (int)bb;
   }

   public boolean canAttackWithItem() {
      return false;
   }
}
