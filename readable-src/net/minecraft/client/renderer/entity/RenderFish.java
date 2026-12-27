package net.minecraft.client.renderer.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

public class RenderFish extends Render {
   public static final ResourceLocation FISH_PARTICLES;

   public RenderFish(RenderManager var1) {
      super(var1);
   }

   public void doRender(EntityFishHook var1, double var2, double var4, double var6, float var8, float var9) {
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var2, (float)var4, (float)var6);
      GlStateManager.enableRescaleNormal();
      GlStateManager.scale(0.5F, 0.5F, 0.5F);
      this.bindEntityTexture(var1);
      Tessellator var11 = Tessellator.getInstance();
      WorldRenderer var12 = var11.getWorldRenderer();
      boolean var13 = true;
      boolean var14 = true;
      float var15 = 0.0625F;
      float var16 = 0.125F;
      float var17 = 0.125F;
      float var18 = 0.1875F;
      float var19 = 1.0F;
      float var20 = 0.5F;
      float var21 = 0.5F;
      RenderManager var10001 = this.renderManager;
      GlStateManager.rotate(180.0F - RenderManager.j, 0.0F, 1.0F, 0.0F);
      RenderManager var10000 = this.renderManager;
      GlStateManager.rotate(-RenderManager.e, 1.0F, 0.0F, 0.0F);
      var12.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
      var12.pos((double)-0.5F, (double)-0.5F, (double)0.0F).tex((double)0.0625F, (double)0.1875F).normal(0.0F, 1.0F, 0.0F).w();
      var12.pos((double)0.5F, (double)-0.5F, (double)0.0F).tex((double)0.125F, (double)0.1875F).normal(0.0F, 1.0F, 0.0F).w();
      var12.pos((double)0.5F, (double)0.5F, (double)0.0F).tex((double)0.125F, (double)0.125F).normal(0.0F, 1.0F, 0.0F).w();
      var12.pos((double)-0.5F, (double)0.5F, (double)0.0F).tex((double)0.0625F, (double)0.125F).normal(0.0F, 1.0F, 0.0F).w();
      var11.draw();
      GlStateManager.disableRescaleNormal();
      GlStateManager.popMatrix();
      if (var1.angler != null) {
         float var22 = var1.angler.getSwingProgress(var9);
         float var23 = MathHelper.sin(MathHelper.sqrt_float(var22) * (float)Math.PI);
         Vec3 var24 = new Vec3(-0.36, 0.03, 0.35);
         var24 = var24.d(-(var1.angler.prevRotationPitch + (var1.angler.rotationPitch - var1.angler.prevRotationPitch) * var9) * (float)Math.PI / 180.0F);
         var24 = var24.W(-(var1.angler.prevRotationYaw + (var1.angler.rotationYaw - var1.angler.prevRotationYaw) * var9) * (float)Math.PI / 180.0F);
         var24 = var24.W(var23 * 0.5F);
         var24 = var24.d(-var23 * 0.7F);
         double var25 = var1.angler.prevPosX + (var1.angler.posX - var1.angler.prevPosX) * (double)var9 + var24.xCoord;
         double var27 = var1.angler.prevPosY + (var1.angler.posY - var1.angler.prevPosY) * (double)var9 + var24.yCoord;
         double var29 = var1.angler.prevPosZ + (var1.angler.posZ - var1.angler.prevPosZ) * (double)var9 + var24.zCoord;
         double var31 = (double)var1.angler.getEyeHeight();
         if (this.renderManager.options != null && this.renderManager.options.thirdPersonView > 0 || var1.angler != Minecraft.getMinecraft().thePlayer) {
            float var33 = (var1.angler.prevRenderYawOffset + (var1.angler.renderYawOffset - var1.angler.prevRenderYawOffset) * var9) * (float)Math.PI / 180.0F;
            double var34 = (double)MathHelper.sin(var33);
            double var36 = (double)MathHelper.cos(var33);
            double var38 = 0.35;
            double var40 = 0.8;
            var25 = var1.angler.prevPosX + (var1.angler.posX - var1.angler.prevPosX) * (double)var9 - var36 * 0.35 - var34 * 0.8;
            var27 = var1.angler.prevPosY + var31 + (var1.angler.posY - var1.angler.prevPosY) * (double)var9 - 0.45;
            var29 = var1.angler.prevPosZ + (var1.angler.posZ - var1.angler.prevPosZ) * (double)var9 - var34 * 0.35 + var36 * 0.8;
            var31 = var1.angler.isSneaking() ? (double)-0.1875F : (double)0.0F;
         }

         double var52 = var1.prevPosX + (var1.posX - var1.prevPosX) * (double)var9;
         double var35 = var1.prevPosY + (var1.posY - var1.prevPosY) * (double)var9 + (double)0.25F;
         double var37 = var1.prevPosZ + (var1.posZ - var1.prevPosZ) * (double)var9;
         double var39 = (double)((float)(var25 - var52));
         double var41 = (double)((float)(var27 - var35)) + var31;
         double var43 = (double)((float)(var29 - var37));
         GlStateManager.disableTexture2D();
         GlStateManager.disableLighting();
         var12.begin(3, DefaultVertexFormats.POSITION_COLOR);
         boolean var45 = true;

         for(int var46 = 0; var46 <= 16; ++var46) {
            float var47 = (float)var46 / 16.0F;
            var12.pos(var2 + var39 * (double)var47, var4 + var41 * (double)(var47 * var47 + var47) * (double)0.5F + (double)0.25F, var6 + var43 * (double)var47).color(0, 0, 0, 255).w();
         }

         var11.draw();
         GlStateManager.enableLighting();
         GlStateManager.enableTexture2D();
         super.doRender(var1, var2, var4, var6, var8, var9);
      }

   }

   public ResourceLocation getEntityTexture(EntityFishHook var1) {
      return FISH_PARTICLES;
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityFishHook)var1);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityFishHook)var1, var2, var4, var6, var8, var9);
   }

   static {
      String var0 = "textures/particle/particles.png";
      FISH_PARTICLES = new ResourceLocation(var0);
   }
}
