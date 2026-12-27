package net.minecraft.entity.monster;

import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFindEntityNearestPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityGhast extends EntityFlying implements IMob {
   public int explosionStrength = 1;
   public static final long eb = 244464612160831493L;

   public EntityGhast(World var1) {
      super(var1);
      this.setSize(4.0F, 4.0F);
      this.isImmuneToFire = true;
      this.experienceValue = (int)eb;
      this.moveHelper = new EntityGhast$GhastMoveHelper(this);
      this.tasks.addTask(5, new EntityGhast$AIRandomFly(this));
      this.tasks.addTask(7, new EntityGhast$AILookAround(this));
      this.tasks.addTask(7, new EntityGhast$AIFireballAttack(this));
      this.targetTasks.addTask(1, new EntityAIFindEntityNearestPlayer(this));
   }

   public boolean isAttacking() {
      return this.dataWatcher.getWatchableObjectByte(16) != 0;
   }

   public void setAttacking(boolean var1) {
      this.dataWatcher.updateObject(16, (byte)(var1 ? 1 : 0));
   }

   public int getFireballStrength() {
      return this.explosionStrength;
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote && this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL) {
         this.setDead();
      }

   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else if ("fireball".equals(var1.getDamageType()) && var1.getEntity() instanceof EntityPlayer) {
         super.attackEntityFrom(var1, 1000.0F);
         ((EntityPlayer)var1.getEntity()).triggerAchievement(AchievementList.ghast);
         return true;
      } else {
         return super.attackEntityFrom(var1, var2);
      }
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10.0F);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)100.0F);
   }

   public String getLivingSound() {
      return "mob.ghast.moan";
   }

   public String getHurtSound() {
      return "mob.ghast.scream";
   }

   public String getDeathSound() {
      return "mob.ghast.death";
   }

   public Item getDropItem() {
      return Items.gunpowder;
   }

   public void dropFewItems(boolean var1, int var2) {
      int var4 = this.rand.nextInt(2) + this.rand.nextInt(1 + var2);

      for(int var5 = 0; var5 < var4; ++var5) {
         this.dropItem(Items.ghast_tear, 1);
      }

      var4 = this.rand.nextInt(3) + this.rand.nextInt(1 + var2);

      for(int var7 = 0; var7 < var4; ++var7) {
         this.dropItem(Items.gunpowder, 1);
      }

   }

   public float getSoundVolume() {
      return 10.0F;
   }

   public boolean getCanSpawnHere() {
      return this.rand.nextInt(20) == 0 && super.getCanSpawnHere() && this.worldObj.getDifficulty() != EnumDifficulty.PEACEFUL;
   }

   public int getMaxSpawnedInChunk() {
      return 1;
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setInteger("ExplosionPower", this.explosionStrength);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      if (var1.hasKey("ExplosionPower", 99)) {
         this.explosionStrength = var1.getInteger("ExplosionPower");
      }

   }

   public float getEyeHeight() {
      return 2.6F;
   }
}
