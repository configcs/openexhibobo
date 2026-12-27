package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityArrow extends Entity implements IProjectile {
   public int xTile = -1;
   public int yTile = -1;
   public int zTile = -1;
   public Block inTile;
   public int inData;
   public boolean inGround;
   public int canBePickedUp;
   public int arrowShake;
   public Entity shootingEntity;
   public int ticksInGround;
   public int Zx;
   public double damage = (double)2.0F;
   public int knockbackStrength;
   public static final long cb = 3738943664538255367L;

   public EntityArrow(World var1) {
      super(var1);
      this.renderDistanceWeight = (double)10.0F;
      this.setSize(0.5F, 0.5F);
   }

   public EntityArrow(World var1, double var2, double var4, double var6) {
      super(var1);
      this.renderDistanceWeight = (double)10.0F;
      this.setSize(0.5F, 0.5F);
      this.setPosition(var2, var4, var6);
   }

   public EntityArrow(World var1, EntityLivingBase var2, EntityLivingBase var3, float var4, float var5) {
      super(var1);
      this.renderDistanceWeight = (double)10.0F;
      this.shootingEntity = var2;
      if (var2 instanceof EntityPlayer) {
         this.canBePickedUp = 1;
      }

      this.posY = var2.posY + (double)var2.getEyeHeight() - (double)0.1F;
      double var6 = var3.posX - var2.posX;
      double var8 = var3.getEntityBoundingBox().minY + (double)(var3.height / 3.0F) - this.posY;
      double var10 = var3.posZ - var2.posZ;
      double var12 = (double)MathHelper.sqrt_double(var6 * var6 + var10 * var10);
      if (var12 >= 1.0E-7) {
         float var14 = (float)(MathHelper.atan2(var10, var6) * (double)180.0F / Math.PI) - 90.0F;
         float var15 = (float)(-(MathHelper.atan2(var8, var12) * (double)180.0F / Math.PI));
         double var16 = var6 / var12;
         double var18 = var10 / var12;
         this.setLocationAndAngles(var2.posX + var16, this.posY, var2.posZ + var18, var14, var15);
         float var20 = (float)(var12 * (double)0.2F);
         this.setThrowableHeading(var6, var8 + (double)var20, var10, var4, var5);
      }

   }

   public EntityArrow(World var1, EntityLivingBase var2, float var3) {
      super(var1);
      this.renderDistanceWeight = (double)10.0F;
      this.shootingEntity = var2;
      if (var2 instanceof EntityPlayer) {
         this.canBePickedUp = 1;
      }

      this.setSize(0.5F, 0.5F);
      this.setLocationAndAngles(var2.posX, var2.posY + (double)var2.getEyeHeight(), var2.posZ, var2.rotationYaw, var2.rotationPitch);
      this.posX -= (double)(MathHelper.cos(this.rotationYaw / 180.0F * (float)Math.PI) * 0.16F);
      this.posY -= (double)0.1F;
      this.posZ -= (double)(MathHelper.sin(this.rotationYaw / 180.0F * (float)Math.PI) * 0.16F);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.motionX = (double)(-MathHelper.sin(this.rotationYaw / 180.0F * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float)Math.PI));
      this.motionZ = (double)(MathHelper.cos(this.rotationYaw / 180.0F * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float)Math.PI));
      this.motionY = (double)(-MathHelper.sin(this.rotationPitch / 180.0F * (float)Math.PI));
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, var3 * 1.5F, 1.0F);
   }

   public void entityInit() {
      this.dataWatcher.addObject(16, (byte)0);
   }

   public void setThrowableHeading(double var1, double var3, double var5, float var7, float var8) {
      float var10 = MathHelper.sqrt_double(var1 * var1 + var3 * var3 + var5 * var5);
      var1 /= (double)var10;
      var3 /= (double)var10;
      var5 /= (double)var10;
      var1 += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075F * (double)var8;
      var3 += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075F * (double)var8;
      var5 += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * (double)0.0075F * (double)var8;
      var1 *= (double)var7;
      var3 *= (double)var7;
      var5 *= (double)var7;
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      float var11 = MathHelper.sqrt_double(var1 * var1 + var5 * var5);
      this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(var1, var5) * (double)180.0F / Math.PI);
      this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(var3, (double)var11) * (double)180.0F / Math.PI);
      this.ticksInGround = 0;
   }

   public void setPositionAndRotation2(double var1, double var3, double var5, float var7, float var8, int var9, boolean var10) {
      this.setPosition(var1, var3, var5);
      this.setRotation(var7, var8);
   }

   public void setVelocity(double var1, double var3, double var5) {
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var7 = MathHelper.sqrt_double(var1 * var1 + var5 * var5);
         this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(var1, var5) * (double)180.0F / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(var3, (double)var7) * (double)180.0F / Math.PI);
         this.prevRotationPitch = this.rotationPitch;
         this.prevRotationYaw = this.rotationYaw;
         this.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         this.ticksInGround = 0;
      }

   }

   public void onUpdate() {
      super.onUpdate();
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * (double)180.0F / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(this.motionY, (double)var2) * (double)180.0F / Math.PI);
      }

      BlockPos var19 = new BlockPos(this.xTile, this.yTile, this.zTile);
      IBlockState var3 = this.worldObj.getBlockState(var19);
      Block var4 = var3.getBlock();
      if (var4.getMaterial() != Material.air) {
         var4.setBlockBoundsBasedOnState(this.worldObj, var19);
         AxisAlignedBB var5 = var4.getCollisionBoundingBox(this.worldObj, var19, var3);
         if (var5 != null && var5.g(new Vec3(this.posX, this.posY, this.posZ))) {
            this.inGround = true;
         }
      }

      if (this.arrowShake > 0) {
         --this.arrowShake;
      }

      if (this.inGround) {
         label171: {
            int var20 = var4.getMetaFromState(var3);
            if (var4 == this.inTile && var20 == this.inData) {
               ++this.ticksInGround;
               if (this.ticksInGround < 1200) {
                  break label171;
               }

               this.setDead();
            }

            this.inGround = false;
            this.motionX *= (double)(this.rand.nextFloat() * 0.2F);
            this.motionY *= (double)(this.rand.nextFloat() * 0.2F);
            this.motionZ *= (double)(this.rand.nextFloat() * 0.2F);
            this.ticksInGround = 0;
            this.Zx = 0;
         }
      }

      ++this.Zx;
      Vec3 var21 = new Vec3(this.posX, this.posY, this.posZ);
      Vec3 var6 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      MovingObjectPosition var7 = this.worldObj.rayTraceBlocks(var21, var6, false, true, false);
      var21 = new Vec3(this.posX, this.posY, this.posZ);
      var6 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      if (var7 != null) {
         var6 = new Vec3(var7.hitVec.xCoord, var7.hitVec.yCoord, var7.hitVec.zCoord);
      }

      Entity var8 = null;
      List var9 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().addCoord(this.motionX, this.motionY, this.motionZ).p((double)1.0F, (double)1.0F, (double)1.0F));
      double var10 = (double)0.0F;
      int var12 = 0;
      if (var12 < var9.size()) {
         Entity var13 = (Entity)var9.get(var12);
         if (var13.canBeCollidedWith() && (var13 != this.shootingEntity || this.Zx >= 5)) {
            float var14 = 0.3F;
            AxisAlignedBB var15 = var13.getEntityBoundingBox().p((double)var14, (double)var14, (double)var14);
            MovingObjectPosition var16 = var15.calculateIntercept(var21, var6);
            if (var16 != null) {
               double var17 = var21.b(var16.hitVec);
               if (var17 < var10 || var10 == (double)0.0F) {
                  var8 = var13;
               }
            }
         }

         ++var12;
      }

      if (var8 != null) {
         var7 = new MovingObjectPosition(var8);
      }

      if (var7 != null && var7.entityHit != null && var7.entityHit instanceof EntityPlayer) {
         EntityPlayer var25 = (EntityPlayer)var7.entityHit;
         if (var25.capabilities.disableDamage || this.shootingEntity instanceof EntityPlayer && !((EntityPlayer)this.shootingEntity).canAttackPlayer(var25)) {
            var7 = null;
         }
      }

      if (var7 != null) {
         if (var7.entityHit != null) {
            label185: {
               float var26 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
               int var31 = MathHelper.ceilDouble((double)var26 * this.damage);
               if (this.getIsCritical()) {
                  var31 += this.rand.nextInt(var31 / 2 + 2);
               }

               if (this.shootingEntity == null) {
                  DamageSource var34 = DamageSource.causeArrowDamage(this, this);
               }

               DamageSource var35 = DamageSource.causeArrowDamage(this, this.shootingEntity);
               if (this.isBurning() && !(var7.entityHit instanceof EntityEnderman)) {
                  var7.entityHit.setFire(5);
               }

               if (var7.entityHit.attackEntityFrom(var35, (float)var31)) {
                  if (var7.entityHit instanceof EntityLivingBase) {
                     EntityLivingBase var38 = (EntityLivingBase)var7.entityHit;
                     if (!this.worldObj.isRemote) {
                        var38.setArrowCountInEntity(var38.getArrowCountInEntity() + 1);
                     }

                     if (this.knockbackStrength > 0) {
                        float var41 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
                        if (var41 > 0.0F) {
                           var7.entityHit.addVelocity(this.motionX * (double)this.knockbackStrength * (double)0.6F / (double)var41, 0.1, this.motionZ * (double)this.knockbackStrength * (double)0.6F / (double)var41);
                        }
                     }

                     if (this.shootingEntity instanceof EntityLivingBase) {
                        EnchantmentHelper.applyThornEnchantments(var38, this.shootingEntity);
                        EnchantmentHelper.applyArthropodEnchantments((EntityLivingBase)this.shootingEntity, var38);
                     }

                     if (this.shootingEntity != null && var7.entityHit != this.shootingEntity && var7.entityHit instanceof EntityPlayer && this.shootingEntity instanceof EntityPlayerMP) {
                        ((EntityPlayerMP)this.shootingEntity).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
                     }
                  }

                  this.playSound("random.bowhit", 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
                  if (var7.entityHit instanceof EntityEnderman) {
                     break label185;
                  }

                  this.setDead();
               }

               this.motionX *= (double)-0.1F;
               this.motionY *= (double)-0.1F;
               this.motionZ *= (double)-0.1F;
               this.rotationYaw += 180.0F;
               this.prevRotationYaw += 180.0F;
               this.Zx = 0;
            }
         }

         BlockPos var27 = var7.getBlockPos();
         this.xTile = var27.getX();
         this.yTile = var27.getY();
         this.zTile = var27.getZ();
         IBlockState var32 = this.worldObj.getBlockState(var27);
         this.inTile = var32.getBlock();
         this.inData = this.inTile.getMetaFromState(var32);
         this.motionX = (double)((float)(var7.hitVec.xCoord - this.posX));
         this.motionY = (double)((float)(var7.hitVec.yCoord - this.posY));
         this.motionZ = (double)((float)(var7.hitVec.zCoord - this.posZ));
         float var36 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
         this.posX -= this.motionX / (double)var36 * (double)0.05F;
         this.posY -= this.motionY / (double)var36 * (double)0.05F;
         this.posZ -= this.motionZ / (double)var36 * (double)0.05F;
         this.playSound("random.bowhit", 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
         this.inGround = true;
         this.arrowShake = (int)cb;
         this.setIsCritical(false);
         if (this.inTile.getMaterial() != Material.air) {
            this.inTile.onEntityCollidedWithBlock(this.worldObj, var27, var32, this);
         }
      }

      if (this.getIsCritical()) {
         var12 = 0;
         if (var12 < 4) {
            this.worldObj.spawnParticle(EnumParticleTypes.CRIT, this.posX + this.motionX * (double)var12 / (double)4.0F, this.posY + this.motionY * (double)var12 / (double)4.0F, this.posZ + this.motionZ * (double)var12 / (double)4.0F, -this.motionX, -this.motionY + 0.2, -this.motionZ, new int[0]);
            ++var12;
         }
      }

      this.posX += this.motionX;
      this.posY += this.motionY;
      this.posZ += this.motionZ;
      float var30 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * (double)180.0F / Math.PI);
      this.rotationPitch = (float)(MathHelper.atan2(this.motionY, (double)var30) * (double)180.0F / Math.PI);
      if (this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      if (this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      if (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      if (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
      float var33 = 0.99F;
      float var37 = 0.05F;
      if (this.isInWater()) {
         int var39 = 0;
         if (var39 < 4) {
            float var42 = 0.25F;
            this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX - this.motionX * (double)var42, this.posY - this.motionY * (double)var42, this.posZ - this.motionZ * (double)var42, this.motionX, this.motionY, this.motionZ, new int[0]);
            ++var39;
         }

         var33 = 0.6F;
      }

      if (this.isWet()) {
         this.extinguish();
      }

      this.motionX *= (double)var33;
      this.motionY *= (double)var33;
      this.motionZ *= (double)var33;
      this.motionY -= (double)var37;
      this.setPosition(this.posX, this.posY, this.posZ);
      this.doBlockCollisions();
   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      var1.setShort("xTile", (short)this.xTile);
      var1.setShort("yTile", (short)this.yTile);
      var1.setShort("zTile", (short)this.zTile);
      var1.setShort("life", (short)this.ticksInGround);
      ResourceLocation var2 = (ResourceLocation)Block.blockRegistry.getNameForObject(this.inTile);
      var1.setString("inTile", var2 == null ? "" : var2.toString());
      var1.setByte("inData", (byte)this.inData);
      var1.setByte("shake", (byte)this.arrowShake);
      var1.setByte("inGround", (byte)(this.inGround ? 1 : 0));
      var1.setByte("pickup", (byte)this.canBePickedUp);
      var1.setDouble("damage", this.damage);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      this.xTile = var1.getShort("xTile");
      this.yTile = var1.getShort("yTile");
      this.zTile = var1.getShort("zTile");
      this.ticksInGround = var1.getShort("life");
      if (var1.hasKey("inTile", 8)) {
         this.inTile = Block.getBlockFromName(var1.getString("inTile"));
      }

      this.inTile = Block.getBlockById(var1.getByte("inTile") & 255);
      this.inData = var1.getByte("inData") & 255;
      this.arrowShake = var1.getByte("shake") & 255;
      this.inGround = var1.getByte("inGround") == 1;
      if (var1.hasKey("damage", 99)) {
         this.damage = var1.getDouble("damage");
      }

      if (var1.hasKey("pickup", 99)) {
         this.canBePickedUp = var1.getByte("pickup");
      }

      if (var1.hasKey("player", 99)) {
         this.canBePickedUp = var1.getBoolean("player") ? 1 : 0;
      }

   }

   public void onCollideWithPlayer(EntityPlayer var1) {
      if (!this.worldObj.isRemote && this.inGround && this.arrowShake <= 0) {
         boolean var2 = this.canBePickedUp == 1 || this.canBePickedUp == 2 && var1.capabilities.isCreativeMode;
         if (this.canBePickedUp == 1 && !var1.inventory.addItemStackToInventory(new ItemStack(Items.arrow, 1))) {
            var2 = false;
         }

         if (var2) {
            this.playSound("random.pop", 0.2F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            var1.onItemPickup(this, 1);
            this.setDead();
         }
      }

   }

   public boolean canTriggerWalking() {
      return false;
   }

   public void setDamage(double var1) {
      this.damage = var1;
   }

   public double getDamage() {
      return this.damage;
   }

   public void setKnockbackStrength(int var1) {
      this.knockbackStrength = var1;
   }

   public boolean canAttackWithItem() {
      return false;
   }

   public float getEyeHeight() {
      return 0.0F;
   }

   public void setIsCritical(boolean var1) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(16);
      if (var1) {
         this.dataWatcher.updateObject(16, (byte)(var3 | 1));
      }

      this.dataWatcher.updateObject(16, (byte)(var3 & -2));
   }

   public boolean getIsCritical() {
      byte var1 = this.dataWatcher.getWatchableObjectByte(16);
      return (var1 & 1) != 0;
   }
}
