package net.minecraft.client.particle;

import net.minecraft.block.material.Material;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityBubbleFX extends EntityFX {
   public EntityBubbleFX(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      super(var1, var2, var4, var6, var8, var10, var12);
      this.particleRed = 1.0F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.setParticleTextureIndex(32);
      this.setSize(0.02F, 0.02F);
      this.particleScale *= this.rand.nextFloat() * 0.6F + 0.2F;
      this.motionX = var8 * (double)0.2F + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.02F;
      this.motionY = var10 * (double)0.2F + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.02F;
      this.motionZ = var12 * (double)0.2F + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.02F;
      this.particleMaxAge = (int)((double)8.0F / (Math.random() * 0.8 + 0.2));
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY += 0.002;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= (double)0.85F;
      this.motionY *= (double)0.85F;
      this.motionZ *= (double)0.85F;
      if (this.worldObj.getBlockState(new BlockPos(this)).getBlock().getMaterial() != Material.water) {
         this.setDead();
      }

      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }

   }
}
