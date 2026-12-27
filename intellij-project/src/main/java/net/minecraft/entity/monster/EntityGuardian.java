package net.minecraft.entity.monster;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFishFood$FishType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateSwimmer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraft.world.World;

public class EntityGuardian extends EntityMob {
   public float ao;
   public float aG;
   public float aC;
   public float aW;
   public float aa;
   public EntityLivingBase targetedEntity;
   public int ai;
   public boolean aX;
   public EntityAIWander wander;
   public static final long fb = -987365272853676022L;

   public EntityGuardian(World var1) {
      super(var1);
      this.experienceValue = (int)fb;
      this.setSize(0.85F, 0.85F);
      this.tasks.addTask(4, new EntityGuardian$AIGuardianAttack(this));
      EntityAIMoveTowardsRestriction var2;
      this.tasks.addTask(5, var2 = new EntityAIMoveTowardsRestriction(this, (double)1.0F));
      this.tasks.addTask(7, this.wander = new EntityAIWander(this, (double)1.0F, 80));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityGuardian.class, 12.0F, 0.01F));
      this.tasks.addTask(9, new EntityAILookIdle(this));
      this.wander.setMutexBits(3);
      var2.setMutexBits(3);
      this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 10, true, false, new EntityGuardian$GuardianTargetSelector(this)));
      this.moveHelper = new EntityGuardian$GuardianMoveHelper(this);
      this.aG = this.ao = this.rand.nextFloat();
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)6.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.5F);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)16.0F);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)30.0F);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      this.setElder(var1.getBoolean("Elder"));
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setBoolean("Elder", this.isElder());
   }

   public PathNavigate getNewNavigator(World var1) {
      return new PathNavigateSwimmer(this, var1);
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
      this.dataWatcher.addObject(17, 0);
   }

   public boolean isSyncedFlagSet(int var1) {
      return (this.dataWatcher.getWatchableObjectInt(16) & var1) != 0;
   }

   public void setSyncedFlag(int var1, boolean var2) {
      int var4 = this.dataWatcher.getWatchableObjectInt(16);
      if (var2) {
         this.dataWatcher.updateObject(16, var4 | var1);
      } else {
         this.dataWatcher.updateObject(16, var4 & ~var1);
      }

   }

   public boolean oO() {
      return this.isSyncedFlagSet(2);
   }

   public void G(boolean var1) {
      this.setSyncedFlag(2, var1);
   }

   public int U_int() {
      return this.isElder() ? 60 : 80;
   }

   public boolean isElder() {
      return this.isSyncedFlagSet(4);
   }

   public void setElder(boolean var1) {
      this.setSyncedFlag(4, var1);
      if (var1) {
         this.setSize(1.9975F, 1.9975F);
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.3F);
         this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)8.0F);
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)80.0F);
         this.enablePersistence();
         this.wander.setExecutionChance(400);
      }

   }

   public void setElder() {
      this.setElder(true);
      this.aa = this.aW = 1.0F;
   }

   public void setTargetedEntity(int var1) {
      this.dataWatcher.updateObject(17, var1);
   }

   public boolean hasTargetedEntity() {
      return this.dataWatcher.getWatchableObjectInt(17) != 0;
   }

   public EntityLivingBase getTargetedEntity() {
      if (!this.hasTargetedEntity()) {
         return null;
      } else if (this.worldObj.isRemote) {
         if (this.targetedEntity != null) {
            return this.targetedEntity;
         } else {
            Entity var1 = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(17));
            if (var1 instanceof EntityLivingBase) {
               this.targetedEntity = (EntityLivingBase)var1;
               return this.targetedEntity;
            } else {
               return null;
            }
         }
      } else {
         return this.getAttackTarget();
      }
   }

   public void onDataWatcherUpdate(int var1) {
      super.onDataWatcherUpdate(var1);
      if (var1 == 16) {
         if (this.isElder() && this.width < 1.0F) {
            this.setSize(1.9975F, 1.9975F);
         }
      } else if (var1 == 17) {
         this.ai = 0;
         this.targetedEntity = null;
      }

   }

   public int getTalkInterval() {
      return 160;
   }

   public String getLivingSound() {
      return !this.isInWater() ? "mob.guardian.land.idle" : (this.isElder() ? "mob.guardian.elder.idle" : "mob.guardian.idle");
   }

   public String getHurtSound() {
      return !this.isInWater() ? "mob.guardian.land.hit" : (this.isElder() ? "mob.guardian.elder.hit" : "mob.guardian.hit");
   }

   public String getDeathSound() {
      return !this.isInWater() ? "mob.guardian.land.death" : (this.isElder() ? "mob.guardian.elder.death" : "mob.guardian.death");
   }

   public boolean canTriggerWalking() {
      return false;
   }

   public float getEyeHeight() {
      return this.height * 0.5F;
   }

   public float getBlockPathWeight(BlockPos var1) {
      return this.worldObj.getBlockState(var1).getBlock().getMaterial() == Material.water ? 10.0F + this.worldObj.getLightBrightness(var1) - 0.5F : super.getBlockPathWeight(var1);
   }

   public void onLivingUpdate() {
      if (this.worldObj.isRemote) {
         this.aG = this.ao;
         if (!this.isInWater()) {
            this.aC = 2.0F;
            if (this.motionY > (double)0.0F && this.aX && !this.isSilent()) {
               this.worldObj.playSound(this.posX, this.posY, this.posZ, "mob.guardian.flop", 1.0F, 1.0F, false);
            }

            this.aX = this.motionY < (double)0.0F && this.worldObj.isBlockNormalCube((new BlockPos(this)).down(), false);
         } else if (this.oO()) {
            if (this.aC < 0.5F) {
               this.aC = 4.0F;
            } else {
               this.aC += (0.5F - this.aC) * 0.1F;
            }
         } else {
            this.aC += (0.125F - this.aC) * 0.2F;
         }

         this.ao += this.aC;
         this.aa = this.aW;
         if (!this.isInWater()) {
            this.aW = this.rand.nextFloat();
         } else if (this.oO()) {
            this.aW += (0.0F - this.aW) * 0.25F;
         } else {
            this.aW += (1.0F - this.aW) * 0.06F;
         }

         if (this.oO() && this.isInWater()) {
            Vec3 var2 = this.getLook(0.0F);

            for(int var3 = 0; var3 < 2; ++var3) {
               this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + (this.rand.nextDouble() - (double)0.5F) * (double)this.width - var2.xCoord * (double)1.5F, this.posY + this.rand.nextDouble() * (double)this.height - var2.yCoord * (double)1.5F, this.posZ + (this.rand.nextDouble() - (double)0.5F) * (double)this.width - var2.zCoord * (double)1.5F, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }
         }

         if (this.hasTargetedEntity()) {
            if (this.ai < this.U_int()) {
               ++this.ai;
            }

            EntityLivingBase var15 = this.getTargetedEntity();
            if (var15 != null) {
               this.getLookHelper().setLookPositionWithEntity(var15, 90.0F, 90.0F);
               this.getLookHelper().onUpdateLook();
               double var16 = (double)this.I(0.0F);
               double var5 = var15.posX - this.posX;
               double var7 = var15.posY + (double)(var15.height * 0.5F) - (this.posY + (double)this.getEyeHeight());
               double var9 = var15.posZ - this.posZ;
               double var11 = Math.sqrt(var5 * var5 + var7 * var7 + var9 * var9);
               var5 /= var11;
               var7 /= var11;
               var9 /= var11;
               double var13 = this.rand.nextDouble();

               while(var13 < var11) {
                  var13 += 1.8 - var16 + this.rand.nextDouble() * (1.7 - var16);
                  this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX + var5 * var13, this.posY + var7 * var13 + (double)this.getEyeHeight(), this.posZ + var9 * var13, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
               }
            }
         }
      }

      if (this.inWater) {
         this.setAir(300);
      } else if (this.onGround) {
         this.motionY += (double)0.5F;
         this.motionX += (double)((this.rand.nextFloat() * 2.0F - 1.0F) * 0.4F);
         this.motionZ += (double)((this.rand.nextFloat() * 2.0F - 1.0F) * 0.4F);
         this.rotationYaw = this.rand.nextFloat() * 360.0F;
         this.onGround = false;
         this.isAirBorne = true;
      }

      if (this.hasTargetedEntity()) {
         this.rotationYaw = this.rotationYawHead;
      }

      super.onLivingUpdate();
   }

   public float C(float var1) {
      return this.aG + (this.ao - this.aG) * var1;
   }

   public float v(float var1) {
      return this.aa + (this.aW - this.aa) * var1;
   }

   public float I(float var1) {
      return ((float)this.ai + var1) / (float)this.U_int();
   }

   public void updateAITasks() {
      super.updateAITasks();
      if (this.isElder()) {
         boolean var2 = true;
         boolean var3 = true;
         boolean var4 = true;
         boolean var5 = true;
         if ((this.ticksExisted + this.getEntityId()) % 1200 == 0) {
            Potion var6 = Potion.digSlowdown;

            for(EntityPlayerMP var8 : client.util.DecompilerRuntime.<EntityPlayerMP>asIterable(this.worldObj.getPlayers(EntityPlayerMP.class, new EntityGuardian$1(this)))) {
               if (!var8.isPotionActive(var6) || var8.getActivePotionEffect(var6).getAmplifier() < 2 || var8.getActivePotionEffect(var6).getDuration() < 1200) {
                  var8.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(10, 0.0F));
                  var8.addPotionEffect(new PotionEffect(var6.id, 6000, 2));
               }
            }
         }

         if (!this.hasHome()) {
            this.setHomePosAndDistance(new BlockPos(this), 16);
         }
      }

   }

   public void dropFewItems(boolean var1, int var2) {
      int var4 = this.rand.nextInt(3) + this.rand.nextInt(var2 + 1);
      if (var4 > 0) {
         this.entityDropItem(new ItemStack(Items.prismarine_shard, var4, 0), 1.0F);
      }

      if (this.rand.nextInt(3 + var2) > 1) {
         this.entityDropItem(new ItemStack(Items.fish, 1, ItemFishFood$FishType.COD.getMetadata()), 1.0F);
      } else if (this.rand.nextInt(3 + var2) > 1) {
         this.entityDropItem(new ItemStack(Items.prismarine_crystals, 1, 0), 1.0F);
      }

      if (var1 && this.isElder()) {
         this.entityDropItem(new ItemStack(Blocks.sponge, 1, 1), 1.0F);
      }

   }

   public void addRandomDrop() {
      ItemStack var1 = ((WeightedRandomFishable)WeightedRandom.getRandomItem(this.rand, EntityFishHook.B())).getItemStack(this.rand);
      this.entityDropItem(var1, 1.0F);
   }

   public boolean isValidLightLevel() {
      return true;
   }

   public boolean isNotColliding() {
      return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this) && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty();
   }

   public boolean getCanSpawnHere() {
      return (this.rand.nextInt(20) == 0 || !this.worldObj.canBlockSeeSky(new BlockPos(this))) && super.getCanSpawnHere();
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (!this.oO() && !var1.O() && var1.getSourceOfDamage() instanceof EntityLivingBase) {
         EntityLivingBase var3 = (EntityLivingBase)var1.getSourceOfDamage();
         if (!var1.G()) {
            var3.attackEntityFrom(DamageSource.causeThornsDamage(this), 2.0F);
            var3.playSound("damage.thorns", 0.5F, 1.0F);
         }
      }

      this.wander.makeUpdate();
      return super.attackEntityFrom(var1, var2);
   }

   public int getVerticalFaceSpeed() {
      return 180;
   }

   public void moveEntityWithHeading(float var1, float var2) {
      if (this.isServerWorld()) {
         if (this.isInWater()) {
            this.moveFlying(var1, var2, 0.1F);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= (double)0.9F;
            this.motionY *= (double)0.9F;
            this.motionZ *= (double)0.9F;
            if (!this.oO() && this.getAttackTarget() == null) {
               this.motionY -= 0.005;
            }
         } else {
            super.moveEntityWithHeading(var1, var2);
         }
      } else {
         super.moveEntityWithHeading(var1, var2);
      }

   }
}
