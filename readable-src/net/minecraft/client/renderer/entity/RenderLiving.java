package net.minecraft.client.renderer.entity;

import client.minecraft.Shaders;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.src.Config;

public abstract class RenderLiving extends RendererLivingEntity {
   public RenderLiving(RenderManager var1, ModelBase var2, float var3) {
      super(var1, var2, var3);
   }

   public boolean canRenderName(EntityLiving var1) {
      return super.canRenderName((EntityLivingBase)var1) && (var1.getAlwaysRenderNameTagForRender() || var1.hasCustomName() && var1 == this.renderManager.pointedEntity);
   }

   public boolean shouldRender(EntityLiving var1, ICamera var2, double var3, double var5, double var7) {
      if (super.shouldRender(var1, var2, var3, var5, var7)) {
         return true;
      } else if (var1.getLeashed() && var1.getLeashedToEntity() != null) {
         Entity var9 = var1.getLeashedToEntity();
         return var2.isBoundingBoxInFrustum(var9.getEntityBoundingBox());
      } else {
         return false;
      }
   }

   public void doRender(EntityLiving var1, double var2, double var4, double var6, float var8, float var9) {
      super.doRender((EntityLivingBase)var1, var2, var4, var6, var8, var9);
      this.renderLeash(var1, var2, var4, var6, var8, var9);
   }

   public void setLightmap(EntityLiving var1, float var2) {
      int var3 = var1.getBrightnessForRender(var2);
      int var4 = var3 % 65536;
      int var5 = var3 / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)var4 / 1.0F, (float)var5 / 1.0F);
   }

   public double interpolateValue(double var1, double var3, double var5) {
      return var1 + (var3 - var1) * var5;
   }

   public void renderLeash(EntityLiving var1, double var2, double var4, double var6, float var8, float var9) {
      if (!Config.isShaders() || !Shaders.isShadowPass) {
         Entity var11 = var1.getLeashedToEntity();
         if (var11 != null) {
            var4 -= (1.6 - (double)var1.height) * (double)0.5F;
            Tessellator var12 = Tessellator.getInstance();
            WorldRenderer var13 = var12.getWorldRenderer();
            double var14 = this.interpolateValue((double)var11.prevRotationYaw, (double)var11.rotationYaw, (double)(var9 * 0.5F)) * (double)((float)Math.PI / 180F);
            double var16 = this.interpolateValue((double)var11.prevRotationPitch, (double)var11.rotationPitch, (double)(var9 * 0.5F)) * (double)((float)Math.PI / 180F);
            double var18 = Math.cos(var14);
            double var20 = Math.sin(var14);
            double var22 = Math.sin(var16);
            if (var11 instanceof EntityHanging) {
               var18 = (double)0.0F;
               var20 = (double)0.0F;
               var22 = (double)-1.0F;
            }

            double var24 = Math.cos(var16);
            double var26 = this.interpolateValue(var11.prevPosX, var11.posX, (double)var9) - var18 * 0.7 - var20 * (double)0.5F * var24;
            double var28 = this.interpolateValue(var11.prevPosY + (double)var11.getEyeHeight() * 0.7, var11.posY + (double)var11.getEyeHeight() * 0.7, (double)var9) - var22 * (double)0.5F - (double)0.25F;
            double var30 = this.interpolateValue(var11.prevPosZ, var11.posZ, (double)var9) - var20 * 0.7 + var18 * (double)0.5F * var24;
            double var32 = this.interpolateValue((double)var1.prevRenderYawOffset, (double)var1.renderYawOffset, (double)var9) * (double)((float)Math.PI / 180F) + (Math.PI / 2D);
            var18 = Math.cos(var32) * (double)var1.width * 0.4;
            var20 = Math.sin(var32) * (double)var1.width * 0.4;
            double var34 = this.interpolateValue(var1.prevPosX, var1.posX, (double)var9) + var18;
            double var36 = this.interpolateValue(var1.prevPosY, var1.posY, (double)var9);
            double var38 = this.interpolateValue(var1.prevPosZ, var1.posZ, (double)var9) + var20;
            var2 += var18;
            var6 += var20;
            double var40 = (double)((float)(var26 - var34));
            double var42 = (double)((float)(var28 - var36));
            double var44 = (double)((float)(var30 - var38));
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            if (Config.isShaders()) {
               Shaders.beginLeash();
            }

            boolean var46 = true;
            double var47 = 0.025;
            var13.begin(5, DefaultVertexFormats.POSITION_COLOR);

            for(int var49 = 0; var49 <= 24; ++var49) {
               float var50 = 0.5F;
               float var51 = 0.4F;
               float var52 = 0.3F;
               if (var49 % 2 == 0) {
                  var50 *= 0.7F;
                  var51 *= 0.7F;
                  var52 *= 0.7F;
               }

               float var53 = (float)var49 / 24.0F;
               var13.pos(var2 + var40 * (double)var53 + (double)0.0F, var4 + var42 * (double)(var53 * var53 + var53) * (double)0.5F + (double)((24.0F - (float)var49) / 18.0F + 0.125F), var6 + var44 * (double)var53).color(var50, var51, var52, 1.0F).w();
               var13.pos(var2 + var40 * (double)var53 + 0.025, var4 + var42 * (double)(var53 * var53 + var53) * (double)0.5F + (double)((24.0F - (float)var49) / 18.0F + 0.125F) + 0.025, var6 + var44 * (double)var53).color(var50, var51, var52, 1.0F).w();
            }

            var12.draw();
            var13.begin(5, DefaultVertexFormats.POSITION_COLOR);

            for(int var59 = 0; var59 <= 24; ++var59) {
               float var60 = 0.5F;
               float var61 = 0.4F;
               float var62 = 0.3F;
               if (var59 % 2 == 0) {
                  var60 *= 0.7F;
                  var61 *= 0.7F;
                  var62 *= 0.7F;
               }

               float var63 = (float)var59 / 24.0F;
               var13.pos(var2 + var40 * (double)var63 + (double)0.0F, var4 + var42 * (double)(var63 * var63 + var63) * (double)0.5F + (double)((24.0F - (float)var59) / 18.0F + 0.125F) + 0.025, var6 + var44 * (double)var63).color(var60, var61, var62, 1.0F).w();
               var13.pos(var2 + var40 * (double)var63 + 0.025, var4 + var42 * (double)(var63 * var63 + var63) * (double)0.5F + (double)((24.0F - (float)var59) / 18.0F + 0.125F), var6 + var44 * (double)var63 + 0.025).color(var60, var61, var62, 1.0F).w();
            }

            var12.draw();
            if (Config.isShaders()) {
               Shaders.endLeash();
            }

            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.enableCull();
         }
      }

   }

   public boolean canRenderName(EntityLivingBase var1) {
      return this.canRenderName((EntityLiving)var1);
   }

   public void doRender(EntityLivingBase var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityLiving)var1, var2, var4, var6, var8, var9);
   }

   public boolean canRenderName(Entity var1) {
      return this.canRenderName((EntityLiving)var1);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityLiving)var1, var2, var4, var6, var8, var9);
   }

   public boolean shouldRender(Entity var1, ICamera var2, double var3, double var5, double var7) {
      return this.shouldRender((EntityLiving)var1, var2, var3, var5, var7);
   }
}
