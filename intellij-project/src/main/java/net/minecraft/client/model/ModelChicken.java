package net.minecraft.client.model;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelChicken extends ModelBase {
   public ModelRenderer C;
   public ModelRenderer h;
   public ModelRenderer m;
   public ModelRenderer r;
   public ModelRenderer Z;
   public ModelRenderer T;
   public ModelRenderer f;
   public ModelRenderer J;

   public ModelChicken() {
      byte var1 = 16;
      this.C = new ModelRenderer(this, 0, 0);
      this.C.addBox(-2.0F, -6.0F, -2.0F, 4, 6, 3, 0.0F);
      this.C.setRotationPoint(0.0F, (float)(-1 + var1), -4.0F);
      this.f = new ModelRenderer(this, 14, 0);
      this.f.addBox(-2.0F, -4.0F, -4.0F, 4, 2, 2, 0.0F);
      this.f.setRotationPoint(0.0F, (float)(-1 + var1), -4.0F);
      this.J = new ModelRenderer(this, 14, 4);
      this.J.addBox(-1.0F, -2.0F, -3.0F, 2, 2, 2, 0.0F);
      this.J.setRotationPoint(0.0F, (float)(-1 + var1), -4.0F);
      this.h = new ModelRenderer(this, 0, 9);
      this.h.addBox(-3.0F, -4.0F, -3.0F, 6, 8, 6, 0.0F);
      this.h.setRotationPoint(0.0F, (float)var1, 0.0F);
      this.m = new ModelRenderer(this, 26, 0);
      this.m.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3);
      this.m.setRotationPoint(-2.0F, (float)(3 + var1), 1.0F);
      this.r = new ModelRenderer(this, 26, 0);
      this.r.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3);
      this.r.setRotationPoint(1.0F, (float)(3 + var1), 1.0F);
      this.Z = new ModelRenderer(this, 24, 13);
      this.Z.addBox(0.0F, 0.0F, -3.0F, 1, 4, 6);
      this.Z.setRotationPoint(-4.0F, (float)(-3 + var1), 0.0F);
      this.T = new ModelRenderer(this, 24, 13);
      this.T.addBox(-1.0F, 0.0F, -3.0F, 1, 4, 6);
      this.T.setRotationPoint(4.0F, (float)(-3 + var1), 0.0F);
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      if (this.isChild) {
         float var9 = 2.0F;
         GlStateManager.pushMatrix();
         GlStateManager.translate(0.0F, 5.0F * var7, 2.0F * var7);
         this.C.Y(var7);
         this.f.Y(var7);
         this.J.Y(var7);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0F / var9, 1.0F / var9, 1.0F / var9);
         GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
         this.h.Y(var7);
         this.m.Y(var7);
         this.r.Y(var7);
         this.Z.Y(var7);
         this.T.Y(var7);
         GlStateManager.popMatrix();
      } else {
         this.C.Y(var7);
         this.f.Y(var7);
         this.J.Y(var7);
         this.h.Y(var7);
         this.m.Y(var7);
         this.r.Y(var7);
         this.Z.Y(var7);
         this.T.Y(var7);
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      this.C.rotateAngleX = var5 / (180F / (float)Math.PI);
      this.C.rotateAngleY = var4 / (180F / (float)Math.PI);
      this.f.rotateAngleX = this.C.rotateAngleX;
      this.f.rotateAngleY = this.C.rotateAngleY;
      this.J.rotateAngleX = this.C.rotateAngleX;
      this.J.rotateAngleY = this.C.rotateAngleY;
      this.h.rotateAngleX = ((float)Math.PI / 2F);
      this.m.rotateAngleX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
      this.r.rotateAngleX = MathHelper.cos(var1 * 0.6662F + (float)Math.PI) * 1.4F * var2;
      this.Z.rotateAngleZ = var3;
      this.T.rotateAngleZ = -var3;
   }
}
