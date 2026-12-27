package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityRabbit extends EntityAnimal {
   public EntityRabbit$AIAvoidEntity aiAvoidWolves;
   public int d7 = 0;
   public int dP = 0;
   public boolean dS = false;
   public boolean dV = false;
   public int currentMoveTypeDuration = 0;
   public EntityRabbit$EnumMoveType moveType;
   public int carrotTicks;
   public EntityPlayer d2;

   public EntityRabbit(World var1) {
      super(var1);
      this.moveType = EntityRabbit$EnumMoveType.HOP;
      this.carrotTicks = 0;
      this.d2 = null;
      this.setSize(0.6F, 0.7F);
      this.jumpHelper = new EntityRabbit$RabbitJumpHelper(this, this);
      this.moveHelper = new EntityRabbit$RabbitMoveHelper(this);
      ((PathNavigateGround)this.getNavigator()).setAvoidsWater(true);
      this.navigator.setHeightRequirement(2.5F);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityRabbit$AIPanic(this, 1.33));
      this.tasks.addTask(2, new EntityAITempt(this, (double)1.0F, Items.carrot, false));
      this.tasks.addTask(2, new EntityAITempt(this, (double)1.0F, Items.golden_carrot, false));
      this.tasks.addTask(2, new EntityAITempt(this, (double)1.0F, Item.getItemFromBlock(Blocks.yellow_flower), false));
      this.tasks.addTask(3, new EntityAIMate(this, 0.8));
      this.tasks.addTask(5, new EntityRabbit$AIRaidFarm(this));
      this.tasks.addTask(5, new EntityAIWander(this, 0.6));
      this.tasks.addTask(11, new EntityAIWatchClosest(this, EntityPlayer.class, 10.0F));
      this.aiAvoidWolves = new EntityRabbit$AIAvoidEntity(this, EntityWolf.class, 16.0F, 1.33, 1.33);
      this.tasks.addTask(4, this.aiAvoidWolves);
      this.setMovementSpeed((double)0.0F);
   }

   public float getJumpUpwardsMotion() {
      return this.moveHelper.isUpdating() && this.moveHelper.getY() > this.posY + (double)0.5F ? 0.5F : this.moveType.T();
   }

   public void setMoveType(EntityRabbit$EnumMoveType var1) {
      this.moveType = var1;
   }

   public float i(float var1) {
      return this.dP == 0 ? 0.0F : ((float)this.d7 + var1) / (float)this.dP;
   }

   public void setMovementSpeed(double var1) {
      this.getNavigator().setSpeed(var1);
      this.moveHelper.setMoveTo(this.moveHelper.getX(), this.moveHelper.getY(), this.moveHelper.getZ(), var1);
   }

   public void setJumping(boolean var1, EntityRabbit$EnumMoveType var2) {
      super.setJumping(var1);
      if (!var1) {
         if (this.moveType == EntityRabbit$EnumMoveType.ATTACK) {
            this.moveType = EntityRabbit$EnumMoveType.HOP;
         }
      } else {
         this.setMovementSpeed((double)1.5F * (double)var2.l());
         this.playSound(this.getJumpingSound(), this.getSoundVolume(), ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F) * 0.8F);
      }

      this.dS = var1;
   }

   public void doMovementAction(EntityRabbit$EnumMoveType var1) {
      this.setJumping(true, var1);
      this.dP = var1.Y();
      this.d7 = 0;
   }

   public boolean WAlt() {
      return this.dS;
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(18, (byte)0);
   }

   public void updateAITasks() {
      if (this.moveHelper.getSpeed() > 0.8) {
         this.setMoveType(EntityRabbit$EnumMoveType.SPRINT);
      } else if (this.moveType != EntityRabbit$EnumMoveType.ATTACK) {
         this.setMoveType(EntityRabbit$EnumMoveType.HOP);
      }

      if (this.currentMoveTypeDuration > 0) {
         --this.currentMoveTypeDuration;
      }

      if (this.carrotTicks > 0) {
         this.carrotTicks -= this.rand.nextInt(3);
         if (this.carrotTicks < 0) {
            this.carrotTicks = 0;
         }
      }

      if (this.onGround) {
         if (!this.dV) {
            this.setJumping(false, EntityRabbit$EnumMoveType.NONE);
            this.ZS();
         }

         if (this.getRabbitType() == 99 && this.currentMoveTypeDuration == 0) {
            EntityLivingBase var2 = this.getAttackTarget();
            if (var2 != null && this.getDistanceSqToEntity(var2) < (double)16.0F) {
               this.calculateRotationYaw(var2.posX, var2.posZ);
               this.moveHelper.setMoveTo(var2.posX, var2.posY, var2.posZ, this.moveHelper.getSpeed());
               this.doMovementAction(EntityRabbit$EnumMoveType.ATTACK);
               this.dV = true;
            }
         }

         EntityRabbit$RabbitJumpHelper var5 = (EntityRabbit$RabbitJumpHelper)this.jumpHelper;
         if (!var5.H()) {
            if (this.moveHelper.isUpdating() && this.currentMoveTypeDuration == 0) {
               PathEntity var3 = this.navigator.getPath();
               Vec3 var4 = new Vec3(this.moveHelper.getX(), this.moveHelper.getY(), this.moveHelper.getZ());
               if (var3 != null && var3.getCurrentPathIndex() < var3.getCurrentPathLength()) {
                  var4 = var3.getPosition(this);
               }

               this.calculateRotationYaw(var4.xCoord, var4.zCoord);
               this.doMovementAction(this.moveType);
            }
         } else if (!var5.c()) {
            this.p();
         }
      }

      this.dV = this.onGround;
   }

   public void spawnRunningParticles() {
   }

   public void calculateRotationYaw(double var1, double var3) {
      this.rotationYaw = (float)(MathHelper.atan2(var3 - this.posZ, var1 - this.posX) * (double)180.0F / Math.PI) - 90.0F;
   }

   public void p() {
      ((EntityRabbit$RabbitJumpHelper)this.jumpHelper).R(true);
   }

   public void Z4() {
      ((EntityRabbit$RabbitJumpHelper)this.jumpHelper).R(false);
   }

   public void updateMoveTypeDuration() {
      this.currentMoveTypeDuration = this.getMoveTypeDuration();
   }

   public void ZS() {
      this.updateMoveTypeDuration();
      this.Z4();
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      if (this.d7 != this.dP) {
         if (this.d7 == 0 && !this.worldObj.isRemote) {
            this.worldObj.setEntityState(this, (byte)1);
         }

         ++this.d7;
      } else if (this.dP != 0) {
         this.d7 = 0;
         this.dP = 0;
      }

   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.3F);
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setInteger("RabbitType", this.getRabbitType());
      var1.setInteger("MoreCarrotTicks", this.carrotTicks);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      this.setRabbitType(var1.getInteger("RabbitType"));
      this.carrotTicks = var1.getInteger("MoreCarrotTicks");
   }

   public String getJumpingSound() {
      return "mob.rabbit.hop";
   }

   public String getLivingSound() {
      return "mob.rabbit.idle";
   }

   public String getHurtSound() {
      return "mob.rabbit.hurt";
   }

   public String getDeathSound() {
      return "mob.rabbit.death";
   }

   public boolean attackEntityAsMob(Entity var1) {
      if (this.getRabbitType() == 99) {
         this.playSound("mob.attack", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
         return var1.attackEntityFrom(DamageSource.causeMobDamage(this), 8.0F);
      } else {
         return var1.attackEntityFrom(DamageSource.causeMobDamage(this), 3.0F);
      }
   }

   public int getTotalArmorValue() {
      return this.getRabbitType() == 99 ? 8 : super.getTotalArmorValue();
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      return this.isEntityInvulnerable(var1) ? false : super.attackEntityFrom(var1, var2);
   }

   public void addRandomDrop() {
      this.entityDropItem(new ItemStack(Items.rabbit_foot, 1), 0.0F);
   }

   public void dropFewItems(boolean var1, int var2) {
      int var4 = this.rand.nextInt(2) + this.rand.nextInt(1 + var2);

      for(int var5 = 0; var5 < var4; ++var5) {
         this.dropItem(Items.rabbit_hide, 1);
      }

      var4 = this.rand.nextInt(2);

      for(int var7 = 0; var7 < var4; ++var7) {
         if (this.isBurning()) {
            this.dropItem(Items.cooked_rabbit, 1);
         } else {
            this.dropItem(Items.rabbit, 1);
         }
      }

   }

   public boolean isRabbitBreedingItem(Item var1) {
      return var1 == Items.carrot || var1 == Items.golden_carrot || var1 == Item.getItemFromBlock(Blocks.yellow_flower);
   }

   public EntityRabbit createChild(EntityAgeable var1) {
      EntityRabbit var2 = new EntityRabbit(this.worldObj);
      if (var1 instanceof EntityRabbit) {
         var2.setRabbitType(this.rand.nextBoolean() ? this.getRabbitType() : ((EntityRabbit)var1).getRabbitType());
      }

      return var2;
   }

   public boolean isBreedingItem(ItemStack var1) {
      return var1 != null && this.isRabbitBreedingItem(var1.getItem());
   }

   public int getRabbitType() {
      return this.dataWatcher.getWatchableObjectByte(18);
   }

   public void setRabbitType(int var1) {
      if (var1 == 99) {
         this.tasks.removeTask(this.aiAvoidWolves);
         this.tasks.addTask(4, new EntityRabbit$AIEvilAttack(this));
         this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false, new Class[0]));
         this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, true));
         this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityWolf.class, true));
         if (!this.hasCustomName()) {
            this.setCustomNameTag(StatCollector.translateToLocal("entity.KillerBunny.name"));
         }
      }

      this.dataWatcher.updateObject(18, (byte)var1);
   }

   public IEntityLivingData onInitialSpawn(DifficultyInstance var1, IEntityLivingData var2) {
      var2 = super.onInitialSpawn(var1, var2);
      int var4 = this.rand.nextInt(6);
      boolean var5 = false;
      if (var2 instanceof EntityRabbit$RabbitTypeData) {
         var4 = ((EntityRabbit$RabbitTypeData)var2).typeData;
         var5 = true;
      } else {
         var2 = new EntityRabbit$RabbitTypeData(var4);
      }

      this.setRabbitType(var4);
      if (var5) {
         this.setGrowingAge(-24000);
      }

      return var2;
   }

   public boolean isCarrotEaten() {
      return this.carrotTicks == 0;
   }

   public int getMoveTypeDuration() {
      return this.moveType.n();
   }

   public void createEatingParticles() {
      this.worldObj.spawnParticle(EnumParticleTypes.BLOCK_DUST, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, this.posY + (double)0.5F + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width, (double)0.0F, (double)0.0F, (double)0.0F, new int[]{Block.getStateId(Blocks.carrots.getStateFromMeta(7))});
      this.carrotTicks = 100;
   }

   public void handleStatusUpdate(byte var1) {
      if (var1 == 1) {
         this.createRunningParticles();
         this.dP = 10;
         this.d7 = 0;
      } else {
         super.handleStatusUpdate(var1);
      }

   }

   public EntityAgeable createChild2(EntityAgeable var1) {
      return this.createChild(var1);
   }
}
