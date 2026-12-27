package net.minecraft.entity.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBoat extends Entity {
   public boolean isBoatEmpty;
   public double speedMultiplier;
   public int boatPosRotationIncrements;
   public double LM;
   public double L0;
   public double LG;
   public double LK;
   public double LP;
   public double velocityX;
   public double velocityY;
   public double velocityZ;
   public static final long cb = -7053457359510700029L;

   public EntityBoat(World var1) {
      super(var1);
      this.isBoatEmpty = true;
      this.speedMultiplier = 0.07;
      this.preventEntitySpawning = true;
      this.setSize(1.5F, 0.6F);
   }

   public boolean canTriggerWalking() {
      return false;
   }

   public void entityInit() {
      this.dataWatcher.addObject(17, new Integer(0));
      this.dataWatcher.addObject(18, new Integer(1));
      this.dataWatcher.addObject(19, new Float(0.0F));
   }

   public AxisAlignedBB getCollisionBox(Entity var1) {
      return var1.getEntityBoundingBox();
   }

   public AxisAlignedBB getCollisionBoundingBox() {
      return this.getEntityBoundingBox();
   }

   public boolean canBePushed() {
      return true;
   }

   public EntityBoat(World var1, double var2, double var4, double var6) {
      this(var1);
      this.setPosition(var2, var4, var6);
      this.motionX = (double)0.0F;
      this.motionY = (double)0.0F;
      this.motionZ = (double)0.0F;
      this.prevPosX = var2;
      this.prevPosY = var4;
      this.prevPosZ = var6;
   }

   public double getMountedYOffset() {
      return -0.3;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else if (!this.worldObj.isRemote && !this.isDead) {
         if (this.riddenByEntity != null && this.riddenByEntity == var1.getEntity() && var1 instanceof EntityDamageSourceIndirect) {
            return false;
         } else {
            this.setForwardDirection(-this.getForwardDirection());
            this.setTimeSinceHit(10);
            this.setDamageTaken(this.getDamageTaken() + var2 * 10.0F);
            this.setBeenAttacked();
            boolean var3 = var1.getEntity() instanceof EntityPlayer && ((EntityPlayer)var1.getEntity()).capabilities.isCreativeMode;
            if (var3 || this.getDamageTaken() > 40.0F) {
               if (this.riddenByEntity != null) {
                  this.riddenByEntity.mountEntity(this);
               }

               if (!var3 && this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
                  this.dropItemWithOffset(Items.boat, 1, 0.0F);
               }

               this.setDead();
            }

            return true;
         }
      } else {
         return true;
      }
   }

   public void performHurtAnimation() {
      this.setForwardDirection(-this.getForwardDirection());
      this.setTimeSinceHit(10);
      this.setDamageTaken(this.getDamageTaken() * 11.0F);
   }

   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   public void setPositionAndRotation2(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
      if (var10 && this.riddenByEntity != null) {
         this.prevPosX = this.posX = var1;
         this.prevPosY = this.posY = var3;
         this.prevPosZ = this.posZ = var5;
         this.rotationYaw = var7;
         this.rotationPitch = var8;
         this.boatPosRotationIncrements = 0;
         this.setPosition(var1, var3, var5);
         this.motionX = this.velocityX = (double)0.0F;
         this.motionY = this.velocityY = (double)0.0F;
         this.motionZ = this.velocityZ = (double)0.0F;
      } else {
         if (this.isBoatEmpty) {
            this.boatPosRotationIncrements = var9 + 5;
         } else {
            double var12 = var1 - this.posX;
            double var14 = var3 - this.posY;
            double var16 = var5 - this.posZ;
            double var18 = var12 * var12 + var14 * var14 + var16 * var16;
            if (var18 <= (double)1.0F) {
               return;
            }

            this.boatPosRotationIncrements = (int)cb;
         }

         this.LM = var1;
         this.L0 = var3;
         this.LG = var5;
         this.LK = (double)var7;
         this.LP = (double)var8;
         this.motionX = this.velocityX;
         this.motionY = this.velocityY;
         this.motionZ = this.velocityZ;
      }

   }

   public void setVelocity(double var1, double var3, double var5) {
      this.velocityX = this.motionX = var1;
      this.velocityY = this.motionY = var3;
      this.velocityZ = this.motionZ = var5;
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.getTimeSinceHit() > 0) {
         this.setTimeSinceHit(this.getTimeSinceHit() - 1);
      }

      if (this.getDamageTaken() > 0.0F) {
         this.setDamageTaken(this.getDamageTaken() - 1.0F);
      }

      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      byte var2 = 5;
      double var3 = (double)0.0F;

      for(int var5 = 0; var5 < var2; ++var5) {
         double var6 = this.getEntityBoundingBox().minY + (this.getEntityBoundingBox().maxY - this.getEntityBoundingBox().minY) * (double)(var5 + 0) / (double)var2 - (double)0.125F;
         double var8 = this.getEntityBoundingBox().minY + (this.getEntityBoundingBox().maxY - this.getEntityBoundingBox().minY) * (double)(var5 + 1) / (double)var2 - (double)0.125F;
         AxisAlignedBB var10 = new AxisAlignedBB(this.getEntityBoundingBox().minX, var6, this.getEntityBoundingBox().minZ, this.getEntityBoundingBox().maxX, var8, this.getEntityBoundingBox().maxZ);
         if (this.worldObj.isAABBInMaterial(var10, Material.water)) {
            var3 += (double)1.0F / (double)var2;
         }
      }

      double var20 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      if (var20 > 0.2975) {
         double var7 = Math.cos((double)this.rotationYaw * Math.PI / (double)180.0F);
         double var9 = Math.sin((double)this.rotationYaw * Math.PI / (double)180.0F);

         for(int var11 = 0; (double)var11 < (double)1.0F + var20 * (double)60.0F; ++var11) {
            double var12 = (double)(this.rand.nextFloat() * 2.0F - 1.0F);
            double var14 = (double)(this.rand.nextInt(2) * 2 - 1) * 0.7;
            if (this.rand.nextBoolean()) {
               double var16 = this.posX - var7 * var12 * 0.8 + var9 * var14;
               double var18 = this.posZ - var9 * var12 * 0.8 - var7 * var14;
               this.worldObj.spawnParticle(EnumParticleTypes.WATER_SPLASH, var16, this.posY - (double)0.125F, var18, this.motionX, this.motionY, this.motionZ, new int[0]);
            } else {
               double var44 = this.posX + var7 + var9 * var12 * 0.7;
               double var45 = this.posZ + var9 - var7 * var12 * 0.7;
               this.worldObj.spawnParticle(EnumParticleTypes.WATER_SPLASH, var44, this.posY - (double)0.125F, var45, this.motionX, this.motionY, this.motionZ, new int[0]);
            }
         }
      }

      if (this.worldObj.isRemote && this.isBoatEmpty) {
         if (this.boatPosRotationIncrements > 0) {
            double var24 = this.posX + (this.LM - this.posX) / (double)this.boatPosRotationIncrements;
            double var32 = this.posY + (this.L0 - this.posY) / (double)this.boatPosRotationIncrements;
            double var37 = this.posZ + (this.LG - this.posZ) / (double)this.boatPosRotationIncrements;
            double var41 = MathHelper.wrapAngleTo180_double(this.LK - (double)this.rotationYaw);
            this.rotationYaw = (float)((double)this.rotationYaw + var41 / (double)this.boatPosRotationIncrements);
            this.rotationPitch = (float)((double)this.rotationPitch + (this.LP - (double)this.rotationPitch) / (double)this.boatPosRotationIncrements);
            --this.boatPosRotationIncrements;
            this.setPosition(var24, var32, var37);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         } else {
            double var25 = this.posX + this.motionX;
            double var33 = this.posY + this.motionY;
            double var38 = this.posZ + this.motionZ;
            this.setPosition(var25, var33, var38);
            if (this.onGround) {
               this.motionX *= (double)0.5F;
               this.motionY *= (double)0.5F;
               this.motionZ *= (double)0.5F;
            }

            this.motionX *= (double)0.99F;
            this.motionY *= (double)0.95F;
            this.motionZ *= (double)0.99F;
         }
      } else {
         if (var3 < (double)1.0F) {
            double var21 = var3 * (double)2.0F - (double)1.0F;
            this.motionY += (double)0.04F * var21;
         } else {
            if (this.motionY < (double)0.0F) {
               this.motionY /= (double)2.0F;
            }

            this.motionY += (double)0.007F;
         }

         if (this.riddenByEntity instanceof EntityLivingBase) {
            EntityLivingBase var22 = (EntityLivingBase)this.riddenByEntity;
            float var26 = this.riddenByEntity.rotationYaw + -var22.moveStrafing * 90.0F;
            this.motionX += -Math.sin((double)(var26 * (float)Math.PI / 180.0F)) * this.speedMultiplier * (double)var22.moveForward * (double)0.05F;
            this.motionZ += Math.cos((double)(var26 * (float)Math.PI / 180.0F)) * this.speedMultiplier * (double)var22.moveForward * (double)0.05F;
         }

         double var23 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (var23 > 0.35) {
            double var27 = 0.35 / var23;
            this.motionX *= var27;
            this.motionZ *= var27;
            var23 = 0.35;
         }

         if (var23 > var20 && this.speedMultiplier < 0.35) {
            this.speedMultiplier += (0.35 - this.speedMultiplier) / (double)35.0F;
            if (this.speedMultiplier > 0.35) {
               this.speedMultiplier = 0.35;
            }
         } else {
            this.speedMultiplier -= (this.speedMultiplier - 0.07) / (double)35.0F;
            if (this.speedMultiplier < 0.07) {
               this.speedMultiplier = 0.07;
            }
         }

         for(int var28 = 0; var28 < 4; ++var28) {
            int var34 = MathHelper.floorDouble(this.posX + ((double)(var28 % 2) - (double)0.5F) * 0.8);
            int var35 = MathHelper.floorDouble(this.posZ + ((double)(var28 / 2) - (double)0.5F) * 0.8);

            for(int var39 = 0; var39 < 2; ++var39) {
               int var13 = MathHelper.floorDouble(this.posY) + var39;
               BlockPos var42 = new BlockPos(var34, var13, var35);
               Block var15 = this.worldObj.getBlockState(var42).getBlock();
               if (var15 == Blocks.snow_layer) {
                  this.worldObj.setBlockToAir(var42);
                  this.isCollidedHorizontally = false;
               } else if (var15 == Blocks.waterlily) {
                  this.worldObj.destroyBlock(var42, true);
                  this.isCollidedHorizontally = false;
               }
            }
         }

         if (this.onGround) {
            this.motionX *= (double)0.5F;
            this.motionY *= (double)0.5F;
            this.motionZ *= (double)0.5F;
         }

         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         if (this.isCollidedHorizontally && var20 > 0.2975) {
            if (!this.worldObj.isRemote && !this.isDead) {
               this.setDead();
               if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
                  for(int var29 = 0; var29 < 3; ++var29) {
                     this.dropItemWithOffset(Item.getItemFromBlock(Blocks.planks), 1, 0.0F);
                  }

                  for(int var30 = 0; var30 < 2; ++var30) {
                     this.dropItemWithOffset(Items.stick, 1, 0.0F);
                  }
               }
            }
         } else {
            this.motionX *= (double)0.99F;
            this.motionY *= (double)0.95F;
            this.motionZ *= (double)0.99F;
         }

         this.rotationPitch = 0.0F;
         double var31 = (double)this.rotationYaw;
         double var36 = this.prevPosX - this.posX;
         double var40 = this.prevPosZ - this.posZ;
         if (var36 * var36 + var40 * var40 > 0.001) {
            var31 = (double)((float)(MathHelper.atan2(var40, var36) * (double)180.0F / Math.PI));
         }

         double var43 = MathHelper.wrapAngleTo180_double(var31 - (double)this.rotationYaw);
         if (var43 > (double)20.0F) {
            var43 = (double)20.0F;
         }

         if (var43 < (double)-20.0F) {
            var43 = (double)-20.0F;
         }

         this.rotationYaw = (float)((double)this.rotationYaw + var43);
         this.setRotation(this.rotationYaw, this.rotationPitch);
         if (!this.worldObj.isRemote) {
            List var17 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().p((double)0.2F, (double)0.0F, (double)0.2F));
            if (var17 != null && !var17.isEmpty()) {
               for(int var46 = 0; var46 < var17.size(); ++var46) {
                  Entity var19 = (Entity)var17.get(var46);
                  if (var19 != this.riddenByEntity && var19.canBePushed() && var19 instanceof EntityBoat) {
                     var19.applyEntityCollision(this);
                  }
               }
            }

            if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
               this.riddenByEntity = null;
            }
         }
      }

   }

   public void updateRiderPosition() {
      if (this.riddenByEntity != null) {
         double var1 = Math.cos((double)this.rotationYaw * Math.PI / (double)180.0F) * 0.4;
         double var3 = Math.sin((double)this.rotationYaw * Math.PI / (double)180.0F) * 0.4;
         this.riddenByEntity.setPosition(this.posX + var1, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset(), this.posZ + var3);
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
   }

   public boolean interactFirst(EntityPlayer var1) {
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityPlayer && this.riddenByEntity != var1) {
         return true;
      } else {
         if (!this.worldObj.isRemote) {
            var1.mountEntity(this);
         }

         return true;
      }
   }

   public void updateFallState(double var1, boolean var3, Block var4, BlockPos var5) {
      if (var3) {
         if (!(this.fallDistance > 3.0F)) {
            return;
         }

         this.fall(this.fallDistance, 1.0F);
         if (!this.worldObj.isRemote && !this.isDead) {
            this.setDead();
            if (this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
               int var7 = 0;
               if (var7 < 3) {
                  this.dropItemWithOffset(Item.getItemFromBlock(Blocks.planks), 1, 0.0F);
                  ++var7;
               }

               var7 = 0;
               if (var7 < 2) {
                  this.dropItemWithOffset(Items.stick, 1, 0.0F);
                  ++var7;
               }
            }
         }

         this.fallDistance = 0.0F;
      }

      if (this.worldObj.getBlockState((new BlockPos(this)).down()).getBlock().getMaterial() != Material.water && var1 < (double)0.0F) {
         this.fallDistance = (float)((double)this.fallDistance - var1);
      }

   }

   public void setDamageTaken(float var1) {
      this.dataWatcher.updateObject(19, var1);
   }

   public float getDamageTaken() {
      return this.dataWatcher.getWatchableObjectFloat(19);
   }

   public void setTimeSinceHit(int var1) {
      this.dataWatcher.updateObject(17, var1);
   }

   public int getTimeSinceHit() {
      return this.dataWatcher.getWatchableObjectInt(17);
   }

   public void setForwardDirection(int var1) {
      this.dataWatcher.updateObject(18, var1);
   }

   public int getForwardDirection() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   public void setIsBoatEmpty(boolean var1) {
      this.isBoatEmpty = var1;
   }
}
