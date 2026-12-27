package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class EntityFireball extends Entity {
   public int xTile = -1;
   public int yTile = -1;
   public int zTile = -1;
   public Block inTile;
   public boolean inGround;
   public EntityLivingBase shootingEntity;
   public int ticksAlive;
   public int ticksInAir;
   public double accelerationX;
   public double accelerationY;
   public double accelerationZ;
   public static final long db = 142354650932183280L;

   public EntityFireball(World var1) {
      super(var1);
      this.setSize(1.0F, 1.0F);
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

   public EntityFireball(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      super(var1);
      this.setSize(1.0F, 1.0F);
      this.setLocationAndAngles(var2, var4, var6, this.rotationYaw, this.rotationPitch);
      this.setPosition(var2, var4, var6);
      double var14 = (double)MathHelper.sqrt_double(var8 * var8 + var10 * var10 + var12 * var12);
      this.accelerationX = var8 / var14 * 0.1;
      this.accelerationY = var10 / var14 * 0.1;
      this.accelerationZ = var12 / var14 * 0.1;
   }

   public EntityFireball(World var1, EntityLivingBase var2, double var3, double var5, double var7) {
      super(var1);
      this.shootingEntity = var2;
      this.setSize(1.0F, 1.0F);
      this.setLocationAndAngles(var2.posX, var2.posY, var2.posZ, var2.rotationYaw, var2.rotationPitch);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.motionX = this.motionY = this.motionZ = (double)0.0F;
      var3 += this.rand.nextGaussian() * 0.4;
      var5 += this.rand.nextGaussian() * 0.4;
      var7 += this.rand.nextGaussian() * 0.4;
      double var9 = (double)MathHelper.sqrt_double(var3 * var3 + var5 * var5 + var7 * var7);
      this.accelerationX = var3 / var9 * 0.1;
      this.accelerationY = var5 / var9 * 0.1;
      this.accelerationZ = var7 / var9 * 0.1;
   }

   public void onUpdate() {
      if (this.worldObj.isRemote || (this.shootingEntity == null || !this.shootingEntity.isDead) && this.worldObj.isBlockLoaded(new BlockPos(this))) {
         super.onUpdate();
         this.setFire(1);
         if (this.inGround) {
            if (this.worldObj.getBlockState(new BlockPos(this.xTile, this.yTile, this.zTile)).getBlock() == this.inTile) {
               ++this.ticksAlive;
               if (this.ticksAlive == 600) {
                  this.setDead();
               }

               return;
            }

            this.inGround = false;
            this.motionX *= (double)(this.rand.nextFloat() * 0.2F);
            this.motionY *= (double)(this.rand.nextFloat() * 0.2F);
            this.motionZ *= (double)(this.rand.nextFloat() * 0.2F);
            this.ticksAlive = 0;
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

         Entity var5 = null;
         List var6 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().addCoord(this.motionX, this.motionY, this.motionZ).p((double)1.0F, (double)1.0F, (double)1.0F));
         double var7 = (double)0.0F;
         int var9 = 0;
         if (var9 < var6.size()) {
            Entity var10 = (Entity)var6.get(var9);
            if (var10.canBeCollidedWith() && (!var10.isEntityEqual(this.shootingEntity) || this.ticksInAir >= 25)) {
               float var11 = 0.3F;
               AxisAlignedBB var12 = var10.getEntityBoundingBox().p((double)var11, (double)var11, (double)var11);
               MovingObjectPosition var13 = var12.calculateIntercept(var2, var3);
               if (var13 != null) {
                  double var14 = var2.b(var13.hitVec);
                  if (var14 < var7 || var7 == (double)0.0F) {
                     var5 = var10;
                  }
               }
            }

            ++var9;
         }

         if (var5 != null) {
            var4 = new MovingObjectPosition(var5);
         }

         if (var4 != null) {
            this.onImpact(var4);
         }

         this.posX += this.motionX;
         this.posY += this.motionY;
         this.posZ += this.motionZ;
         float var19 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.rotationYaw = (float)(MathHelper.atan2(this.motionZ, this.motionX) * (double)180.0F / Math.PI) + 90.0F;
         this.rotationPitch = (float)(MathHelper.atan2((double)var19, this.motionY) * (double)180.0F / Math.PI) - 90.0F;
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
         float var20 = this.getMotionFactor();
         if (this.isInWater()) {
            int var21 = 0;
            if (var21 < 4) {
               float var23 = 0.25F;
               this.worldObj.spawnParticle(EnumParticleTypes.WATER_BUBBLE, this.posX - this.motionX * (double)var23, this.posY - this.motionY * (double)var23, this.posZ - this.motionZ * (double)var23, this.motionX, this.motionY, this.motionZ, new int[0]);
               ++var21;
            }

            var20 = 0.8F;
         }

         this.motionX += this.accelerationX;
         this.motionY += this.accelerationY;
         this.motionZ += this.accelerationZ;
         this.motionX *= (double)var20;
         this.motionY *= (double)var20;
         this.motionZ *= (double)var20;
         this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, this.posX, this.posY + (double)0.5F, this.posZ, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         this.setPosition(this.posX, this.posY, this.posZ);
      }

      this.setDead();
   }

   public float getMotionFactor() {
      return 0.95F;
   }

   public abstract void onImpact(MovingObjectPosition var1);

   public void writeEntityToNBT(NBTTagCompound var1) {
      var1.setShort("xTile", (short)this.xTile);
      var1.setShort("yTile", (short)this.yTile);
      var1.setShort("zTile", (short)this.zTile);
      ResourceLocation var2 = (ResourceLocation)Block.blockRegistry.getNameForObject(this.inTile);
      var1.setString("inTile", var2 == null ? "" : var2.toString());
      var1.setByte("inGround", (byte)(this.inGround ? 1 : 0));
      var1.setTag("direction", this.newDoubleNBTList(new double[]{this.motionX, this.motionY, this.motionZ}));
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      this.xTile = var1.getShort("xTile");
      this.yTile = var1.getShort("yTile");
      this.zTile = var1.getShort("zTile");
      if (var1.hasKey("inTile", 8)) {
         this.inTile = Block.getBlockFromName(var1.getString("inTile"));
      }

      this.inTile = Block.getBlockById(var1.getByte("inTile") & 255);
      this.inGround = var1.getByte("inGround") == 1;
      if (var1.hasKey("direction", 9)) {
         NBTTagList var3 = var1.getTagList("direction", 6);
         this.motionX = var3.getDoubleAt(0);
         this.motionY = var3.getDoubleAt(1);
         this.motionZ = var3.getDoubleAt(2);
      }

      this.setDead();
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public float getCollisionBorderSize() {
      return 1.0F;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else {
         this.setBeenAttacked();
         if (var1.getEntity() != null) {
            Vec3 var3 = var1.getEntity().getLookVec();
            if (var3 != null) {
               this.motionX = var3.xCoord;
               this.motionY = var3.yCoord;
               this.motionZ = var3.zCoord;
               this.accelerationX = this.motionX * 0.1;
               this.accelerationY = this.motionY * 0.1;
               this.accelerationZ = this.motionZ * 0.1;
            }

            if (var1.getEntity() instanceof EntityLivingBase) {
               this.shootingEntity = (EntityLivingBase)var1.getEntity();
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public float getBrightness(float var1) {
      return 1.0F;
   }

   public int getBrightnessForRender(float var1) {
      return (int)db;
   }
}
