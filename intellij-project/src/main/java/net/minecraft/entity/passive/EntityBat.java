package net.minecraft.entity.passive;

import java.util.Calendar;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBat extends EntityAmbientCreature {
   public BlockPos spawnPosition;

   public EntityBat(World var1) {
      super(var1);
      this.setSize(0.5F, 0.9F);
      this.setIsBatHanging(true);
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   public float getSoundVolume() {
      return 0.1F;
   }

   public float getSoundPitch() {
      return super.getSoundPitch() * 0.95F;
   }

   public String getLivingSound() {
      return this.getIsBatHanging() && this.rand.nextInt(4) != 0 ? null : "mob.bat.idle";
   }

   public String getHurtSound() {
      return "mob.bat.hurt";
   }

   public String getDeathSound() {
      return "mob.bat.death";
   }

   public boolean canBePushed() {
      return false;
   }

   public void collideWithEntity(Entity var1) {
   }

   public void collideWithNearbyEntities() {
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)6.0F);
   }

   public boolean getIsBatHanging() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setIsBatHanging(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(16);
      if (var1) {
         this.dataWatcher.updateObject(16, (byte)(var3 | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var3 & -2));
      }

   }

   public void onUpdate() {
      super.onUpdate();
      if (this.getIsBatHanging()) {
         this.motionX = this.motionY = this.motionZ = (double)0.0F;
         this.posY = (double)MathHelper.floorDouble(this.posY) + (double)1.0F - (double)this.height;
      } else {
         this.motionY *= (double)0.6F;
      }

   }

   public void updateAITasks() {
      super.updateAITasks();
      BlockPos var2 = new BlockPos(this);
      BlockPos var3 = var2.up();
      if (this.getIsBatHanging()) {
         if (!this.worldObj.getBlockState(var3).getBlock().isNormalCube()) {
            this.setIsBatHanging(false);
            this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1015, var2, 0);
         } else {
            if (this.rand.nextInt(200) == 0) {
               this.rotationYawHead = (float)this.rand.nextInt(360);
            }

            if (this.worldObj.getClosestPlayerToEntity(this, (double)4.0F) != null) {
               this.setIsBatHanging(false);
               this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1015, var2, 0);
            }
         }
      } else {
         if (this.spawnPosition != null && (!this.worldObj.isAirBlock(this.spawnPosition) || this.spawnPosition.getY() < 1)) {
            this.spawnPosition = null;
         }

         if (this.spawnPosition == null || this.rand.nextInt(30) == 0 || this.spawnPosition.X((double)((int)this.posX), (double)((int)this.posY), (double)((int)this.posZ)) < (double)4.0F) {
            this.spawnPosition = new BlockPos((int)this.posX + this.rand.nextInt(7) - this.rand.nextInt(7), (int)this.posY + this.rand.nextInt(6) - 2, (int)this.posZ + this.rand.nextInt(7) - this.rand.nextInt(7));
         }

         double var4 = (double)this.spawnPosition.getX() + (double)0.5F - this.posX;
         double var6 = (double)this.spawnPosition.getY() + 0.1 - this.posY;
         double var8 = (double)this.spawnPosition.getZ() + (double)0.5F - this.posZ;
         this.motionX += (Math.signum(var4) * (double)0.5F - this.motionX) * (double)0.1F;
         this.motionY += (Math.signum(var6) * (double)0.7F - this.motionY) * (double)0.1F;
         this.motionZ += (Math.signum(var8) * (double)0.5F - this.motionZ) * (double)0.1F;
         float var10 = (float)(MathHelper.atan2(this.motionZ, this.motionX) * (double)180.0F / Math.PI) - 90.0F;
         float var11 = MathHelper.wrapAngleTo180_float(var10 - this.rotationYaw);
         this.moveForward = 0.5F;
         this.rotationYaw += var11;
         if (this.rand.nextInt(100) == 0 && this.worldObj.getBlockState(var3).getBlock().isNormalCube()) {
            this.setIsBatHanging(true);
         }
      }

   }

   public boolean canTriggerWalking() {
      return false;
   }

   public void fall(float var1, float var2) {
   }

   public void updateFallState(double var1, boolean var3, Block var4, BlockPos var5) {
   }

   public boolean doesEntityNotTriggerPressurePlate() {
      return true;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else {
         if (!this.worldObj.isRemote && this.getIsBatHanging()) {
            this.setIsBatHanging(false);
         }

         return super.attackEntityFrom(var1, var2);
      }
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      this.dataWatcher.updateObject(16, var1.getByte("BatFlags"));
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setByte("BatFlags", this.dataWatcher.getWatchableObjectByte(16));
   }

   public boolean getCanSpawnHere() {
      BlockPos var2 = new BlockPos(this.posX, this.getEntityBoundingBox().minY, this.posZ);
      if (var2.getY() >= this.worldObj.a()) {
         return false;
      } else {
         int var3 = this.worldObj.getLightFromNeighbors(var2);
         byte var4 = 4;
         if (this.isDateAroundHalloween(this.worldObj.getCurrentDate())) {
            var4 = 7;
         } else if (this.rand.nextBoolean()) {
            return false;
         }

         return var3 > this.rand.nextInt(var4) ? false : super.getCanSpawnHere();
      }
   }

   public boolean isDateAroundHalloween(Calendar var1) {
      return var1.get(2) + 1 == 10 && var1.get(5) >= 20 || var1.get(2) + 1 == 11 && var1.get(5) <= 3;
   }

   public float getEyeHeight() {
      return this.height / 2.0F;
   }
}
