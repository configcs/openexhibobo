package net.minecraft.client.renderer.entity.layers;

import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;

public class LayerEnderDragonDeath implements LayerRenderer {
   public static final long a = 432L;

   public void doRenderLayer(EntityDragon var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (var1.deathTicks > 0) {
         Tessellator var10 = Tessellator.getInstance();
         WorldRenderer var11 = var10.getWorldRenderer();
         RenderHelper.disableStandardItemLighting();
         float var12 = ((float)var1.deathTicks + var4) / 200.0F;
         float var13 = 0.0F;
         if (var12 > 0.8F) {
            var13 = (var12 - 0.8F) / 0.2F;
         }

         Random var14 = new Random(a);
         GlStateManager.disableTexture2D();
         GlStateManager.shadeModel(7425);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 1);
         GlStateManager.disableAlpha();
         GlStateManager.enableCull();
         GlStateManager.depthMask(false);
         GlStateManager.pushMatrix();
         GlStateManager.translate(0.0F, -1.0F, -2.0F);

         for(int var15 = 0; (float)var15 < (var12 + var12 * var12) / 2.0F * 60.0F; ++var15) {
            GlStateManager.rotate(var14.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(var14.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(var14.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(var14.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(var14.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(var14.nextFloat() * 360.0F + var12 * 90.0F, 0.0F, 0.0F, 1.0F);
            float var16 = var14.nextFloat() * 20.0F + 5.0F + var13 * 10.0F;
            float var17 = var14.nextFloat() * 2.0F + 1.0F + var13 * 2.0F;
            var11.begin(6, DefaultVertexFormats.POSITION_COLOR);
            var11.pos((double)0.0F, (double)0.0F, (double)0.0F).color(255, 255, 255, (int)(255.0F * (1.0F - var13))).w();
            var11.pos(-0.866 * (double)var17, (double)var16, (double)(-0.5F * var17)).color(255, 0, 255, 0).w();
            var11.pos(0.866 * (double)var17, (double)var16, (double)(-0.5F * var17)).color(255, 0, 255, 0).w();
            var11.pos((double)0.0F, (double)var16, (double)(1.0F * var17)).color(255, 0, 255, 0).w();
            var11.pos(-0.866 * (double)var17, (double)var16, (double)(-0.5F * var17)).color(255, 0, 255, 0).w();
            var10.draw();
         }

         GlStateManager.popMatrix();
         GlStateManager.depthMask(true);
         GlStateManager.disableCull();
         GlStateManager.disableBlend();
         GlStateManager.shadeModel(7424);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableTexture2D();
         GlStateManager.enableAlpha();
         RenderHelper.enableStandardItemLighting();
      }

   }

   public boolean shouldCombineTextures() {
      return false;
   }

   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.doRenderLayer((EntityDragon)var1, var2, var3, var4, var5, var6, var7, var8);
   }
}
