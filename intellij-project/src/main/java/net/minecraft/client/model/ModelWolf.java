package net.minecraft.client.model;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.MathHelper;

public class ModelWolf extends ModelBase {
   public ModelRenderer wolfHeadMain;
   public ModelRenderer s;
   public ModelRenderer f;
   public ModelRenderer r;
   public ModelRenderer q;
   public ModelRenderer X;
   ModelRenderer wolfTail;
   ModelRenderer D;

   public ModelWolf() {
      float var1 = 0.0F;
      float var2 = 13.5F;
      this.wolfHeadMain = new ModelRenderer(this, 0, 0);
      this.wolfHeadMain.addBox(-3.0F, -3.0F, -2.0F, 6, 6, 4, var1);
      this.wolfHeadMain.setRotationPoint(-1.0F, var2, -7.0F);
      this.s = new ModelRenderer(this, 18, 14);
      this.s.addBox(-4.0F, -2.0F, -3.0F, 6, 9, 6, var1);
      this.s.setRotationPoint(0.0F, 14.0F, 2.0F);
      this.D = new ModelRenderer(this, 21, 0);
      this.D.addBox(-4.0F, -3.0F, -3.0F, 8, 6, 7, var1);
      this.D.setRotationPoint(-1.0F, 14.0F, 2.0F);
      this.f = new ModelRenderer(this, 0, 18);
      this.f.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
      this.f.setRotationPoint(-2.5F, 16.0F, 7.0F);
      this.r = new ModelRenderer(this, 0, 18);
      this.r.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
      this.r.setRotationPoint(0.5F, 16.0F, 7.0F);
      this.q = new ModelRenderer(this, 0, 18);
      this.q.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
      this.q.setRotationPoint(-2.5F, 16.0F, -4.0F);
      this.X = new ModelRenderer(this, 0, 18);
      this.X.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
      this.X.setRotationPoint(0.5F, 16.0F, -4.0F);
      this.wolfTail = new ModelRenderer(this, 9, 18);
      this.wolfTail.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
      this.wolfTail.setRotationPoint(-1.0F, 12.0F, 8.0F);
      this.wolfHeadMain.setTextureOffset(16, 14).addBox(-3.0F, -5.0F, 0.0F, 2, 2, 1, var1);
      this.wolfHeadMain.setTextureOffset(16, 14).addBox(1.0F, -5.0F, 0.0F, 2, 2, 1, var1);
      this.wolfHeadMain.setTextureOffset(0, 10).addBox(-1.5F, 0.0F, -5.0F, 3, 3, 4, var1);
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      super.render(var1, var2, var3, var4, var5, var6, var7);
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      if (this.isChild) {
         float var9 = 2.0F;
         GlStateManager.pushMatrix();
         GlStateManager.translate(0.0F, 5.0F * var7, 2.0F * var7);
         this.wolfHeadMain.render(var7);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0F / var9, 1.0F / var9, 1.0F / var9);
         GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
         this.s.Y(var7);
         this.f.Y(var7);
         this.r.Y(var7);
         this.q.Y(var7);
         this.X.Y(var7);
         this.wolfTail.render(var7);
         this.D.Y(var7);
         GlStateManager.popMatrix();
      } else {
         this.wolfHeadMain.render(var7);
         this.s.Y(var7);
         this.f.Y(var7);
         this.r.Y(var7);
         this.q.Y(var7);
         this.X.Y(var7);
         this.wolfTail.render(var7);
         this.D.Y(var7);
      }

   }

   public void setLivingAnimations(EntityLivingBase var1, float var2, float var3, float var4) {
      EntityWolf var6 = (EntityWolf)var1;
      if (var6.isAngry()) {
         this.wolfTail.rotateAngleY = 0.0F;
      } else {
         this.wolfTail.rotateAngleY = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
      }

      if (var6._w()) {
         this.D.setRotationPoint(-1.0F, 16.0F, -3.0F);
         this.D.rotateAngleX = 1.2566371F;
         this.D.rotateAngleY = 0.0F;
         this.s.setRotationPoint(0.0F, 18.0F, 0.0F);
         this.s.rotateAngleX = ((float)Math.PI / 4F);
         this.wolfTail.setRotationPoint(-1.0F, 21.0F, 6.0F);
         this.f.setRotationPoint(-2.5F, 22.0F, 2.0F);
         this.f.rotateAngleX = ((float)Math.PI * 1.5F);
         this.r.setRotationPoint(0.5F, 22.0F, 2.0F);
         this.r.rotateAngleX = ((float)Math.PI * 1.5F);
         this.q.rotateAngleX = 5.811947F;
         this.q.setRotationPoint(-2.49F, 17.0F, -4.0F);
         this.X.rotateAngleX = 5.811947F;
         this.X.setRotationPoint(0.51F, 17.0F, -4.0F);
      } else {
         this.s.setRotationPoint(0.0F, 14.0F, 2.0F);
         this.s.rotateAngleX = ((float)Math.PI / 2F);
         this.D.setRotationPoint(-1.0F, 14.0F, -3.0F);
         this.D.rotateAngleX = this.s.rotateAngleX;
         this.wolfTail.setRotationPoint(-1.0F, 12.0F, 8.0F);
         this.f.setRotationPoint(-2.5F, 16.0F, 7.0F);
         this.r.setRotationPoint(0.5F, 16.0F, 7.0F);
         this.q.setRotationPoint(-2.5F, 16.0F, -4.0F);
         this.X.setRotationPoint(0.5F, 16.0F, -4.0F);
         this.f.rotateAngleX = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
         this.r.rotateAngleX = MathHelper.cos(var2 * 0.6662F + (float)Math.PI) * 1.4F * var3;
         this.q.rotateAngleX = MathHelper.cos(var2 * 0.6662F + (float)Math.PI) * 1.4F * var3;
         this.X.rotateAngleX = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
      }

      this.wolfHeadMain.rotateAngleZ = var6.getInterestedAngle(var4) + var6.getShakeAngle(var4, 0.0F);
      this.D.rotateAngleZ = var6.getShakeAngle(var4, -0.08F);
      this.s.rotateAngleZ = var6.getShakeAngle(var4, -0.16F);
      this.wolfTail.rotateAngleZ = var6.getShakeAngle(var4, -0.2F);
   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      super.setRotationAngles(var1, var2, var3, var4, var5, var6, var7);
      this.wolfHeadMain.rotateAngleX = var5 / (180F / (float)Math.PI);
      this.wolfHeadMain.rotateAngleY = var4 / (180F / (float)Math.PI);
      this.wolfTail.rotateAngleX = var3;
   }
}
