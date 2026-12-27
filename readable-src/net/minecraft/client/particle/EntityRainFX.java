package net.minecraft.client.particle;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityRainFX extends EntityFX {
   public EntityRainFX(World var1, double var2, double var4, double var6) {
      super(var1, var2, var4, var6, (double)0.0F, (double)0.0F, (double)0.0F);
      this.motionX *= (double)0.3F;
      this.motionY = Math.random() * (double)0.2F + (double)0.1F;
      this.motionZ *= (double)0.3F;
      this.particleRed = 1.0F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.setParticleTextureIndex(19 + this.rand.nextInt(4));
      this.setSize(0.01F, 0.01F);
      this.particleGravity = 0.06F;
      this.particleMaxAge = (int)((double)8.0F / (Math.random() * 0.8 + 0.2));
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY -= (double)this.particleGravity;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= (double)0.98F;
      this.motionY *= (double)0.98F;
      this.motionZ *= (double)0.98F;
      if (this.particleMaxAge-- <= 0) {
         this.setDead();
      }

      if (this.onGround) {
         if (Math.random() < (double)0.5F) {
            this.setDead();
         }

         this.motionX *= (double)0.7F;
         this.motionZ *= (double)0.7F;
      }

      BlockPos var2 = new BlockPos(this);
      IBlockState var3 = this.worldObj.getBlockState(var2);
      Block var4 = var3.getBlock();
      var4.setBlockBoundsBasedOnState(this.worldObj, var2);
      Material var5 = var3.getBlock().getMaterial();
      if (var5.isLiquid() || var5.isSolid()) {
         double var6 = (double)0.0F;
         if (var3.getBlock() instanceof BlockLiquid) {
            var6 = (double)(1.0F - BlockLiquid.getLiquidHeightPercent((Integer)var3.getValue(BlockLiquid.LEVEL)));
         } else {
            var6 = var4.getBlockBoundsMaxY();
         }

         double var8 = (double)MathHelper.floorDouble(this.posY) + var6;
         if (this.posY < var8) {
            this.setDead();
         }
      }

   }
}
