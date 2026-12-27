package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderArrow extends Render {
   public static final ResourceLocation arrowTextures;

   public RenderArrow(RenderManager var1) {
      super(var1);
   }

   public void doRender(EntityArrow var1, double var2, double var4, double var6, float var8, float var9) {
      this.bindEntityTexture(var1);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var2, (float)var4, (float)var6);
      GlStateManager.rotate(var1.prevRotationYaw + (var1.rotationYaw - var1.prevRotationYaw) * var9 - 90.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(var1.prevRotationPitch + (var1.rotationPitch - var1.prevRotationPitch) * var9, 0.0F, 0.0F, 1.0F);
      Tessellator var11 = Tessellator.getInstance();
      WorldRenderer var12 = var11.getWorldRenderer();
      byte var13 = 0;
      float var14 = 0.0F;
      float var15 = 0.5F;
      float var16 = (float)(0 + var13 * 10) / 32.0F;
      float var17 = (float)(5 + var13 * 10) / 32.0F;
      float var18 = 0.0F;
      float var19 = 0.15625F;
      float var20 = (float)(5 + var13 * 10) / 32.0F;
      float var21 = (float)(10 + var13 * 10) / 32.0F;
      float var22 = 0.05625F;
      GlStateManager.enableRescaleNormal();
      float var23 = (float)var1.arrowShake - var9;
      if (var23 > 0.0F) {
         float var24 = -MathHelper.sin(var23 * 3.0F) * var23;
         GlStateManager.rotate(var24, 0.0F, 0.0F, 1.0F);
      }

      GlStateManager.rotate(45.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.scale(var22, var22, var22);
      GlStateManager.translate(-4.0F, 0.0F, 0.0F);
      GL11.glNormal3f(var22, 0.0F, 0.0F);
      var12.begin(7, DefaultVertexFormats.POSITION_TEX);
      var12.pos((double)-7.0F, (double)-2.0F, (double)-2.0F).tex((double)var18, (double)var20).w();
      var12.pos((double)-7.0F, (double)-2.0F, (double)2.0F).tex((double)var19, (double)var20).w();
      var12.pos((double)-7.0F, (double)2.0F, (double)2.0F).tex((double)var19, (double)var21).w();
      var12.pos((double)-7.0F, (double)2.0F, (double)-2.0F).tex((double)var18, (double)var21).w();
      var11.draw();
      GL11.glNormal3f(-var22, 0.0F, 0.0F);
      var12.begin(7, DefaultVertexFormats.POSITION_TEX);
      var12.pos((double)-7.0F, (double)2.0F, (double)-2.0F).tex((double)var18, (double)var20).w();
      var12.pos((double)-7.0F, (double)2.0F, (double)2.0F).tex((double)var19, (double)var20).w();
      var12.pos((double)-7.0F, (double)-2.0F, (double)2.0F).tex((double)var19, (double)var21).w();
      var12.pos((double)-7.0F, (double)-2.0F, (double)-2.0F).tex((double)var18, (double)var21).w();
      var11.draw();

      for(int var25 = 0; var25 < 4; ++var25) {
         GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glNormal3f(0.0F, 0.0F, var22);
         var12.begin(7, DefaultVertexFormats.POSITION_TEX);
         var12.pos((double)-8.0F, (double)-2.0F, (double)0.0F).tex((double)var14, (double)var16).w();
         var12.pos((double)8.0F, (double)-2.0F, (double)0.0F).tex((double)var15, (double)var16).w();
         var12.pos((double)8.0F, (double)2.0F, (double)0.0F).tex((double)var15, (double)var17).w();
         var12.pos((double)-8.0F, (double)2.0F, (double)0.0F).tex((double)var14, (double)var17).w();
         var11.draw();
      }

      GlStateManager.disableRescaleNormal();
      GlStateManager.popMatrix();
      super.doRender(var1, var2, var4, var6, var8, var9);
   }

   public ResourceLocation getEntityTexture(EntityArrow var1) {
      return arrowTextures;
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityArrow)var1);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityArrow)var1, var2, var4, var6, var8, var9);
   }

   static {
      String var0 = "textures/entity/arrow.png";
      arrowTextures = new ResourceLocation(var0);
   }
}
