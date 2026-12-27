package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelGuardian;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderGuardian extends RenderLiving {
   public static final ResourceLocation GUARDIAN_TEXTURE = new ResourceLocation("textures/entity/guardian.png");
   public static final ResourceLocation GUARDIAN_ELDER_TEXTURE = new ResourceLocation("textures/entity/guardian_elder.png");
   public static final ResourceLocation GUARDIAN_BEAM_TEXTURE = new ResourceLocation("textures/entity/guardian_beam.png");
   int z;

   public RenderGuardian(RenderManager var1) {
      super(var1, new ModelGuardian(), 0.5F);
      this.z = ((ModelGuardian)this.mainModel).w();
   }

   public boolean shouldRender(EntityGuardian var1, ICamera var2, double var3, double var5, double var7) {
      if (super.shouldRender((EntityLiving)var1, var2, var3, var5, var7)) {
         return true;
      } else {
         if (var1.hasTargetedEntity()) {
            EntityLivingBase var9 = var1.getTargetedEntity();
            if (var9 != null) {
               Vec3 var10 = this.v(var9, (double)var9.height * (double)0.5F, 1.0F);
               Vec3 var11 = this.v(var1, (double)var1.getEyeHeight(), 1.0F);
               if (var2.isBoundingBoxInFrustum(AxisAlignedBB.fromBounds(var11.xCoord, var11.yCoord, var11.zCoord, var10.xCoord, var10.yCoord, var10.zCoord))) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public Vec3 v(EntityLivingBase var1, double var2, float var4) {
      double var5 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * (double)var4;
      double var7 = var2 + var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * (double)var4;
      double var9 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * (double)var4;
      return new Vec3(var5, var7, var9);
   }

   public void doRender(EntityGuardian var1, double var2, double var4, double var6, float var8, float var9) {
      if (this.z != ((ModelGuardian)this.mainModel).w()) {
         this.mainModel = new ModelGuardian();
         this.z = ((ModelGuardian)this.mainModel).w();
      }

      super.doRender((EntityLiving)var1, var2, var4, var6, var8, var9);
      EntityLivingBase var10 = var1.getTargetedEntity();
      if (var10 != null) {
         float var11 = var1.I(var9);
         Tessellator var12 = Tessellator.getInstance();
         WorldRenderer var13 = var12.getWorldRenderer();
         this.bindTexture(GUARDIAN_BEAM_TEXTURE);
         GL11.glTexParameterf(3553, 10242, 10497.0F);
         GL11.glTexParameterf(3553, 10243, 10497.0F);
         GlStateManager.disableLighting();
         GlStateManager.disableCull();
         GlStateManager.disableBlend();
         GlStateManager.depthMask(true);
         float var14 = 240.0F;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, var14, var14);
         GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
         float var15 = (float)var1.worldObj.j() + var9;
         float var16 = var15 * 0.5F % 1.0F;
         float var17 = var1.getEyeHeight();
         GlStateManager.pushMatrix();
         GlStateManager.translate((float)var2, (float)var4 + var17, (float)var6);
         Vec3 var18 = this.v(var10, (double)var10.height * (double)0.5F, var9);
         Vec3 var19 = this.v(var1, (double)var17, var9);
         Vec3 var20 = var18.subtract(var19);
         double var21 = var20.lengthVector() + (double)1.0F;
         var20 = var20.normalize();
         float var23 = (float)Math.acos(var20.yCoord);
         float var24 = (float)Math.atan2(var20.zCoord, var20.xCoord);
         GlStateManager.rotate((((float)Math.PI / 2F) + -var24) * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(var23 * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         byte var25 = 1;
         double var26 = (double)var15 * 0.05 * ((double)1.0F - (double)(var25 & 1) * (double)2.5F);
         var13.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         float var28 = var11 * var11;
         int var29 = 64 + (int)(var28 * 240.0F);
         int var30 = 32 + (int)(var28 * 192.0F);
         int var31 = 128 - (int)(var28 * 64.0F);
         double var32 = (double)var25 * 0.2;
         double var34 = var32 * 1.41;
         double var36 = (double)0.0F + Math.cos(var26 + 2.356194490192345) * var34;
         double var38 = (double)0.0F + Math.sin(var26 + 2.356194490192345) * var34;
         double var40 = (double)0.0F + Math.cos(var26 + (Math.PI / 4D)) * var34;
         double var42 = (double)0.0F + Math.sin(var26 + (Math.PI / 4D)) * var34;
         double var44 = (double)0.0F + Math.cos(var26 + 3.9269908169872414) * var34;
         double var46 = (double)0.0F + Math.sin(var26 + 3.9269908169872414) * var34;
         double var48 = (double)0.0F + Math.cos(var26 + 5.497787143782138) * var34;
         double var50 = (double)0.0F + Math.sin(var26 + 5.497787143782138) * var34;
         double var52 = (double)0.0F + Math.cos(var26 + Math.PI) * var32;
         double var54 = (double)0.0F + Math.sin(var26 + Math.PI) * var32;
         double var56 = (double)0.0F + Math.cos(var26 + (double)0.0F) * var32;
         double var58 = (double)0.0F + Math.sin(var26 + (double)0.0F) * var32;
         double var60 = (double)0.0F + Math.cos(var26 + (Math.PI / 2D)) * var32;
         double var62 = (double)0.0F + Math.sin(var26 + (Math.PI / 2D)) * var32;
         double var64 = (double)0.0F + Math.cos(var26 + (Math.PI * 1.5D)) * var32;
         double var66 = (double)0.0F + Math.sin(var26 + (Math.PI * 1.5D)) * var32;
         double var68 = (double)0.0F;
         double var70 = 0.4999;
         double var72 = (double)(-1.0F + var16);
         double var74 = var21 * ((double)0.5F / var32) + var72;
         var13.pos(var52, var21, var54).tex(0.4999, var74).color(var29, var30, var31, 255).w();
         var13.pos(var52, (double)0.0F, var54).tex(0.4999, var72).color(var29, var30, var31, 255).w();
         var13.pos(var56, (double)0.0F, var58).tex((double)0.0F, var72).color(var29, var30, var31, 255).w();
         var13.pos(var56, var21, var58).tex((double)0.0F, var74).color(var29, var30, var31, 255).w();
         var13.pos(var60, var21, var62).tex(0.4999, var74).color(var29, var30, var31, 255).w();
         var13.pos(var60, (double)0.0F, var62).tex(0.4999, var72).color(var29, var30, var31, 255).w();
         var13.pos(var64, (double)0.0F, var66).tex((double)0.0F, var72).color(var29, var30, var31, 255).w();
         var13.pos(var64, var21, var66).tex((double)0.0F, var74).color(var29, var30, var31, 255).w();
         double var76 = (double)0.0F;
         if (var1.ticksExisted % 2 == 0) {
            var76 = (double)0.5F;
         }

         var13.pos(var36, var21, var38).tex((double)0.5F, var76 + (double)0.5F).color(var29, var30, var31, 255).w();
         var13.pos(var40, var21, var42).tex((double)1.0F, var76 + (double)0.5F).color(var29, var30, var31, 255).w();
         var13.pos(var48, var21, var50).tex((double)1.0F, var76).color(var29, var30, var31, 255).w();
         var13.pos(var44, var21, var46).tex((double)0.5F, var76).color(var29, var30, var31, 255).w();
         var12.draw();
         GlStateManager.popMatrix();
      }

   }

   public void preRenderCallback(EntityGuardian var1, float var2) {
      if (var1.isElder()) {
         GlStateManager.scale(2.35F, 2.35F, 2.35F);
      }

   }

   public ResourceLocation getEntityTexture(EntityGuardian var1) {
      return var1.isElder() ? GUARDIAN_ELDER_TEXTURE : GUARDIAN_TEXTURE;
   }

   public void doRender(EntityLiving var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityGuardian)var1, var2, var4, var6, var8, var9);
   }

   public boolean shouldRender(EntityLiving var1, ICamera var2, double var3, double var5, double var7) {
      return this.shouldRender((EntityGuardian)var1, var2, var3, var5, var7);
   }

   public void preRenderCallback(EntityLivingBase var1, float var2) {
      this.preRenderCallback((EntityGuardian)var1, var2);
   }

   public void doRender(EntityLivingBase var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityGuardian)var1, var2, var4, var6, var8, var9);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityGuardian)var1);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityGuardian)var1, var2, var4, var6, var8, var9);
   }

   public boolean shouldRender(Entity var1, ICamera var2, double var3, double var5, double var7) {
      return this.shouldRender((EntityGuardian)var1, var2, var3, var5, var7);
   }
}
