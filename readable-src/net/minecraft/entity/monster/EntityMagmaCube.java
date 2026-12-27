package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityMagmaCube extends EntitySlime {
   public static final long fb = -6490165299043630864L;

   public EntityMagmaCube(World var1) {
      super(var1);
      this.isImmuneToFire = true;
   }

   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue((double)0.2F);
   }

   public boolean getCanSpawnHere() {
      return this.worldObj.getDifficulty() != EnumDifficulty.PEACEFUL;
   }

   public boolean isNotColliding() {
      return this.worldObj.checkNoEntityCollision(this.getEntityBoundingBox(), this) && this.worldObj.getCollidingBoundingBoxes(this, this.getEntityBoundingBox()).isEmpty() && !this.worldObj.isAnyLiquid(this.getEntityBoundingBox());
   }

   public int getTotalArmorValue() {
      return this.getSlimeSize() * 3;
   }

   public int getBrightnessForRender(float var1) {
      return (int)fb;
   }

   public float getBrightness(float var1) {
      return 1.0F;
   }

   public EnumParticleTypes getParticleType() {
      return EnumParticleTypes.FLAME;
   }

   public EntitySlime createInstance() {
      return new EntityMagmaCube(this.worldObj);
   }

   public Item getDropItem() {
      return Items.magma_cream;
   }

   public void dropFewItems(boolean var1, int var2) {
      Item var4 = this.getDropItem();
      if (var4 != null && this.getSlimeSize() > 1) {
         int var5 = this.rand.nextInt(4) - 2;
         if (var2 > 0) {
            var5 += this.rand.nextInt(var2 + 1);
         }

         for(int var6 = 0; var6 < var5; ++var6) {
            this.dropItem(var4, 1);
         }
      }

   }

   public boolean isBurning() {
      return false;
   }

   public int getJumpDelay() {
      return super.getJumpDelay() * 4;
   }

   public void alterSquishAmount() {
      this.squishAmount *= 0.9F;
   }

   public void jump() {
      this.motionY = (double)(0.42F + (float)this.getSlimeSize() * 0.1F);
      this.isAirBorne = true;
   }

   public void handleJumpLava() {
      this.motionY = (double)(0.22F + (float)this.getSlimeSize() * 0.05F);
      this.isAirBorne = true;
   }

   public void fall(float var1, float var2) {
   }

   public boolean WAlt() {
      return true;
   }

   public int getAttackStrength() {
      return super.getAttackStrength() + 2;
   }

   public String getJumpSound() {
      return this.getSlimeSize() > 1 ? "mob.magmacube.big" : "mob.magmacube.small";
   }

   public boolean u() {
      return true;
   }
}
