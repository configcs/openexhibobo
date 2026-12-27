package net.minecraft.client.particle;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityDiggingFX extends EntityFX {
   public IBlockState sourceState;
   public BlockPos sourcePos;

   public EntityDiggingFX(World var1, double var2, double var4, double var6, double var8, double var10, double var12, IBlockState var14) {
      super(var1, var2, var4, var6, var8, var10, var12);
      this.sourceState = var14;
      this.setParticleIcon(Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getTexture(var14));
      this.particleGravity = var14.getBlock().blockParticleGravity;
      this.particleRed = this.particleGreen = this.particleBlue = 0.6F;
      this.particleScale /= 2.0F;
   }

   public EntityDiggingFX setBlockPos(BlockPos var1) {
      this.sourcePos = var1;
      if (this.sourceState.getBlock() == Blocks.grass) {
         return this;
      } else {
         int var2 = this.sourceState.getBlock().colorMultiplier(this.worldObj, var1);
         this.particleRed *= (float)(var2 >> 16 & 255) / 255.0F;
         this.particleGreen *= (float)(var2 >> 8 & 255) / 255.0F;
         this.particleBlue *= (float)(var2 & 255) / 255.0F;
         return this;
      }
   }

   public EntityDiggingFX s() {
      this.sourcePos = new BlockPos(this.posX, this.posY, this.posZ);
      Block var1 = this.sourceState.getBlock();
      if (var1 == Blocks.grass) {
         return this;
      } else {
         int var2 = var1.getRenderColor(this.sourceState);
         this.particleRed *= (float)(var2 >> 16 & 255) / 255.0F;
         this.particleGreen *= (float)(var2 >> 8 & 255) / 255.0F;
         this.particleBlue *= (float)(var2 & 255) / 255.0F;
         return this;
      }
   }

   public int getFXLayer() {
      return 1;
   }

   public void renderParticle(WorldRenderer var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float var10 = ((float)this.particleTextureIndexX + this.Xl / 4.0F) / 16.0F;
      float var11 = var10 + 0.015609375F;
      float var12 = ((float)this.particleTextureIndexY + this.Xg / 4.0F) / 16.0F;
      float var13 = var12 + 0.015609375F;
      float var14 = 0.1F * this.particleScale;
      if (this.particleIcon != null) {
         var10 = this.particleIcon.getInterpolatedU((double)(this.Xl / 4.0F * 16.0F));
         var11 = this.particleIcon.getInterpolatedU((double)((this.Xl + 1.0F) / 4.0F * 16.0F));
         var12 = this.particleIcon.getInterpolatedV((double)(this.Xg / 4.0F * 16.0F));
         var13 = this.particleIcon.getInterpolatedV((double)((this.Xg + 1.0F) / 4.0F * 16.0F));
      }

      float var15 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)var3 - interpPosX);
      float var16 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)var3 - interpPosY);
      float var17 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)var3 - interpPosZ);
      int var18 = this.getBrightnessForRender(var3);
      int var19 = var18 >> 16 & '\uffff';
      int var20 = var18 & '\uffff';
      var1.pos((double)(var15 - var4 * var14 - var7 * var14), (double)(var16 - var5 * var14), (double)(var17 - var6 * var14 - var8 * var14)).tex((double)var10, (double)var13).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F).lightmap(var19, var20).w();
      var1.pos((double)(var15 - var4 * var14 + var7 * var14), (double)(var16 + var5 * var14), (double)(var17 - var6 * var14 + var8 * var14)).tex((double)var10, (double)var12).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F).lightmap(var19, var20).w();
      var1.pos((double)(var15 + var4 * var14 + var7 * var14), (double)(var16 + var5 * var14), (double)(var17 + var6 * var14 + var8 * var14)).tex((double)var11, (double)var12).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F).lightmap(var19, var20).w();
      var1.pos((double)(var15 + var4 * var14 - var7 * var14), (double)(var16 - var5 * var14), (double)(var17 + var6 * var14 - var8 * var14)).tex((double)var11, (double)var13).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0F).lightmap(var19, var20).w();
   }

   public int getBrightnessForRender(float var1) {
      int var2 = super.getBrightnessForRender(var1);
      int var3 = 0;
      if (this.worldObj.isBlockLoaded(this.sourcePos)) {
         var3 = this.worldObj.getCombinedLight(this.sourcePos, 0);
      }

      return var2 == 0 ? var3 : var2;
   }
}
