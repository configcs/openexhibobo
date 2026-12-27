package net.minecraft.entity.projectile;

import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityThrowable extends Entity implements IProjectile {
   public int xTile = -1;
   public int yTile = -1;
   public int zTile = -1;
   public Block inTile;
   public boolean inGround;
   public int throwableShake;
   public EntityLivingBase thrower;
   public String throwerName;
   public int ticksInGround;
   public int ticksInAir;

   public EntityThrowable(World var1) {
      super(var1);
      this.setSize(0.25F, 0.25F);
   }

   public void entityInit() {
   }

   public boolean isInRangeToRenderDist(double var1) {
      double var3 = this.getEntityBoundingBox().getAverageEdgeLength() * (double)4.0F;
      if (Double.isNaN(var3)) {
         var3 = (double)4.0F;
      }

      var3 *= (double)64.0F;
      return var1 < var3 * var3;
   }

   public EntityThrowable(World var1, EntityLivingBase var2) {
      super(var1);
      this.thrower = var2;
      this.setSize(0.25F, 0.25F);
      this.setLocationAndAngles(var2.posX, var2.posY + (double)var2.getEyeHeight(), var2.posZ, var2.rotationYaw, var2.rotationPitch);
      this.posX -= (double)(MathHelper.cos(this.rotationYaw / 180.0F * (float)Math.PI) * 0.16F);
      this.posY -= (double)0.1F;
      this.posZ -= (double)(MathHelper.sin(this.rotationYaw / 180.0F * (float)Math.PI) * 0.16F);
      this.setPosition(this.posX, this.posY, this.posZ);
      float var3 = 0.4F;
      this.motionX = (double)(-MathHelper.sin(this.rotationYaw / 180.0F * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float)Math.PI) * var3);
      this.motionZ = (double)(MathHelper.cos(this.rotationYaw / 180.0F * (float)Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float)Math.PI) * var3);
      this.motionY = (double)(-MathHelper.sin((this.rotationPitch + this.getInaccuracy()) / 180.0F * (float)Math.PI) * var3);
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.getVelocity(), 1.0F);
   }

   public EntityThrowable(World var1, double var2, double var4, double var6) {
      super(var1);
      this.ticksInGround = 0;
      this.setSize(0.25F, 0.25F);
      this.setPosition(var2, var4, var6);
   }

   public float getVelocity() {
      return 1.5F;
   }

   public float getInaccuracy() {
      return 0.0F;
   }

   public void setThrowableHeading(double var1, double var3, double var5, float var7, float var8) {
      float var9 = MathHelper.sqrt_double(var1 * var1 + var3 * var3 + var5 * var5);
      var1 /= (double)var9;
      var3 /= (double)var9;
      var5 /= (double)var9;
      var1 += this.rand.nextGaussian() * (double)0.0075F * (double)var8;
      var3 += this.rand.nextGaussian() * (double)0.0075F * (double)var8;
      var5 += this.rand.nextGaussian() * (double)0.0075F * (double)var8;
      var1 *= (double)var7;
      var3 *= (double)var7;
      var5 *= (double)var7;
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      float var10 = MathHelper.sqrt_double(var1 * var1 + var5 * var5);
      this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(var1, var5) * (double)180.0F / Math.PI);
      this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(var3, (double)var10) * (double)180.0F / Math.PI);
      this.ticksInGround = 0;
   }

   public void setVelocity(double var1, double var3, double var5) {
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var7 = MathHelper.sqrt_double(var1 * var1 + var5 * var5);
         this.prevRotationYaw = this.rotationYaw = (float)(MathHelper.atan2(var1, var5) * (double)180.0F / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(MathHelper.atan2(var3, (double)var7) * (double)180.0F / Math.PI);
      }

   }

   public void onUpdate() {
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      super.onUpdate();
      if (this.throwableShake > 0) {
         --this.throwableShake;
      }

      if (this.inGround) {
         if (this.worldObj.getBlockState(new BlockPos(this.xTile, this.yTile, this.zTile)).getBlock() == this.inTile) {
            ++this.ticksInGround;
            if (this.ticksInGround == 1200) {
               this.setDead();
            }

            return;
         }

         this.inGround = false;
         this.motionX *= (double)(this.rand.nextFloat() * 0.2F);
         this.motionY *= (double)(this.rand.nextFloat() * 0.2F);
         this.motionZ *= (double)(this.rand.nextFloat() * 0.2F);
         this.ticksInGround = 0;
         this.ticksInAir = 0;
      }

      ++this.ticksInAir;
      Vec3 var2 = new Vec3(this.posX, this.posY, this.posZ);
      Vec3 var3 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      MovingObjectPosition var4 = this.worldObj.rayTraceBlocks(var2, var3);
      var2 = new Vec3(this.posX, this.posY, this.posZ);
      var3 = new Vec3(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      if (var4 != null) {
         var3 = new Vec3(var4.hitVec.xCoord, var4.hitVec.yCoord, var4.hitVec.zCoord);
      }

      if (!this.worldObj.isRemote) {
         Entity var5 = null;
         List var6 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().addCoord(this.motionX, this.motionY, this.motionZ).p((double)1.0F, (double)1.0F, (double)1.0F));
         double var7 = (double)0.0F;
         EntityLivingBase var9 = this.getThrower();
         int var10 = 0;
         if (var10 < var6.size()) {
            Entity var11 = (Entity)var6.get(var10);
            if (var11.canBeCollidedWith() && (var11 != var9 || this.ticksInAir >= 5)) {
               float var12 = 0.3F;
               AxisAlignedBB var13 = var11.getEntityBoundingBox().p((double)var12, (double)var12, (double)var12);
               MovingObjectPosition var14 = var13.calculateIntercept(var2, var3);
               if (var14 != null) {
                  double var15 = var2.b(var14.hitVec);
                  if (var15 < var7 || var7 == (double)0.0F) {
                     var5 = var11;
                  }
               }
            }

            ++var10;
         }

         if (var5 != null) {
            var4 = new MovingObjectPosition(var5);
         }
      }

      if (var4 != null) {
         if (var4.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK && this.worldObj.getBlockState(var4.getBlockPos()).getBlock() == Blocks.portal) {
            this.setPortal(var4.getBlockPos());
         }

         this.onImpact(var4);
      }

      this.posX += this.motionX;
      this.posY += this.motionY;
      this.posZ += this.motionZ;
      float var19 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(MathHelper.atan2(this.motionX, this.motionZ) * (double)180.0F / Math.PI);
      this.rotationPitch = (float)(MathHelper.atan2(this.motionY, (double)var19) * (double)180.0F / Math.PI);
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
      float var20 = 0.99F;
      float var21 = this.getGravityVelocity();
      if (this.isInWater()) {
         int var8 = 0;
         if (var8 < 4) {
            float var23 = 0.25F;
            this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX - this.motionX * (double)var23, this.posY - this.motionY * (double)var23, this.posZ - this.motionZ * (double)var23, this.motionX, this.motionY, this.motionZ, new int[0]);
            ++var8;
         }

         var20 = 0.8F;
      }

      this.motionX *= (double)var20;
      this.motionY *= (double)var20;
      this.motionZ *= (double)var20;
      this.motionY -= (double)var21;
      this.setPosition(this.posX, this.posY, this.posZ);
   }

   public float getGravityVelocity() {
      return 0.03F;
   }

   public abstract void onImpact(MovingObjectPosition var1);

   public void writeEntityToNBT(NBTTagCompound var1) {
      var1.setShort("xTile", (short)this.xTile);
      var1.setShort("yTile", (short)this.yTile);
      var1.setShort("zTile", (short)this.zTile);
      ResourceLocation var2 = (ResourceLocation)Block.blockRegistry.getNameForObject(this.inTile);
      var1.setString("inTile", var2 == null ? "" : var2.toString());
      var1.setByte("shake", (byte)this.throwableShake);
      var1.setByte("inGround", (byte)(this.inGround ? 1 : 0));
      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower instanceof EntityPlayer) {
         this.throwerName = this.thrower.getName();
      }

      var1.setString("ownerName", this.throwerName == null ? "" : this.throwerName);
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      this.xTile = var1.getShort("xTile");
      this.yTile = var1.getShort("yTile");
      this.zTile = var1.getShort("zTile");
      if (var1.hasKey("inTile", 8)) {
         this.inTile = Block.getBlockFromName(var1.getString("inTile"));
      }

      this.inTile = Block.getBlockById(var1.getByte("inTile") & 255);
      this.throwableShake = var1.getByte("shake") & 255;
      this.inGround = var1.getByte("inGround") == 1;
      this.thrower = null;
      this.throwerName = var1.getString("ownerName");
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }

      this.thrower = this.getThrower();
   }

   public EntityLivingBase getThrower() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.worldObj.getPlayerEntityByName(this.throwerName);
         if (this.thrower == null && this.worldObj instanceof WorldServer) {
            try {
               Entity var1 = ((WorldServer)this.worldObj).getEntityFromUuid(UUID.fromString(this.throwerName));
               if (var1 instanceof EntityLivingBase) {
                  this.thrower = (EntityLivingBase)var1;
               }
            } catch (Throwable var2) {
               this.thrower = null;
            }
         }
      }

      return this.thrower;
   }
}
