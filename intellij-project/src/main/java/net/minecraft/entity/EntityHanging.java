package net.minecraft.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumFacing$Axis;
import net.minecraft.world.World;
import org.apache.commons.lang3.Validate;

public abstract class EntityHanging extends Entity {
   public int tickCounter1;
   public BlockPos hangingPosition;
   public EnumFacing facingDirection;

   public EntityHanging(World var1) {
      super(var1);
      this.setSize(0.5F, 0.5F);
   }

   public EntityHanging(World var1, BlockPos var2) {
      this(var1);
      this.hangingPosition = var2;
   }

   public void entityInit() {
   }

   public void updateFacingWithBoundingBox(EnumFacing var1) {
      Validate.notNull(var1);
      Validate.isTrue(var1.getAxis().h());
      this.facingDirection = var1;
      this.prevRotationYaw = this.rotationYaw = (float)(this.facingDirection.getHorizontalIndex() * 90);
      this.updateBoundingBox();
   }

   public void updateBoundingBox() {
      if (this.facingDirection != null) {
         double var2 = (double)this.hangingPosition.getX() + (double)0.5F;
         double var4 = (double)this.hangingPosition.getY() + (double)0.5F;
         double var6 = (double)this.hangingPosition.getZ() + (double)0.5F;
         double var8 = (double)0.46875F;
         double var10 = this.H(this.B());
         double var12 = this.H(this.X());
         var2 -= (double)this.facingDirection.G() * (double)0.46875F;
         var6 -= (double)this.facingDirection.m() * (double)0.46875F;
         var4 += var12;
         EnumFacing var14 = this.facingDirection.rotateYCCW();
         var2 += var10 * (double)var14.G();
         var6 += var10 * (double)var14.m();
         this.posX = var2;
         this.posY = var4;
         this.posZ = var6;
         double var15 = (double)this.B();
         double var17 = (double)this.X();
         double var19 = (double)this.B();
         if (this.facingDirection.getAxis() == EnumFacing$Axis.Z) {
            var19 = (double)1.0F;
         } else {
            var15 = (double)1.0F;
         }

         var15 /= (double)32.0F;
         var17 /= (double)32.0F;
         var19 /= (double)32.0F;
         this.setEntityBoundingBox(new AxisAlignedBB(var2 - var15, var4 - var17, var6 - var19, var2 + var15, var4 + var17, var6 + var19));
      }

   }

   public double H(int var1) {
      return var1 % 32 == 0 ? (double)0.5F : (double)0.0F;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.tickCounter1++ == 100 && !this.worldObj.isRemote) {
         this.tickCounter1 = 0;
         if (!this.isDead && !this.onValidSurface()) {
            this.setDead();
            this.onBroken((Entity)null);
         }
      }

   }

   public boolean onValidSurface() {
      if (!this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty()) {
         return false;
      } else {
         int var2 = Math.max(1, this.B() / 16);
         int var3 = Math.max(1, this.X() / 16);
         BlockPos var4 = this.hangingPosition.offset(this.facingDirection.getOpposite());
         EnumFacing var5 = this.facingDirection.rotateYCCW();

         for(int var6 = 0; var6 < var2; ++var6) {
            for(int var7 = 0; var7 < var3; ++var7) {
               BlockPos var8 = var4.offset(var5, var6).up(var7);
               Block var9 = this.worldObj.getBlockState(var8).getBlock();
               if (!var9.getMaterial().isSolid() && !BlockRedstoneDiode.isRedstoneRepeaterBlockID(var9)) {
                  return false;
               }
            }
         }

         for(Entity var11 : client.util.DecompilerRuntime.<Entity>asIterable(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox()))) {
            if (var11 instanceof EntityHanging) {
               return false;
            }
         }

         return true;
      }
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean hitByEntity(Entity var1) {
      return var1 instanceof EntityPlayer ? this.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)var1), 0.0F) : false;
   }

   public EnumFacing getHorizontalFacing() {
      return this.facingDirection;
   }

   public boolean attackEntityFrom(DamageSource var1, float var2) {
      if (this.isEntityInvulnerable(var1)) {
         return false;
      } else {
         if (!this.isDead && !this.worldObj.isRemote) {
            this.setDead();
            this.setBeenAttacked();
            this.onBroken(var1.getEntity());
         }

         return true;
      }
   }

   public void moveEntity(double var1, double var3, double var5) {
      if (!this.worldObj.isRemote && !this.isDead && var1 * var1 + var3 * var3 + var5 * var5 > (double)0.0F) {
         this.setDead();
         this.onBroken((Entity)null);
      }

   }

   public void addVelocity(double var1, double var3, double var5) {
      if (!this.worldObj.isRemote && !this.isDead && var1 * var1 + var3 * var3 + var5 * var5 > (double)0.0F) {
         this.setDead();
         this.onBroken((Entity)null);
      }

   }

   public void writeEntityToNBT(NBTTagCompound var1) {
      var1.setByte("Facing", (byte)this.facingDirection.getHorizontalIndex());
      var1.setInteger("TileX", this.getHangingPosition().getX());
      var1.setInteger("TileY", this.getHangingPosition().getY());
      var1.setInteger("TileZ", this.getHangingPosition().getZ());
   }

   public void readEntityFromNBT(NBTTagCompound var1) {
      this.hangingPosition = new BlockPos(var1.getInteger("TileX"), var1.getInteger("TileY"), var1.getInteger("TileZ"));
      EnumFacing var3;
      if (var1.hasKey("Direction", 99)) {
         var3 = EnumFacing.getHorizontal(var1.getByte("Direction"));
         this.hangingPosition = this.hangingPosition.offset(var3);
      } else if (var1.hasKey("Facing", 99)) {
         var3 = EnumFacing.getHorizontal(var1.getByte("Facing"));
      } else {
         var3 = EnumFacing.getHorizontal(var1.getByte("Dir"));
      }

      this.updateFacingWithBoundingBox(var3);
   }

   public abstract int B();

   public abstract int X();

   public abstract void onBroken(Entity var1);

   public boolean shouldSetPosAfterLoading() {
      return false;
   }

   public void setPosition(double var1, double var3, double var5) {
      this.posX = var1;
      this.posY = var3;
      this.posZ = var5;
      BlockPos var7 = this.hangingPosition;
      this.hangingPosition = new BlockPos(var1, var3, var5);
      if (!this.hangingPosition.equals(var7)) {
         this.updateBoundingBox();
         this.isAirBorne = true;
      }

   }

   public BlockPos getHangingPosition() {
      return this.hangingPosition;
   }
}
