package net.minecraft.entity.boss;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class EntityDragon extends EntityLiving implements IBossDisplayData, IEntityMultiPart, IMob {
   public double targetX;
   public double targetY;
   public double targetZ;
   public double[][] ringBuffer = new double[64][3];
   public int ringBufferIndex = -1;
   public EntityDragonPart[] dragonPartArray;
   public EntityDragonPart dragonPartHead;
   public EntityDragonPart dragonPartBody;
   public EntityDragonPart Uh;
   public EntityDragonPart Ug;
   public EntityDragonPart U1;
   public EntityDragonPart UB;
   public EntityDragonPart Uv;
   public float prevAnimTime;
   public float UL;
   public boolean forceNewTarget;
   public boolean slowed;
   public Entity target;
   public int deathTicks;
   public EntityEnderCrystal healingEnderCrystal;

   public EntityDragon(World var1) {
      super(var1);
      this.dragonPartArray = new EntityDragonPart[]{this.dragonPartHead = new EntityDragonPart(this, "head", 6.0F, 6.0F), this.dragonPartBody = new EntityDragonPart(this, "body", 8.0F, 8.0F), this.Uh = new EntityDragonPart(this, "tail", 4.0F, 4.0F), this.Ug = new EntityDragonPart(this, "tail", 4.0F, 4.0F), this.U1 = new EntityDragonPart(this, "tail", 4.0F, 4.0F), this.UB = new EntityDragonPart(this, "wing", 4.0F, 4.0F), this.Uv = new EntityDragonPart(this, "wing", 4.0F, 4.0F)};
      this.setHealth(this.getMaxHealth());
      this.setSize(16.0F, 8.0F);
      this.noClip = true;
      this.isImmuneToFire = true;
      this.targetY = (double)100.0F;
      this.ignoreFrustumCheck = true;
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)200.0F);
   }

   public void entityInit() {
      super.entityInit();
   }

   public double[] getMovementOffsets(int var1, float var2) {
      if (this.getHealth() <= 0.0F) {
         var2 = 0.0F;
      }

      var2 = 1.0F - var2;
      int var3 = this.ringBufferIndex - var1 * 1 & 63;
      int var4 = this.ringBufferIndex - var1 * 1 - 1 & 63;
      double[] var5 = new double[3];
      double var6 = this.ringBuffer[var3][0];
      double var8 = MathHelper.wrapAngleTo180_double(this.ringBuffer[var4][0] - var6);
      var5[0] = var6 + var8 * (double)var2;
      var6 = this.ringBuffer[var3][1];
      var8 = this.ringBuffer[var4][1] - var6;
      var5[1] = var6 + var8 * (double)var2;
      var5[2] = this.ringBuffer[var3][2] + (this.ringBuffer[var4][2] - this.ringBuffer[var3][2]) * (double)var2;
      return var5;
   }

   public void onLivingUpdate() {
      if (this.worldObj.isRemote) {
         float var2 = MathHelper.cos(this.UL * (float)Math.PI * 2.0F);
         float var3 = MathHelper.cos(this.prevAnimTime * (float)Math.PI * 2.0F);
         if (var3 <= -0.3F && var2 >= -0.3F && !this.isSilent()) {
            this.worldObj.playSound(this.posX, this.posY, this.posZ, "mob.enderdragon.wings", 5.0F, 0.8F + this.rand.nextFloat() * 0.3F, false);
         }
      }

      this.prevAnimTime = this.UL;
      if (this.getHealth() <= 0.0F) {
         float var28 = (this.rand.nextFloat() - 0.5F) * 8.0F;
         float var31 = (this.rand.nextFloat() - 0.5F) * 4.0F;
         float var4 = (this.rand.nextFloat() - 0.5F) * 8.0F;
         this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, this.posX + (double)var28, this.posY + (double)2.0F + (double)var31, this.posZ + (double)var4, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

      this.updateDragonEnderCrystal();
      float var29 = 0.2F / (MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ) * 10.0F + 1.0F);
      var29 *= (float)Math.pow((double)2.0F, this.motionY);
      if (this.slowed) {
         this.UL += var29 * 0.5F;
      }

      this.UL += var29;
      this.rotationYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw);
      if (this.isAIDisabled()) {
         this.UL = 0.5F;
      }

      if (this.ringBufferIndex < 0) {
         int var32 = 0;
         if (var32 < this.ringBuffer.length) {
            this.ringBuffer[var32][0] = (double)this.rotationYaw;
            this.ringBuffer[var32][1] = this.posY;
            ++var32;
         }
      }

      if (++this.ringBufferIndex == this.ringBuffer.length) {
         this.ringBufferIndex = 0;
      }

      label118: {
         this.ringBuffer[this.ringBufferIndex][0] = (double)this.rotationYaw;
         this.ringBuffer[this.ringBufferIndex][1] = this.posY;
         if (this.worldObj.isRemote) {
            if (this.newPosRotationIncrements <= 0) {
               break label118;
            }

            double var34 = this.posX + (this.qt - this.posX) / (double)this.newPosRotationIncrements;
            double var5 = this.posY + (this.qD - this.posY) / (double)this.newPosRotationIncrements;
            double var7 = this.posZ + (this.q8 - this.posZ) / (double)this.newPosRotationIncrements;
            double var9 = MathHelper.wrapAngleTo180_double(this.q4 - (double)this.rotationYaw);
            this.rotationYaw = (float)((double)this.rotationYaw + var9 / (double)this.newPosRotationIncrements);
            this.rotationPitch = (float)((double)this.rotationPitch + (this.qG - (double)this.rotationPitch) / (double)this.newPosRotationIncrements);
            --this.newPosRotationIncrements;
            this.setPosition(var34, var5, var7);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         }

         double var35 = this.targetX - this.posX;
         double var38 = this.targetY - this.posY;
         double var42 = this.targetZ - this.posZ;
         double var44 = var35 * var35 + var38 * var38 + var42 * var42;
         if (this.target != null) {
            this.targetX = this.target.posX;
            this.targetZ = this.target.posZ;
            double var11 = this.targetX - this.posX;
            double var13 = this.targetZ - this.posZ;
            double var15 = Math.sqrt(var11 * var11 + var13 * var13);
            double var17 = (double)0.4F + var15 / (double)80.0F - (double)1.0F;
            if (var17 > (double)10.0F) {
               var17 = (double)10.0F;
            }

            this.targetY = this.target.getEntityBoundingBox().minY + var17;
         }

         this.targetX += this.rand.nextGaussian() * (double)2.0F;
         this.targetZ += this.rand.nextGaussian() * (double)2.0F;
         if (this.forceNewTarget || var44 < (double)100.0F || var44 > (double)22500.0F || this.isCollidedHorizontally || this.isCollidedVertically) {
            this.setNewTarget();
         }

         var38 /= (double)MathHelper.sqrt_double(var35 * var35 + var42 * var42);
         float var46 = 0.6F;
         var38 = MathHelper.clampDouble(var38, (double)(-var46), (double)var46);
         this.motionY += var38 * (double)0.1F;
         this.rotationYaw = MathHelper.wrapAngleTo180_float(this.rotationYaw);
         double var12 = (double)180.0F - MathHelper.atan2(var35, var42) * (double)180.0F / Math.PI;
         double var14 = MathHelper.wrapAngleTo180_double(var12 - (double)this.rotationYaw);
         if (var14 > (double)50.0F) {
            var14 = (double)50.0F;
         }

         if (var14 < (double)-50.0F) {
            var14 = (double)-50.0F;
         }

         Vec3 var16 = (new Vec3(this.targetX - this.posX, this.targetY - this.posY, this.targetZ - this.posZ)).normalize();
         double var54 = (double)(-MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0F));
         Vec3 var19 = (new Vec3((double)MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0F), this.motionY, var54)).normalize();
         float var20 = ((float)var19.dotProduct(var16) + 0.5F) / 1.5F;
         if (var20 < 0.0F) {
            var20 = 0.0F;
         }

         this.qy *= 0.8F;
         float var21 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ) * 1.0F + 1.0F;
         double var22 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ) * (double)1.0F + (double)1.0F;
         if (var22 > (double)40.0F) {
            var22 = (double)40.0F;
         }

         this.qy = (float)((double)this.qy + var14 * ((double)0.7F / var22 / (double)var21));
         this.rotationYaw += this.qy * 0.1F;
         float var24 = (float)((double)2.0F / (var22 + (double)1.0F));
         float var25 = 0.06F;
         this.moveFlying(0.0F, -1.0F, var25 * (var20 * var24 + (1.0F - var24)));
         if (this.slowed) {
            this.moveEntity(this.motionX * (double)0.8F, this.motionY * (double)0.8F, this.motionZ * (double)0.8F);
         }

         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         Vec3 var26 = (new Vec3(this.motionX, this.motionY, this.motionZ)).normalize();
         float var27 = ((float)var26.dotProduct(var19) + 1.0F) / 2.0F;
         var27 = 0.8F + 0.15F * var27;
         this.motionX *= (double)var27;
         this.motionZ *= (double)var27;
         this.motionY *= (double)0.91F;
      }

      this.renderYawOffset = this.rotationYaw;
      this.dragonPartHead.width = this.dragonPartHead.height = 3.0F;
      this.Uh.width = this.Uh.height = 2.0F;
      this.Ug.width = this.Ug.height = 2.0F;
      this.U1.width = this.U1.height = 2.0F;
      this.dragonPartBody.height = 3.0F;
      this.dragonPartBody.width = 5.0F;
      this.UB.height = 2.0F;
      this.UB.width = 4.0F;
      this.Uv.height = 3.0F;
      this.Uv.width = 4.0F;
      float var36 = (float)(this.getMovementOffsets(5, 1.0F)[1] - this.getMovementOffsets(10, 1.0F)[1]) * 10.0F / 180.0F * (float)Math.PI;
      float var37 = MathHelper.cos(var36);
      float var41 = -MathHelper.sin(var36);
      float var6 = this.rotationYaw * (float)Math.PI / 180.0F;
      float var43 = MathHelper.sin(var6);
      float var8 = MathHelper.cos(var6);
      this.dragonPartBody.onUpdate();
      this.dragonPartBody.setLocationAndAngles(this.posX + (double)(var43 * 0.5F), this.posY, this.posZ - (double)(var8 * 0.5F), 0.0F, 0.0F);
      this.UB.onUpdate();
      this.UB.setLocationAndAngles(this.posX + (double)(var8 * 4.5F), this.posY + (double)2.0F, this.posZ + (double)(var43 * 4.5F), 0.0F, 0.0F);
      this.Uv.onUpdate();
      this.Uv.setLocationAndAngles(this.posX - (double)(var8 * 4.5F), this.posY + (double)2.0F, this.posZ - (double)(var43 * 4.5F), 0.0F, 0.0F);
      if (!this.worldObj.isRemote && this.hurtTime == 0) {
         this.collideWithEntities(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.UB.getEntityBoundingBox().p((double)4.0F, (double)2.0F, (double)4.0F).offset((double)0.0F, (double)-2.0F, (double)0.0F)));
         this.collideWithEntities(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.Uv.getEntityBoundingBox().p((double)4.0F, (double)2.0F, (double)4.0F).offset((double)0.0F, (double)-2.0F, (double)0.0F)));
         this.attackEntitiesInList(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.dragonPartHead.getEntityBoundingBox().p((double)1.0F, (double)1.0F, (double)1.0F)));
      }

      double[] var45 = this.getMovementOffsets(5, 1.0F);
      double[] var10 = this.getMovementOffsets(0, 1.0F);
      float var47 = MathHelper.sin(this.rotationYaw * (float)Math.PI / 180.0F - this.qy * 0.01F);
      float var48 = MathHelper.cos(this.rotationYaw * (float)Math.PI / 180.0F - this.qy * 0.01F);
      this.dragonPartHead.onUpdate();
      this.dragonPartHead.setLocationAndAngles(this.posX + (double)(var47 * 5.5F * var37), this.posY + (var10[1] - var45[1]) * (double)1.0F + (double)(var41 * 5.5F), this.posZ - (double)(var48 * 5.5F * var37), 0.0F, 0.0F);
      int var49 = 0;
      if (var49 < 3) {
         EntityDragonPart var51 = null;
         if (var49 == 0) {
            var51 = this.Uh;
         }

         if (var49 == 1) {
            var51 = this.Ug;
         }

         if (var49 == 2) {
            var51 = this.U1;
         }

         double[] var52 = this.getMovementOffsets(12 + var49 * 2, 1.0F);
         float var53 = this.rotationYaw * (float)Math.PI / 180.0F + this.simplifyAngle(var52[0] - var45[0]) * (float)Math.PI / 180.0F * 1.0F;
         float var55 = MathHelper.sin(var53);
         float var18 = MathHelper.cos(var53);
         float var56 = 1.5F;
         float var57 = (float)(var49 + 1) * 2.0F;
         var51.onUpdate();
         var51.setLocationAndAngles(this.posX - (double)((var43 * var56 + var55 * var57) * var37), this.posY + (var52[1] - var45[1]) * (double)1.0F - (double)((var57 + var56) * var41) + (double)1.5F, this.posZ + (double)((var8 * var56 + var18 * var57) * var37), 0.0F, 0.0F);
         ++var49;
      }

      if (!this.worldObj.isRemote) {
         this.slowed = this.destroyBlocksInAABB(this.dragonPartHead.getEntityBoundingBox()) | this.destroyBlocksInAABB(this.dragonPartBody.getEntityBoundingBox());
      }

   }

   public void updateDragonEnderCrystal() {
      if (this.healingEnderCrystal != null) {
         if (this.healingEnderCrystal.isDead) {
            if (!this.worldObj.isRemote) {
               this.attackEntityFromPart(this.dragonPartHead, DamageSource.setExplosionSource((Explosion)null), 10.0F);
            }

            this.healingEnderCrystal = null;
         }

         if (this.ticksExisted % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.setHealth(this.getHealth() + 1.0F);
         }
      }

      if (this.rand.nextInt(10) == 0) {
         float var2 = 32.0F;
         List var3 = this.worldObj.getEntitiesWithinAABB(EntityEnderCrystal.class, this.getEntityBoundingBox().p((double)var2, (double)var2, (double)var2));
         EntityEnderCrystal var4 = null;
         double var5 = Double.MAX_VALUE;
         Iterator var7 = var3.iterator();
         if (var7.hasNext()) {
            EntityEnderCrystal var8 = (EntityEnderCrystal)var7.next();
            double var9 = var8.getDistanceSqToEntity(this);
            if (var9 < var5) {
               var4 = var8;
            }
         }

         this.healingEnderCrystal = var4;
      }

   }

   public void collideWithEntities(List var1) {
      double var3 = (this.dragonPartBody.getEntityBoundingBox().minX + this.dragonPartBody.getEntityBoundingBox().maxX) / (double)2.0F;
      double var5 = (this.dragonPartBody.getEntityBoundingBox().minZ + this.dragonPartBody.getEntityBoundingBox().maxZ) / (double)2.0F;
      Iterator var7 = var1.iterator();
      if (var7.hasNext()) {
         Entity var8 = (Entity)var7.next();
         if (var8 instanceof EntityLivingBase) {
            double var9 = var8.posX - var3;
            double var11 = var8.posZ - var5;
            double var13 = var9 * var9 + var11 * var11;
            var8.addVelocity(var9 / var13 * (double)4.0F, (double)0.2F, var11 / var13 * (double)4.0F);
         }
      }

   }

   public void attackEntitiesInList(List var1) {
      int var3 = 0;
      if (var3 < var1.size()) {
         Entity var4 = (Entity)var1.get(var3);
         if (var4 instanceof EntityLivingBase) {
            var4.attackEntityFrom(DamageSource.causeMobDamage(this), 10.0F);
            this.applyEnchantments(this, var4);
         }

         ++var3;
      }

   }

   public void setNewTarget() {
      this.forceNewTarget = false;
      ArrayList var2 = Lists.newArrayList(this.worldObj.playerEntities);
      Iterator var3 = var2.iterator();

      while(var3.hasNext()) {
         if (((EntityPlayer)var3.next()).isSpectator()) {
            var3.remove();
            break;
         }
      }

      if (this.rand.nextInt(2) == 0 && !var2.isEmpty()) {
         this.target = (Entity)var2.get(this.rand.nextInt(var2.size()));
      }

      this.targetX = (double)0.0F;
      this.targetY = (double)(70.0F + this.rand.nextFloat() * 50.0F);
      this.targetZ = (double)0.0F;
      this.targetX += (double)(this.rand.nextFloat() * 120.0F - 60.0F);
      this.targetZ += (double)(this.rand.nextFloat() * 120.0F - 60.0F);
      double var4 = this.posX - this.targetX;
      double var6 = this.posY - this.targetY;
      double var8 = this.posZ - this.targetZ;
      boolean var10 = var4 * var4 + var6 * var6 + var8 * var8 > (double)100.0F;
      if (var10) {
      }

      this.target = null;
   }

   public float simplifyAngle(double var1) {
      return (float)MathHelper.wrapAngleTo180_double(var1);
   }

   public boolean destroyBlocksInAABB(AxisAlignedBB var1) {
      int var3 = MathHelper.floorDouble(var1.minX);
      int var4 = MathHelper.floorDouble(var1.minY);
      int var5 = MathHelper.floorDouble(var1.minZ);
      int var6 = MathHelper.floorDouble(var1.maxX);
      int var7 = MathHelper.floorDouble(var1.maxY);
      int var8 = MathHelper.floorDouble(var1.maxZ);
      boolean var9 = false;
      boolean var10 = false;
      if (var3 <= var6) {
         if (var4 <= var7) {
            if (var5 <= var8) {
               BlockPos var14 = new BlockPos(var3, var4, var5);
               Block var15 = this.worldObj.getBlockState(var14).getBlock();
               if (var15.getMaterial() != Material.air) {
                  if (var15 != Blocks.barrier && var15 != Blocks.obsidian && var15 != Blocks.end_stone && var15 != Blocks.bedrock && var15 != Blocks.command_block && this.worldObj.getGameRules().getBoolean("mobGriefing")) {
                     var10 = this.worldObj.setBlockToAir(var14) || var10;
                  }

                  var9 = true;
               }

               int var13 = var5 + 1;
            }

            int var12 = var4 + 1;
         }

         int var11 = var3 + 1;
      }

      if (var10) {
         double var17 = var1.minX + (var1.maxX - var1.minX) * (double)this.rand.nextFloat();
         double var18 = var1.minY + (var1.maxY - var1.minY) * (double)this.rand.nextFloat();
         double var19 = var1.minZ + (var1.maxZ - var1.minZ) * (double)this.rand.nextFloat();
         this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, var17, var18, var19, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

      return var9;
   }

   public boolean attackEntityFromPart(EntityDragonPart var1, DamageSource var2, float var3) {
      if (var1 != this.dragonPartHead) {
         var3 = var3 / 4.0F + 1.0F;
      }

      float var4 = this.rotationYaw * (float)Math.PI / 180.0F;
      float var5 = MathHelper.sin(var4);
      float var6 = MathHelper.cos(var4);
      this.targetX = this.posX + (double)(var5 * 5.0F) + (double)((this.rand.nextFloat() - 0.5F) * 2.0F);
      this.targetY = this.posY + (double)(this.rand.nextFloat() * 3.0F) + (double)1.0F;
      this.targetZ = this.posZ - (double)(var6 * 5.0F) + (double)((this.rand.nextFloat() - 0.5F) * 2.0F);
      this.target = null;
      if (var2.getEntity() instanceof EntityPlayer || var2.G()) {
         this.attackDragonFrom(var2, var3);
      }

      return true;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (var1 instanceof EntityDamageSource && ((EntityDamageSource)var1).getIsThornsDamage()) {
         this.attackDragonFrom(var1, var2);
      }

      return false;
   }

   public boolean attackDragonFrom(DamageSource var1, float var2) {
      return super.attackEntityFrom(var1, var2);
   }

   public void onKillCommand() {
      this.setDead();
   }

   public void onDeathUpdate() {
      ++this.deathTicks;
      if (this.deathTicks >= 180 && this.deathTicks <= 200) {
         float var2 = (this.rand.nextFloat() - 0.5F) * 8.0F;
         float var3 = (this.rand.nextFloat() - 0.5F) * 4.0F;
         float var4 = (this.rand.nextFloat() - 0.5F) * 8.0F;
         this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, this.posX + (double)var2, this.posY + (double)2.0F + (double)var3, this.posZ + (double)var4, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

      boolean var5 = this.worldObj.getGameRules().getBoolean("doMobLoot");
      if (!this.worldObj.isRemote) {
         if (this.deathTicks > 150 && this.deathTicks % 5 == 0 && var5) {
            short var6 = 1000;
            if (var6 > 0) {
               int var8 = EntityXPOrb.getXPSplit(var6);
               int var10000 = var6 - var8;
               this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var8));
            }
         }

         if (this.deathTicks == 1) {
            this.worldObj.playBroadcastSound(1018, new BlockPos(this), 0);
         }
      }

      this.moveEntity((double)0.0F, (double)0.1F, (double)0.0F);
      this.renderYawOffset = this.rotationYaw += 20.0F;
      if (this.deathTicks == 200 && !this.worldObj.isRemote) {
         if (var5) {
            short var7 = 2000;
            if (var7 > 0) {
               int var9 = EntityXPOrb.getXPSplit(var7);
               int var10 = var7 - var9;
               this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var9));
            }
         }

         this.generatePortal(new BlockPos(this.posX, (double)64.0F, this.posZ));
         this.setDead();
      }

   }

   public void generatePortal(BlockPos var1) {
      boolean var3 = true;
      double var4 = (double)12.25F;
      double var6 = (double)6.25F;
      int var8 = -1;
      if (var8 <= 32) {
         int var9 = -4;
         if (var9 <= 4) {
            int var10 = -4;
            if (var10 <= 4) {
               double var11 = (double)(var9 * var9 + var10 * var10);
               if (var11 <= (double)12.25F) {
                  label43: {
                     BlockPos var13 = var1.add(var9, var8, var10);
                     if (var8 < 0) {
                        if (!(var11 <= (double)6.25F)) {
                           break label43;
                        }

                        this.worldObj.setBlockState(var13, Blocks.bedrock.getDefaultState());
                     }

                     if (var8 > 0) {
                        this.worldObj.setBlockState(var13, Blocks.air.getDefaultState());
                     }

                     if (var11 > (double)6.25F) {
                        this.worldObj.setBlockState(var13, Blocks.bedrock.getDefaultState());
                     }

                     this.worldObj.setBlockState(var13, Blocks.end_portal.getDefaultState());
                  }
               }

               ++var10;
            }

            ++var9;
         }

         ++var8;
      }

      this.worldObj.setBlockState(var1, Blocks.bedrock.getDefaultState());
      this.worldObj.setBlockState(var1.up(), Blocks.bedrock.getDefaultState());
      BlockPos var15 = var1.up(2);
      this.worldObj.setBlockState(var15, Blocks.bedrock.getDefaultState());
      this.worldObj.setBlockState(var15.west(), Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.EAST));
      this.worldObj.setBlockState(var15.east(), Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.WEST));
      this.worldObj.setBlockState(var15.north(), Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.SOUTH));
      this.worldObj.setBlockState(var15.south(), Blocks.torch.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.NORTH));
      this.worldObj.setBlockState(var1.up(3), Blocks.bedrock.getDefaultState());
      this.worldObj.setBlockState(var1.up(4), Blocks.dragon_egg.getDefaultState());
   }

   public void despawnEntity() {
   }

   public Entity[] getParts() {
      return this.dragonPartArray;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public World getWorld() {
      return this.worldObj;
   }

   public String getLivingSound() {
      return "mob.enderdragon.growl";
   }

   public String getHurtSound() {
      return "mob.enderdragon.hit";
   }

   public float getSoundVolume() {
      return 5.0F;
   }
}
