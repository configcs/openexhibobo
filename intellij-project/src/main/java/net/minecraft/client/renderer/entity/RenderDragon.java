package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.layers.LayerEnderDragonDeath;
import net.minecraft.client.renderer.entity.layers.LayerEnderDragonEyes;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderDragon extends RenderLiving {
   public static final ResourceLocation enderDragonCrystalBeamTextures = new ResourceLocation("textures/entity/endercrystal/endercrystal_beam.png");
   public static final ResourceLocation enderDragonExplodingTextures = new ResourceLocation("textures/entity/enderdragon/dragon_exploding.png");
   public static final ResourceLocation enderDragonTextures = new ResourceLocation("textures/entity/enderdragon/dragon.png");
   public ModelDragon modelDragon;

   public RenderDragon(RenderManager var1) {
      super(var1, new ModelDragon(0.0F), 0.5F);
      this.modelDragon = (ModelDragon)this.mainModel;
      this.addLayer(new LayerEnderDragonEyes(this));
      this.addLayer(new LayerEnderDragonDeath());
   }

   public void rotateCorpse(EntityDragon var1, float var2, float var3, float var4) {
      float var5 = (float)var1.getMovementOffsets(7, var4)[0];
      float var6 = (float)(var1.getMovementOffsets(5, var4)[1] - var1.getMovementOffsets(10, var4)[1]);
      GlStateManager.rotate(-var5, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(var6 * 10.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, 1.0F);
      if (var1.deathTime > 0) {
         float var7 = ((float)var1.deathTime + var4 - 1.0F) / 20.0F * 1.6F;
         var7 = MathHelper.sqrt_float(var7);
         if (var7 > 1.0F) {
            var7 = 1.0F;
         }

         GlStateManager.rotate(var7 * this.getDeathMaxRotation(var1), 0.0F, 0.0F, 1.0F);
      }

   }

   public void renderModel(EntityDragon var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      if (var1.deathTicks > 0) {
         float var8 = (float)var1.deathTicks / 200.0F;
         GlStateManager.depthFunc(515);
         GlStateManager.enableAlpha();
         GlStateManager.alphaFunc(516, var8);
         this.bindTexture(enderDragonExplodingTextures);
         this.mainModel.render(var1, var2, var3, var4, var5, var6, var7);
         GlStateManager.alphaFunc(516, 0.1F);
         GlStateManager.depthFunc(514);
      }

      this.bindEntityTexture(var1);
      this.mainModel.render(var1, var2, var3, var4, var5, var6, var7);
      if (var1.hurtTime > 0) {
         GlStateManager.depthFunc(514);
         GlStateManager.disableTexture2D();
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         GlStateManager.color(1.0F, 0.0F, 0.0F, 0.5F);
         this.mainModel.render(var1, var2, var3, var4, var5, var6, var7);
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
         GlStateManager.depthFunc(515);
      }

   }

   public void doRender(EntityDragon var1, double var2, double var4, double var6, float var8, float var9) {
      BossStatus.setBossStatus(var1, false);
      super.doRender((EntityLiving)var1, var2, var4, var6, var8, var9);
      if (var1.healingEnderCrystal != null) {
         this.drawRechargeRay(var1, var2, var4, var6, var9);
      }

   }

   public void drawRechargeRay(EntityDragon var1, double var2, double var4, double var6, float var8) {
      float var10 = (float)var1.healingEnderCrystal.innerRotation + var8;
      float var11 = MathHelper.sin(var10 * 0.2F) / 2.0F + 0.5F;
      var11 = (var11 * var11 + var11) * 0.2F;
      float var12 = (float)(var1.healingEnderCrystal.posX - var1.posX - (var1.prevPosX - var1.posX) * (double)(1.0F - var8));
      float var13 = (float)((double)var11 + var1.healingEnderCrystal.posY - (double)1.0F - var1.posY - (var1.prevPosY - var1.posY) * (double)(1.0F - var8));
      float var14 = (float)(var1.healingEnderCrystal.posZ - var1.posZ - (var1.prevPosZ - var1.posZ) * (double)(1.0F - var8));
      float var15 = MathHelper.sqrt_float(var12 * var12 + var14 * var14);
      float var16 = MathHelper.sqrt_float(var12 * var12 + var13 * var13 + var14 * var14);
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var2, (float)var4 + 2.0F, (float)var6);
      GlStateManager.rotate((float)(-Math.atan2((double)var14, (double)var12)) * 180.0F / (float)Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate((float)(-Math.atan2((double)var15, (double)var13)) * 180.0F / (float)Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
      Tessellator var17 = Tessellator.getInstance();
      WorldRenderer var18 = var17.getWorldRenderer();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableCull();
      this.bindTexture(enderDragonCrystalBeamTextures);
      GlStateManager.shadeModel(7425);
      float var19 = 0.0F - ((float)var1.ticksExisted + var8) * 0.01F;
      float var20 = MathHelper.sqrt_float(var12 * var12 + var13 * var13 + var14 * var14) / 32.0F - ((float)var1.ticksExisted + var8) * 0.01F;
      var18.begin(5, DefaultVertexFormats.POSITION_TEX_COLOR);
      boolean var21 = true;

      for(int var22 = 0; var22 <= 8; ++var22) {
         float var23 = MathHelper.sin((float)(var22 % 8) * (float)Math.PI * 2.0F / 8.0F) * 0.75F;
         float var24 = MathHelper.cos((float)(var22 % 8) * (float)Math.PI * 2.0F / 8.0F) * 0.75F;
         float var25 = (float)(var22 % 8) * 1.0F / 8.0F;
         var18.pos((double)(var23 * 0.2F), (double)(var24 * 0.2F), (double)0.0F).tex((double)var25, (double)var20).color(0, 0, 0, 255).w();
         var18.pos((double)var23, (double)var24, (double)var16).tex((double)var25, (double)var19).color(255, 255, 255, 255).w();
      }

      var17.draw();
      GlStateManager.enableCull();
      GlStateManager.shadeModel(7424);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.popMatrix();
   }

   public ResourceLocation getEntityTexture(EntityDragon var1) {
      return enderDragonTextures;
   }

   public void doRender(EntityLiving var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityDragon)var1, var2, var4, var6, var8, var9);
   }

   public void rotateCorpse(EntityLivingBase var1, float var2, float var3, float var4) {
      this.rotateCorpse((EntityDragon)var1, var2, var3, var4);
   }

   public void renderModel(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.renderModel((EntityDragon)var1, var2, var3, var4, var5, var6, var7);
   }

   public void doRender(EntityLivingBase var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityDragon)var1, var2, var4, var6, var8, var9);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityDragon)var1);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityDragon)var1, var2, var4, var6, var8, var9);
   }
}
