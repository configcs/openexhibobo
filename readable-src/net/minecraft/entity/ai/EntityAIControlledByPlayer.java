package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.pathfinder.WalkNodeProcessor;

public class EntityAIControlledByPlayer extends EntityAIBase {
   public final EntityLiving thisEntity;
   public final float maxSpeed;
   public float currentSpeed;
   public boolean speedBoosted;
   public int speedBoostTime;
   public int maxSpeedBoostTime;

   public EntityAIControlledByPlayer(EntityLiving var1, float var2) {
      this.thisEntity = var1;
      this.maxSpeed = var2;
      this.setMutexBits(7);
   }

   public void startExecuting() {
      this.currentSpeed = 0.0F;
   }

   public void resetTask() {
      this.speedBoosted = false;
      this.currentSpeed = 0.0F;
   }

   public boolean shouldExecute() {
      return this.thisEntity.isEntityAlive() && this.thisEntity.riddenByEntity != null && this.thisEntity.riddenByEntity instanceof EntityPlayer && (this.speedBoosted || this.thisEntity.canBeSteered());
   }

   public void updateTask() {
      EntityPlayer var2 = (EntityPlayer)this.thisEntity.riddenByEntity;
      EntityCreature var3 = (EntityCreature)this.thisEntity;
      float var4 = MathHelper.wrapAngleTo180_float(var2.rotationYaw - this.thisEntity.rotationYaw) * 0.5F;
      if (var4 > 5.0F) {
         var4 = 5.0F;
      }

      if (var4 < -5.0F) {
         var4 = -5.0F;
      }

      this.thisEntity.rotationYaw = MathHelper.wrapAngleTo180_float(this.thisEntity.rotationYaw + var4);
      if (this.currentSpeed < this.maxSpeed) {
         this.currentSpeed += (this.maxSpeed - this.currentSpeed) * 0.01F;
      }

      if (this.currentSpeed > this.maxSpeed) {
         this.currentSpeed = this.maxSpeed;
      }

      int var5 = MathHelper.floorDouble(this.thisEntity.posX);
      int var6 = MathHelper.floorDouble(this.thisEntity.posY);
      int var7 = MathHelper.floorDouble(this.thisEntity.posZ);
      float var8 = this.currentSpeed;
      if (this.speedBoosted) {
         if (this.speedBoostTime++ > this.maxSpeedBoostTime) {
            this.speedBoosted = false;
         }

         var8 += var8 * 1.15F * MathHelper.sin((float)this.speedBoostTime / (float)this.maxSpeedBoostTime * (float)Math.PI);
      }

      float var9 = 0.91F;
      if (this.thisEntity.onGround) {
         var9 = this.thisEntity.worldObj.getBlockState(new BlockPos(MathHelper.floorFloat((float)var5), MathHelper.floorFloat((float)var6) - 1, MathHelper.floorFloat((float)var7))).getBlock().slipperiness * 0.91F;
      }

      float var10 = 0.16277136F / (var9 * var9 * var9);
      float var11 = MathHelper.sin(var3.rotationYaw * (float)Math.PI / 180.0F);
      float var12 = MathHelper.cos(var3.rotationYaw * (float)Math.PI / 180.0F);
      float var13 = var3.getAIMoveSpeed() * var10;
      float var14 = Math.max(var8, 1.0F);
      var14 = var13 / var14;
      float var15 = var8 * var14;
      float var16 = -(var15 * var11);
      float var17 = var15 * var12;
      if (MathHelper.abs(var16) > MathHelper.abs(var17)) {
         if (var16 < 0.0F) {
            var16 -= this.thisEntity.width / 2.0F;
         }

         if (var16 > 0.0F) {
            var16 += this.thisEntity.width / 2.0F;
         }

         var17 = 0.0F;
      } else {
         var16 = 0.0F;
         if (var17 < 0.0F) {
            var17 -= this.thisEntity.width / 2.0F;
         }

         if (var17 > 0.0F) {
            var17 += this.thisEntity.width / 2.0F;
         }
      }

      int var18 = MathHelper.floorDouble(this.thisEntity.posX + (double)var16);
      int var19 = MathHelper.floorDouble(this.thisEntity.posZ + (double)var17);
      int var20 = MathHelper.floorFloat(this.thisEntity.width + 1.0F);
      int var21 = MathHelper.floorFloat(this.thisEntity.height + var2.height + 1.0F);
      int var22 = MathHelper.floorFloat(this.thisEntity.width + 1.0F);
      if (var5 != var18 || var7 != var19) {
         Block var23 = this.thisEntity.worldObj.getBlockState(new BlockPos(var5, var6, var7)).getBlock();
         boolean var24 = !this.isStairOrSlab(var23) && (var23.getMaterial() != Material.air || !this.isStairOrSlab(this.thisEntity.worldObj.getBlockState(new BlockPos(var5, var6 - 1, var7)).getBlock()));
         if (var24 && 0 == WalkNodeProcessor.C(this.thisEntity.worldObj, this.thisEntity, var18, var6, var19, var20, var21, var22, false, false, true) && 1 == WalkNodeProcessor.C(this.thisEntity.worldObj, this.thisEntity, var5, var6 + 1, var7, var20, var21, var22, false, false, true) && 1 == WalkNodeProcessor.C(this.thisEntity.worldObj, this.thisEntity, var18, var6 + 1, var19, var20, var21, var22, false, false, true)) {
            var3.getJumpHelper().setJumping();
         }
      }

      if (!var2.capabilities.isCreativeMode && this.currentSpeed >= this.maxSpeed * 0.5F && this.thisEntity.getRNG().nextFloat() < 0.006F && !this.speedBoosted) {
         ItemStack var26 = var2.getHeldItem();
         if (var26 != null && var26.getItem() == Items.carrot_on_a_stick) {
            var26.damageItem(1, var2);
            if (var26.stackSize == 0) {
               ItemStack var27 = new ItemStack(Items.fishing_rod);
               var27.setTagCompound(var26.getTagCompound());
               var2.inventory.mainInventory[var2.inventory.currentItem] = var27;
            }
         }
      }

      this.thisEntity.moveEntityWithHeading(0.0F, var8);
   }

   public boolean isStairOrSlab(Block var1) {
      return var1 instanceof BlockStairs || var1 instanceof BlockSlab;
   }

   public boolean isSpeedBoosted() {
      return this.speedBoosted;
   }

   public void boostSpeed() {
      this.speedBoosted = true;
      this.speedBoostTime = 0;
      this.maxSpeedBoostTime = this.thisEntity.getRNG().nextInt(841) + 140;
   }

   public boolean isControlledByPlayer() {
      return !this.isSpeedBoosted() && this.currentSpeed > this.maxSpeed * 0.3F;
   }
}
