package net.minecraft.entity.passive;

import net.minecraft.block.material.Material;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntitySquid extends EntityWaterMob {
   public float D4;
   public float prevSquidPitch;
   public float Dm;
   public float prevSquidYaw;
   public float squidRotation;
   public float De;
   public float DT;
   public float lastTentacleAngle;
   public float DZ;
   public float rotationVelocity;
   public float D0;
   public float DG;
   public float Df;
   public float DX;

   public EntitySquid(World var1) {
      super(var1);
      this.setSize(0.95F, 0.95F);
      this.rand.setSeed((long)(1 + this.getEntityId()));
      this.rotationVelocity = 1.0F / (this.rand.nextFloat() + 1.0F) * 0.2F;
      this.tasks.addTask(0, new EntitySquid$AIMoveRandom(this));
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10.0F);
   }

   public float getEyeHeight() {
      return this.height * 0.5F;
   }

   public String getLivingSound() {
      return null;
   }

   public String getHurtSound() {
      return null;
   }

   public String getDeathSound() {
      return null;
   }

   public float getSoundVolume() {
      return 0.4F;
   }

   public Item getDropItem() {
      return null;
   }

   public boolean canTriggerWalking() {
      return false;
   }

   public void dropFewItems(boolean var1, int var2) {
      int var4 = this.rand.nextInt(3 + var2) + 1;

      for(int var5 = 0; var5 < var4; ++var5) {
         this.entityDropItem(new ItemStack(Items.dye, 1, EnumDyeColor.BLACK.k()), 0.0F);
      }

   }

   public boolean isInWater() {
      return this.worldObj.handleMaterialAcceleration(this.getEntityBoundingBox().p((double)0.0F, (double)-0.6F, (double)0.0F), Material.water, this);
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      this.prevSquidPitch = this.D4;
      this.prevSquidYaw = this.Dm;
      this.De = this.squidRotation;
      this.lastTentacleAngle = this.DT;
      this.squidRotation += this.rotationVelocity;
      if ((double)this.squidRotation > (Math.PI * 2D)) {
         if (this.worldObj.isRemote) {
            this.squidRotation = ((float)Math.PI * 2F);
         } else {
            this.squidRotation = (float)((double)this.squidRotation - (Math.PI * 2D));
            if (this.rand.nextInt(10) == 0) {
               this.rotationVelocity = 1.0F / (this.rand.nextFloat() + 1.0F) * 0.2F;
            }

            this.worldObj.setEntityState(this, (byte)19);
         }
      }

      if (this.inWater) {
         if (this.squidRotation < (float)Math.PI) {
            float var2 = this.squidRotation / (float)Math.PI;
            this.DT = MathHelper.sin(var2 * var2 * (float)Math.PI) * (float)Math.PI * 0.25F;
            if ((double)var2 > (double)0.75F) {
               this.DZ = 1.0F;
               this.D0 = 1.0F;
            } else {
               this.D0 *= 0.8F;
            }
         } else {
            this.DT = 0.0F;
            this.DZ *= 0.9F;
            this.D0 *= 0.99F;
         }

         if (!this.worldObj.isRemote) {
            this.motionX = (double)(this.DG * this.DZ);
            this.motionY = (double)(this.Df * this.DZ);
            this.motionZ = (double)(this.DX * this.DZ);
         }

         float var3 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.renderYawOffset += (-((float)MathHelper.atan2(this.motionX, this.motionZ)) * 180.0F / (float)Math.PI - this.renderYawOffset) * 0.1F;
         this.rotationYaw = this.renderYawOffset;
         this.Dm = (float)((double)this.Dm + Math.PI * (double)this.D0 * (double)1.5F);
         this.D4 += (-((float)MathHelper.atan2((double)var3, this.motionY)) * 180.0F / (float)Math.PI - this.D4) * 0.1F;
      } else {
         this.DT = MathHelper.abs(MathHelper.sin(this.squidRotation)) * (float)Math.PI * 0.25F;
         if (!this.worldObj.isRemote) {
            this.motionX = (double)0.0F;
            this.motionY -= 0.08;
            this.motionY *= (double)0.98F;
            this.motionZ = (double)0.0F;
         }

         this.D4 = (float)((double)this.D4 + (double)(-90.0F - this.D4) * 0.02);
      }

   }

   public void moveEntityWithHeading(float var1, float var2) {
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
   }

   public boolean getCanSpawnHere() {
      return this.posY > (double)45.0F && this.posY < (double)this.worldObj.a() && super.getCanSpawnHere();
   }

   public void handleStatusUpdate(byte var1) {
      if (var1 == 19) {
         this.squidRotation = 0.0F;
      } else {
         super.handleStatusUpdate(var1);
      }

   }

   public void D(float var1, float var2, float var3) {
      this.DG = var1;
      this.Df = var2;
      this.DX = var3;
   }

   public boolean WAlt() {
      return this.DG != 0.0F || this.Df != 0.0F || this.DX != 0.0F;
   }

   static boolean access$000(EntitySquid var0) {
      return var0.inWater;
   }
}
