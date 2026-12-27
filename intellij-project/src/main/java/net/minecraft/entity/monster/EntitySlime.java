package net.minecraft.entity.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFindEntityNearest;
import net.minecraft.entity.ai.EntityAIFindEntityNearestPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class EntitySlime extends EntityLiving implements IMob {
   public float squishAmount;
   public float squishFactor;
   public float prevSquishFactor;
   public boolean wasOnGround;
   public static final long gb = 987234911L;

   public EntitySlime(World var1) {
      super(var1);
      this.moveHelper = new EntitySlime$SlimeMoveHelper(this);
      this.tasks.addTask(1, new EntitySlime$AISlimeFloat(this));
      this.tasks.addTask(2, new EntitySlime$AISlimeAttack(this));
      this.tasks.addTask(3, new EntitySlime$AISlimeFaceRandom(this));
      this.tasks.addTask(5, new EntitySlime$AISlimeHop(this));
      this.targetTasks.addTask(1, new EntityAIFindEntityNearestPlayer(this));
      this.targetTasks.addTask(3, new EntityAIFindEntityNearest(this, EntityIronGolem.class));
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)1);
   }

   public void setSlimeSize(int var1) {
      this.dataWatcher.updateObject(16, (byte)var1);
      this.setSize(0.51000005F * (float)var1, 0.51000005F * (float)var1);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)(var1 * var1));
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)(0.2F + 0.1F * (float)var1));
      this.setHealth(this.getMaxHealth());
      this.experienceValue = var1;
   }

   public int getSlimeSize() {
      return this.dataWatcher.getWatchableObjectByte(16);
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setInteger("Size", this.getSlimeSize() - 1);
      var1.setBoolean("wasOnGround", this.wasOnGround);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      int var2 = var1.getInteger("Size");
      if (var2 < 0) {
         var2 = 0;
      }

      this.setSlimeSize(var2 + 1);
      this.wasOnGround = var1.getBoolean("wasOnGround");
   }

   public EnumParticleTypes getParticleType() {
      return EnumParticleTypes.SLIME;
   }

   public String getJumpSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   public void onUpdate() {
      if (!this.worldObj.isRemote && this.worldObj.getDifficulty() == EnumDifficulty.PEACEFUL && this.getSlimeSize() > 0) {
         this.isDead = true;
      }

      this.squishFactor += (this.squishAmount - this.squishFactor) * 0.5F;
      this.prevSquishFactor = this.squishFactor;
      super.onUpdate();
      if (this.onGround && !this.wasOnGround) {
         int var2 = this.getSlimeSize();

         for(int var3 = 0; var3 < var2 * 8; ++var3) {
            float var4 = this.rand.nextFloat() * (float)Math.PI * 2.0F;
            float var5 = this.rand.nextFloat() * 0.5F + 0.5F;
            float var6 = MathHelper.sin(var4) * (float)var2 * 0.5F * var5;
            float var7 = MathHelper.cos(var4) * (float)var2 * 0.5F * var5;
            World var8 = this.worldObj;
            EnumParticleTypes var9 = this.getParticleType();
            double var10 = this.posX + (double)var6;
            double var12 = this.posZ + (double)var7;
            var8.spawnParticle(var9, var10, this.getEntityBoundingBox().minY, var12, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         }

         if (this.u()) {
            this.playSound(this.getJumpSound(), this.getSoundVolume(), ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F) / 0.8F);
         }

         this.squishAmount = -0.5F;
      } else if (!this.onGround && this.wasOnGround) {
         this.squishAmount = 1.0F;
      }

      this.wasOnGround = this.onGround;
      this.alterSquishAmount();
   }

   public void alterSquishAmount() {
      this.squishAmount *= 0.6F;
   }

   public int getJumpDelay() {
      return this.rand.nextInt(20) + 10;
   }

   public EntitySlime createInstance() {
      return new EntitySlime(this.worldObj);
   }

   public void onDataWatcherUpdate(int var1) {
      if (var1 == 16) {
         int var2 = this.getSlimeSize();
         this.setSize(0.51000005F * (float)var2, 0.51000005F * (float)var2);
         this.rotationYaw = this.rotationYawHead;
         this.renderYawOffset = this.rotationYawHead;
         if (this.isInWater() && this.rand.nextInt(20) == 0) {
            this.resetHeight();
         }
      }

      super.onDataWatcherUpdate(var1);
   }

   public void setDead() {
      int var2 = this.getSlimeSize();
      if (!this.worldObj.isRemote && var2 > 1 && this.getHealth() <= 0.0F) {
         int var3 = 2 + this.rand.nextInt(3);

         for(int var4 = 0; var4 < var3; ++var4) {
            float var5 = ((float)(var4 % 2) - 0.5F) * (float)var2 / 4.0F;
            float var6 = ((float)(var4 / 2) - 0.5F) * (float)var2 / 4.0F;
            EntitySlime var7 = this.createInstance();
            if (this.hasCustomName()) {
               var7.setCustomNameTag(this.getCustomNameTag());
            }

            if (this.isNoDespawnRequired()) {
               var7.enablePersistence();
            }

            var7.setSlimeSize(var2 / 2);
            var7.setLocationAndAngles(this.posX + (double)var5, this.posY + (double)0.5F, this.posZ + (double)var6, this.rand.nextFloat() * 360.0F, 0.0F);
            this.worldObj.spawnEntityInWorld(var7);
         }
      }

      super.setDead();
   }

   public void applyEntityCollision(Entity var1) {
      super.applyEntityCollision(var1);
      if (var1 instanceof EntityIronGolem && this.WAlt()) {
         this.I((EntityLivingBase)var1);
      }

   }

   public void onCollideWithPlayer(EntityPlayer var1) {
      if (this.WAlt()) {
         this.I(var1);
      }

   }

   public void I(EntityLivingBase var1) {
      int var2 = this.getSlimeSize();
      if (this.canEntityBeSeen(var1) && this.getDistanceSqToEntity(var1) < 0.6 * (double)var2 * 0.6 * (double)var2 && var1.attackEntityFrom(DamageSource.causeMobDamage(this), (float)this.getAttackStrength())) {
         this.playSound("mob.attack", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
         this.applyEnchantments(this, var1);
      }

   }

   public float getEyeHeight() {
      return 0.625F * this.height;
   }

   public boolean WAlt() {
      return this.getSlimeSize() > 1;
   }

   public int getAttackStrength() {
      return this.getSlimeSize();
   }

   public String getHurtSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   public String getDeathSound() {
      return "mob.slime." + (this.getSlimeSize() > 1 ? "big" : "small");
   }

   public Item getDropItem() {
      return this.getSlimeSize() == 1 ? Items.slime_ball : null;
   }

   public boolean getCanSpawnHere() {
      BlockPos var1 = new BlockPos(MathHelper.floorDouble(this.posX), 0, MathHelper.floorDouble(this.posZ));
      Chunk var2 = this.worldObj.getChunkFromBlockCoords(var1);
      if (this.worldObj.getWorldInfo().getTerrainType() == WorldType.FLAT && this.rand.nextInt(4) != 1) {
         return false;
      } else {
         if (this.worldObj.getDifficulty() != EnumDifficulty.PEACEFUL) {
            BiomeGenBase var3 = this.worldObj.getBiomeGenForCoords(var1);
            if (var3 == BiomeGenBase.swampland && this.posY > (double)50.0F && this.posY < (double)70.0F && this.rand.nextFloat() < 0.5F && this.rand.nextFloat() < this.worldObj.getCurrentMoonPhaseFactorBody() && this.worldObj.getLightFromNeighbors(new BlockPos(this)) <= this.rand.nextInt(8)) {
               return super.getCanSpawnHere();
            }

            if (this.rand.nextInt(10) == 0 && var2.getRandomWithSeed(gb).nextInt(10) == 0 && this.posY < (double)40.0F) {
               return super.getCanSpawnHere();
            }
         }

         return false;
      }
   }

   public float getSoundVolume() {
      return 0.4F * (float)this.getSlimeSize();
   }

   public int getVerticalFaceSpeed() {
      return 0;
   }

   public boolean makesSoundOnJump() {
      return this.getSlimeSize() > 0;
   }

   public boolean u() {
      return this.getSlimeSize() > 2;
   }

   public void jump() {
      this.motionY = (double)0.42F;
      this.isAirBorne = true;
   }

   public IEntityLivingData onInitialSpawn(DifficultyInstance var1, IEntityLivingData var2) {
      int var3 = this.rand.nextInt(3);
      if (var3 < 2 && this.rand.nextFloat() < 0.5F * var1.getClampedAdditionalDifficulty()) {
         ++var3;
      }

      int var4 = 1 << var3;
      this.setSlimeSize(var4);
      return super.onInitialSpawn(var1, var2);
   }
}
