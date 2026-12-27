package net.minecraft.client.particle;

import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityDropParticleFX extends EntityFX {
   public Material materialType;
   public int bobTimer;
   public static final long cb = -8010632899218898904L;

   public EntityDropParticleFX(World var1, double var2, double var4, double var6, Material var8) {
      super(var1, var2, var4, var6, (double)0.0F, (double)0.0F, (double)0.0F);
      this.motionX = this.motionY = this.motionZ = (double)0.0F;
      if (var8 == Material.water) {
         this.particleRed = 0.0F;
         this.particleGreen = 0.0F;
         this.particleBlue = 1.0F;
      } else {
         this.particleRed = 1.0F;
         this.particleGreen = 0.0F;
         this.particleBlue = 0.0F;
      }

      this.setParticleTextureIndex(113);
      this.setSize(0.01F, 0.01F);
      this.particleGravity = 0.06F;
      this.materialType = var8;
      this.bobTimer = (int)cb;
      this.particleMaxAge = (int)((double)64.0F / (Math.random() * 0.8 + 0.2));
      this.motionX = this.motionY = this.motionZ = (double)0.0F;
   }

   public int getBrightnessForRender(float var1) {
      return this.materialType == Material.water ? super.getBrightnessForRender(var1) : 257;
   }

   public float getBrightness(float var1) {
      return this.materialType == Material.water ? super.getBrightness(var1) : 1.0F;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.materialType == Material.water) {
         this.particleRed = 0.2F;
         this.particleGreen = 0.3F;
         this.particleBlue = 1.0F;
      } else {
         this.particleRed = 1.0F;
         this.particleGreen = 16.0F / (float)(40 - this.bobTimer + 16);
         this.particleBlue = 4.0F / (float)(40 - this.bobTimer + 8);
      }

      this.motionY -= (double)this.particleGravity;
      if (this.bobTimer-- > 0) {
         this.motionX *= 0.02;
         this.motionY *= 0.02;
         this.motionZ *= 0.02;
         this.setParticleTextureIndex(113);
      } else {
         this.setParticleTextureIndex(112);
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= (double)0.98F;
      this.motionY *= (double)0.98F;
      this.motionZ *= (double)0.98F;
      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }

      if (this.onGround) {
         if (this.materialType == Material.water) {
            this.setDead();
            this.worldObj.spawnParticle(EnumParticleTypes.WATER_SPLASH, this.posX, this.posY, this.posZ, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
         } else {
            this.setParticleTextureIndex(114);
         }

         this.motionX *= (double)0.7F;
         this.motionZ *= (double)0.7F;
      }

      BlockPos var2 = new BlockPos(this);
      IBlockState var3 = this.worldObj.getBlockState(var2);
      Material var4 = var3.getBlock().getMaterial();
      if (var4.isLiquid() || var4.isSolid()) {
         double var5 = (double)0.0F;
         if (var3.getBlock() instanceof BlockLiquid) {
            var5 = (double)BlockLiquid.getLiquidHeightPercent((Integer)var3.getValue(BlockLiquid.LEVEL));
         }

         double var7 = (double)(MathHelper.floorDouble(this.posY) + 1) - var5;
         if (this.posY < var7) {
            this.setDead();
         }
      }

   }
}
