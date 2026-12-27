package net.minecraft.entity.boss;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityWither extends EntityMob implements IBossDisplayData, IRangedAttackMob {
   public float[] XF = new float[2];
   public float[] XQ = new float[2];
   public float[] Xz = new float[2];
   public float[] Xm = new float[2];
   public int[] Xb = new int[2];
   public int[] XM = new int[2];
   public int blockBreakCounter;
   public static final Predicate attackEntitySelector = new EntityWither$1();

   public EntityWither(World var1) {
      super(var1);
      this.setHealth(this.getMaxHealth());
      this.setSize(0.9F, 3.5F);
      this.isImmuneToFire = true;
      ((PathNavigateGround)this.getNavigator()).setCanSwim(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIArrowAttack(this, (double)1.0F, 40, 20.0F));
      this.tasks.addTask(5, new EntityAIWander(this, (double)1.0F));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.tasks.addTask(7, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false, new Class[0]));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, false, false, attackEntitySelector));
      this.experienceValue = 50;
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(17, new Integer(0));
      this.dataWatcher.addObject(18, new Integer(0));
      this.dataWatcher.addObject(19, new Integer(0));
      this.dataWatcher.addObject(20, new Integer(0));
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      super.writeEntityToNBT(var1);
      var1.setInteger("Invul", this.getInvulTime());
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      super.readEntityFromNBT(var1);
      this.setInvulTime(var1.getInteger("Invul"));
   }

   public String getLivingSound() {
      return "mob.wither.idle";
   }

   public String getHurtSound() {
      return "mob.wither.hurt";
   }

   public String getDeathSound() {
      return "mob.wither.death";
   }

   public void onLivingUpdate() {
      this.motionY *= (double)0.6F;
      if (!this.worldObj.isRemote && this.getWatchedTargetId(0) > 0) {
         Entity var2 = this.worldObj.getEntityByID(this.getWatchedTargetId(0));
         if (var2 != null) {
            if (this.posY < var2.posY || !this.isArmored() && this.posY < var2.posY + (double)5.0F) {
               if (this.motionY < (double)0.0F) {
                  this.motionY = (double)0.0F;
               }

               this.motionY += ((double)0.5F - this.motionY) * (double)0.6F;
            }

            double var3 = var2.posX - this.posX;
            double var5 = var2.posZ - this.posZ;
            double var7 = var3 * var3 + var5 * var5;
            if (var7 > (double)9.0F) {
               double var9 = (double)MathHelper.sqrt_double(var7);
               this.motionX += (var3 / var9 * (double)0.5F - this.motionX) * (double)0.6F;
               this.motionZ += (var5 / var9 * (double)0.5F - this.motionZ) * (double)0.6F;
            }
         }
      }

      if (this.motionX * this.motionX + this.motionZ * this.motionZ > (double)0.05F) {
         this.rotationYaw = (float)MathHelper.atan2(this.motionZ, this.motionX) * (180F / (float)Math.PI) - 90.0F;
      }

      super.onLivingUpdate();
      int var21 = 0;
      if (var21 < 2) {
         this.Xm[var21] = this.XQ[var21];
         this.Xz[var21] = this.XF[var21];
         ++var21;
      }

      var21 = 0;
      if (var21 < 2) {
         int var26 = this.getWatchedTargetId(var21 + 1);
         Entity var4 = null;
         if (var26 > 0) {
            var4 = this.worldObj.getEntityByID(var26);
         }

         if (var4 != null) {
            double var32 = this.a(var21 + 1);
            double var33 = this.W(var21 + 1);
            double var34 = this.B(var21 + 1);
            double var11 = var4.posX - var32;
            double var13 = var4.posY + (double)var4.getEyeHeight() - var33;
            double var15 = var4.posZ - var34;
            double var17 = (double)MathHelper.sqrt_double(var11 * var11 + var15 * var15);
            float var19 = (float)(MathHelper.atan2(var15, var11) * (double)180.0F / Math.PI) - 90.0F;
            float var20 = (float)(-(MathHelper.atan2(var13, var17) * (double)180.0F / Math.PI));
            this.XF[var21] = this.Q(this.XF[var21], var20, 40.0F);
            this.XQ[var21] = this.Q(this.XQ[var21], var19, 10.0F);
         }

         this.XQ[var21] = this.Q(this.XQ[var21], this.renderYawOffset, 10.0F);
         ++var21;
      }

      boolean var21flag = this.isArmored();
      int var27 = 0;
      if (var27 < 3) {
         double var31 = this.a(var27);
         double var6 = this.W(var27);
         double var8 = this.B(var27);
         this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var31 + this.rand.nextGaussian() * (double)0.3F, var6 + this.rand.nextGaussian() * (double)0.3F, var8 + this.rand.nextGaussian() * (double)0.3F, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         if (var21flag && this.worldObj.rand.nextInt(4) == 0) {
            this.worldObj.spawnParticle(EnumParticleTypes.SPELL_MOB, var31 + this.rand.nextGaussian() * (double)0.3F, var6 + this.rand.nextGaussian() * (double)0.3F, var8 + this.rand.nextGaussian() * (double)0.3F, (double)0.7F, (double)0.7F, (double)0.5F, new int[0]);
         }

         ++var27;
      }

      if (this.getInvulTime() > 0) {
         var27 = 0;
         if (var27 < 3) {
            this.worldObj.spawnParticle(EnumParticleTypes.SPELL_MOB, this.posX + this.rand.nextGaussian() * (double)1.0F, this.posY + (double)(this.rand.nextFloat() * 3.3F), this.posZ + this.rand.nextGaussian() * (double)1.0F, (double)0.7F, (double)0.7F, (double)0.9F, new int[0]);
            ++var27;
         }
      }

   }

   public void updateAITasks() {
      if (this.getInvulTime() > 0) {
         int var2 = this.getInvulTime() - 1;
         if (var2 <= 0) {
            this.worldObj.newExplosion(this, this.posX, this.posY + (double)this.getEyeHeight(), this.posZ, 7.0F, false, this.worldObj.getGameRules().getBoolean("mobGriefing"));
            this.worldObj.playBroadcastSound(1013, new BlockPos(this), 0);
         }

         this.setInvulTime(var2);
         if (this.ticksExisted % 10 == 0) {
            this.heal(10.0F);
         }
      }

      super.updateAITasks();
      int var14 = 1;
      if (var14 < 3) {
         if (this.ticksExisted >= this.Xb[var14 - 1]) {
            this.Xb[var14 - 1] = this.ticksExisted + 10 + this.rand.nextInt(10);
            if (this.worldObj.getDifficulty() == EnumDifficulty.NORMAL || this.worldObj.getDifficulty() == EnumDifficulty.HARD) {
               int var3 = var14 - 1;
               int var4 = this.XM[var14 - 1];
               this.XM[var3] = this.XM[var14 - 1] + 1;
               if (var4 > 15) {
                  float var5 = 10.0F;
                  float var6 = 5.0F;
                  double var7 = MathHelper.getRandomDoubleInRange(this.rand, this.posX - (double)var5, this.posX + (double)var5);
                  double var9 = MathHelper.getRandomDoubleInRange(this.rand, this.posY - (double)var6, this.posY + (double)var6);
                  double var11 = MathHelper.getRandomDoubleInRange(this.rand, this.posZ - (double)var5, this.posZ + (double)var5);
                  this.launchWitherSkullToCoords(var14 + 1, var7, var9, var11, true);
                  this.XM[var14 - 1] = 0;
               }
            }

            int var17 = this.getWatchedTargetId(var14);
            if (var17 > 0) {
               Entity var19 = this.worldObj.getEntityByID(var17);
               if (var19 != null && var19.isEntityAlive() && this.getDistanceSqToEntity(var19) <= (double)900.0F && this.canEntityBeSeen(var19)) {
                  if (var19 instanceof EntityPlayer && ((EntityPlayer)var19).capabilities.disableDamage) {
                     this.updateWatchedTargetId(var14, 0);
                  }

                  this.launchWitherSkullToEntity(var14 + 1, (EntityLivingBase)var19);
                  this.Xb[var14 - 1] = this.ticksExisted + 40 + this.rand.nextInt(20);
                  this.XM[var14 - 1] = 0;
               }

               this.updateWatchedTargetId(var14, 0);
            }

            List var20 = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().p((double)20.0F, (double)8.0F, (double)20.0F), Predicates.and(attackEntitySelector, EntitySelectors.NOT_SPECTATING));
            int var22 = 0;
            if (var22 < 10 && !var20.isEmpty()) {
               label131: {
                  EntityLivingBase var25 = (EntityLivingBase)var20.get(this.rand.nextInt(var20.size()));
                  if (var25 != this && var25.isEntityAlive() && this.canEntityBeSeen(var25)) {
                     if (var25 instanceof EntityPlayer) {
                        if (((EntityPlayer)var25).capabilities.disableDamage) {
                           break label131;
                        }

                        this.updateWatchedTargetId(var14, var25.getEntityId());
                     }

                     this.updateWatchedTargetId(var14, var25.getEntityId());
                  }

                  var20.remove(var25);
                  ++var22;
               }
            }
         }

         ++var14;
      }

      if (this.getAttackTarget() != null) {
         this.updateWatchedTargetId(0, this.getAttackTarget().getEntityId());
      }

      this.updateWatchedTargetId(0, 0);
      if (this.blockBreakCounter > 0) {
         --this.blockBreakCounter;
         if (this.blockBreakCounter == 0 && this.worldObj.getGameRules().getBoolean("mobGriefing")) {
            var14 = MathHelper.floorDouble(this.posY);
            int var18 = MathHelper.floorDouble(this.posX);
            int var21 = MathHelper.floorDouble(this.posZ);
            boolean var24 = false;
            int var26 = -1;
            if (var26 <= 1) {
               int var28 = -1;
               if (var28 <= 1) {
                  int var8 = 0;
                  if (var8 <= 3) {
                     int var31 = var18 + var26;
                     int var10 = var14 + var8;
                     int var32 = var21 + var28;
                     BlockPos var12 = new BlockPos(var31, var10, var32);
                     Block var13 = this.worldObj.getBlockState(var12).getBlock();
                     if (var13.getMaterial() != Material.air && canDestroyBlock(var13)) {
                        var24 = this.worldObj.destroyBlock(var12, true) || var24;
                     }

                     ++var8;
                  }

                  ++var28;
               }

               ++var26;
            }

            if (var24) {
               this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1012, new BlockPos(this), 0);
            }
         }
      }

      if (this.ticksExisted % 20 == 0) {
         this.heal(1.0F);
      }

   }

   public static boolean canDestroyBlock(Block var0) {
      return var0 != Blocks.bedrock && var0 != Blocks.end_portal && var0 != Blocks.end_portal_frame && var0 != Blocks.command_block && var0 != Blocks.barrier;
   }

   public void zAlt() {
      this.setInvulTime(220);
      this.setHealth(this.getMaxHealth() / 3.0F);
   }

   public void setInWeb() {
   }

   public int getTotalArmorValue() {
      return 4;
   }

   public double a(int var1) {
      if (var1 <= 0) {
         return this.posX;
      } else {
         float var2 = (this.renderYawOffset + (float)(180 * (var1 - 1))) / 180.0F * (float)Math.PI;
         float var3 = MathHelper.cos(var2);
         return this.posX + (double)var3 * 1.3;
      }
   }

   public double W(int var1) {
      return var1 <= 0 ? this.posY + (double)3.0F : this.posY + 2.2;
   }

   public double B(int var1) {
      if (var1 <= 0) {
         return this.posZ;
      } else {
         float var2 = (this.renderYawOffset + (float)(180 * (var1 - 1))) / 180.0F * (float)Math.PI;
         float var3 = MathHelper.sin(var2);
         return this.posZ + (double)var3 * 1.3;
      }
   }

   public float Q(float var1, float var2, float var3) {
      float var4 = MathHelper.wrapAngleTo180_float(var2 - var1);
      if (var4 > var3) {
         var4 = var3;
      }

      if (var4 < -var3) {
         var4 = -var3;
      }

      return var1 + var4;
   }

   public void launchWitherSkullToEntity(int var1, EntityLivingBase var2) {
      this.launchWitherSkullToCoords(var1, var2.posX, var2.posY + (double)var2.getEyeHeight() * (double)0.5F, var2.posZ, var1 == 0 && this.rand.nextFloat() < 0.001F);
   }

   public void launchWitherSkullToCoords(int var1, double var2, double var4, double var6, boolean var8) {
      this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1014, new BlockPos(this), 0);
      double var9 = this.a(var1);
      double var11 = this.W(var1);
      double var13 = this.B(var1);
      double var15 = var2 - var9;
      double var17 = var4 - var11;
      double var19 = var6 - var13;
      EntityWitherSkull var21 = new EntityWitherSkull(this.worldObj, this, var15, var17, var19);
      if (var8) {
         var21.setInvulnerable(true);
      }

      var21.posY = var11;
      var21.posX = var9;
      var21.posZ = var13;
      this.worldObj.spawnEntityInWorld(var21);
   }

   public void attackEntityWithRangedAttack(EntityLivingBase var1, float var2) {
      this.launchWitherSkullToEntity(0, var1);
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else if (var1 != DamageSource.drown && !(var1.getEntity() instanceof EntityWither)) {
         if (this.getInvulTime() > 0 && var1 != DamageSource.outOfWorld) {
            return false;
         } else {
            if (this.isArmored()) {
               Entity var4 = var1.getSourceOfDamage();
               if (var4 instanceof EntityArrow) {
                  return false;
               }
            }

            Entity var6 = var1.getEntity();
            if (var6 != null && !(var6 instanceof EntityPlayer) && var6 instanceof EntityLivingBase && ((EntityLivingBase)var6).getCreatureAttribute() == this.getCreatureAttribute()) {
               return false;
            } else {
               if (this.blockBreakCounter <= 0) {
                  this.blockBreakCounter = 20;
               }

               int var5 = 0;
               if (var5 < this.XM.length) {
                  int[] var10000 = this.XM;
                  var10000[var5] += 3;
                  ++var5;
               }

               return super.attackEntityFrom(var1, var2);
            }
         }
      } else {
         return false;
      }
   }

   public void dropFewItems(boolean var1, int var2) {
      EntityItem var4 = this.dropItem(Items.nether_star, 1);
      if (var4 != null) {
         var4.setNoDespawn();
      }

      if (!this.worldObj.isRemote) {
         Iterator var5 = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.getEntityBoundingBox().p((double)50.0F, (double)100.0F, (double)50.0F)).iterator();
         if (var5.hasNext()) {
            EntityPlayer var6 = (EntityPlayer)var5.next();
            var6.triggerAchievement(AchievementList.killWither);
         }
      }

   }

   public void despawnEntity() {
      this.qX = 0;
   }

   public int getBrightnessForRender(float var1) {
      return 15728880;
   }

   public void fall(float var1, float var2) {
   }

   public void addPotionEffect(PotionEffect var1) {
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)300.0F);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.6F);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)40.0F);
   }

   public float Z(int var1) {
      return this.XQ[var1];
   }

   public float A(int var1) {
      return this.XF[var1];
   }

   public int getInvulTime() {
      return this.dataWatcher.getWatchableObjectInt(20);
   }

   public void setInvulTime(int var1) {
      this.dataWatcher.updateObject(20, var1);
   }

   public int getWatchedTargetId(int var1) {
      return this.dataWatcher.getWatchableObjectInt(17 + var1);
   }

   public void updateWatchedTargetId(int var1, int var2) {
      this.dataWatcher.updateObject(17 + var1, var2);
   }

   public boolean isArmored() {
      return this.getHealth() <= this.getMaxHealth() / 2.0F;
   }

   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEAD;
   }

   public void mountEntity(Entity var1) {
      this.ridingEntity = null;
   }
}
