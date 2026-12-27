package net.minecraft.client.renderer.entity.layers;

import java.util.Random;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MathHelper;

public class LayerArrow implements LayerRenderer {
   public final RendererLivingEntity l;

   public LayerArrow(RendererLivingEntity var1) {
      this.l = var1;
   }

   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      int var10 = var1.getArrowCountInEntity();
      if (var10 > 0) {
         EntityArrow var11 = new EntityArrow(var1.worldObj, var1.posX, var1.posY, var1.posZ);
         Random var12 = new Random((long)var1.getEntityId());
         RenderHelper.disableStandardItemLighting();

         for(int var13 = 0; var13 < var10; ++var13) {
            GlStateManager.pushMatrix();
            ModelRenderer var14 = this.l.getMainModel().getRandomModelBox(var12);
            ModelBox var15 = (ModelBox)var14.cubeList.get(var12.nextInt(var14.cubeList.size()));
            var14.postRender(0.0625F);
            float var16 = var12.nextFloat();
            float var17 = var12.nextFloat();
            float var18 = var12.nextFloat();
            float var19 = (var15.o + (var15.D - var15.o) * var16) / 16.0F;
            float var20 = (var15.x + (var15.I - var15.x) * var17) / 16.0F;
            float var21 = (var15.S + (var15.l - var15.S) * var18) / 16.0F;
            GlStateManager.translate(var19, var20, var21);
            var16 = var16 * 2.0F - 1.0F;
            var17 = var17 * 2.0F - 1.0F;
            var18 = var18 * 2.0F - 1.0F;
            var16 *= -1.0F;
            var17 *= -1.0F;
            var18 *= -1.0F;
            float var22 = MathHelper.sqrt_float(var16 * var16 + var18 * var18);
            var11.prevRotationYaw = var11.rotationYaw = (float)(Math.atan2((double)var16, (double)var18) * (double)180.0F / Math.PI);
            var11.prevRotationPitch = var11.rotationPitch = (float)(Math.atan2((double)var17, (double)var22) * (double)180.0F / Math.PI);
            double var23 = (double)0.0F;
            double var25 = (double)0.0F;
            double var27 = (double)0.0F;
            this.l.getRenderManager().renderEntityWithPosYaw(var11, var23, var25, var27, 0.0F, var4);
            GlStateManager.popMatrix();
         }

         RenderHelper.enableStandardItemLighting();
      }

   }

   public boolean shouldCombineTextures() {
      return false;
   }
}
