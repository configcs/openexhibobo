package net.minecraft.entity.monster;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityBlaze extends EntityMob {
   public float heightOffset = 0.5F;
   public int heightOffsetUpdateTime;

   public EntityBlaze(World var1) {
      super(var1);
      this.isImmuneToFire = true;
      this.experienceValue = 10;
      this.tasks.addTask(4, new EntityBlaze$AIFireballAttack(this));
      this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, (double)1.0F));
      this.tasks.addTask(7, new EntityAIWander(this, (double)1.0F));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, new Class[0]));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)6.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.23F);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)48.0F);
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   public String getLivingSound() {
      return "mob.blaze.breathe";
   }

   public String getHurtSound() {
      return "mob.blaze.hit";
   }

   public String getDeathSound() {
      return "mob.blaze.death";
   }

   public int getBrightnessForRender(float var1) {
      return 15728880;
   }

   public float getBrightness(float var1) {
      return 1.0F;
   }

   public void onLivingUpdate() {
      if (!this.onGround && this.motionY < (double)0.0F) {
         this.motionY *= 0.6;
      }

      if (this.worldObj.isRemote) {
         if (this.rand.nextInt(24) == 0 && !this.isSilent()) {
            this.worldObj.playSound(this.posX + (double)0.5F, this.posY + (double)0.5F, this.posZ + (double)0.5F, "fire.fire", 1.0F + this.rand.nextFloat(), this.rand.nextFloat() * 0.7F + 0.3F, false);
         }

         for(int var2 = 0; var2 < 2; ++var2) {
            this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_LARGE, this.posX + (this.rand.nextDouble() - (double)0.5F) * (double)this.width, this.posY + this.rand.nextDouble() * (double)this.height, this.posZ + (this.rand.nextDouble() - (double)0.5F) * (double)this.width, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }
      }

      super.onLivingUpdate();
   }

   public void updateAITasks() {
      if (this.isWet()) {
         this.attackEntityFrom(DamageSource.drown, 1.0F);
      }

      --this.heightOffsetUpdateTime;
      if (this.heightOffsetUpdateTime <= 0) {
         this.heightOffsetUpdateTime = 100;
         this.heightOffset = 0.5F + (float)this.rand.nextGaussian() * 3.0F;
      }

      EntityLivingBase var1 = this.getAttackTarget();
      if (var1 != null && var1.posY + (double)var1.getEyeHeight() > this.posY + (double)this.getEyeHeight() + (double)this.heightOffset) {
         this.motionY += ((double)0.3F - this.motionY) * (double)0.3F;
         this.isAirBorne = true;
      }

      super.updateAITasks();
   }

   public void fall(float var1, float var2) {
   }

   public Item getDropItem() {
      return Items.blaze_rod;
   }

   public boolean isBurning() {
      return this.t();
   }

   public void dropFewItems(boolean var1, int var2) {
      if (var1) {
         int var4 = this.rand.nextInt(2 + var2);

         for(int var5 = 0; var5 < var4; ++var5) {
            this.dropItem(Items.blaze_rod, 1);
         }
      }

   }

   public boolean t() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setOnFire(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(16);
      if (var1) {
         var3 = (byte)(var3 | 1);
      } else {
         var3 = (byte)(var3 & -2);
      }

      this.dataWatcher.updateObject(16, var3);
   }

   public boolean isValidLightLevel() {
      return true;
   }
}
