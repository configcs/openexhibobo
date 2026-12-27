package net.minecraft.client.model;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.util.MathHelper;

public class ModelOcelot extends ModelBase {
   ModelRenderer d;
   ModelRenderer N;
   ModelRenderer b;
   ModelRenderer P;
   ModelRenderer X;
   ModelRenderer r;
   ModelRenderer G;
   ModelRenderer z;
   int E = 1;

   public ModelOcelot() {
      this.setTextureOffset("head.main", 0, 0);
      this.setTextureOffset("head.nose", 0, 24);
      this.setTextureOffset("head.ear1", 0, 10);
      this.setTextureOffset("head.ear2", 6, 10);
      this.G = new ModelRenderer(this, "head");
      this.G.addBox("main", -2.5F, -2.0F, -3.0F, 5, 4, 5);
      this.G.addBox("nose", -1.5F, 0.0F, -4.0F, 3, 2, 2);
      this.G.addBox("ear1", -2.0F, -3.0F, 0.0F, 1, 1, 2);
      this.G.addBox("ear2", 1.0F, -3.0F, 0.0F, 1, 1, 2);
      this.G.setRotationPoint(0.0F, 15.0F, -9.0F);
      this.z = new ModelRenderer(this, 20, 0);
      this.z.addBox(-2.0F, 3.0F, -8.0F, 4, 16, 6, 0.0F);
      this.z.setRotationPoint(0.0F, 12.0F, -10.0F);
      this.X = new ModelRenderer(this, 0, 15);
      this.X.addBox(-0.5F, 0.0F, 0.0F, 1, 8, 1);
      this.X.rotateAngleX = 0.9F;
      this.X.setRotationPoint(0.0F, 15.0F, 8.0F);
      this.r = new ModelRenderer(this, 4, 15);
      this.r.addBox(-0.5F, 0.0F, 0.0F, 1, 8, 1);
      this.r.setRotationPoint(0.0F, 20.0F, 14.0F);
      this.d = new ModelRenderer(this, 8, 13);
      this.d.addBox(-1.0F, 0.0F, 1.0F, 2, 6, 2);
      this.d.setRotationPoint(1.1F, 18.0F, 5.0F);
      this.N = new ModelRenderer(this, 8, 13);
      this.N.addBox(-1.0F, 0.0F, 1.0F, 2, 6, 2);
      this.N.setRotationPoint(-1.1F, 18.0F, 5.0F);
      this.b = new ModelRenderer(this, 40, 0);
      this.b.addBox(-1.0F, 0.0F, 0.0F, 2, 10, 2);
      this.b.setRotationPoint(1.2F, 13.8F, -5.0F);
      this.P = new ModelRenderer(this, 40, 0);
      this.P.addBox(-1.0F, 0.0F, 0.0F, 2, 10, 2);
      this.P.setRotationPoint(-1.2F, 13.8F, -5.0F);
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      if (this.isChild) {
         float var9 = 2.0F;
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.5F / var9, 1.5F / var9, 1.5F / var9);
         GlStateManager.translate(0.0F, 10.0F * var7, 4.0F * var7);
         this.G.Y(var7);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0F / var9, 1.0F / var9, 1.0F / var9);
         GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
         this.z.Y(var7);
         this.d.Y(var7);
         this.N.Y(var7);
         this.b.Y(var7);
         this.P.Y(var7);
         this.X.Y(var7);
         this.r.Y(var7);
         GlStateManager.popMatrix();
      } else {
         this.G.Y(var7);
         this.z.Y(var7);
         this.X.Y(var7);
         this.r.Y(var7);
         this.d.Y(var7);
         this.N.Y(var7);
         this.b.Y(var7);
         this.P.Y(var7);
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      this.G.rotateAngleX = var5 / (180F / (float)Math.PI);
      this.G.rotateAngleY = var4 / (180F / (float)Math.PI);
      if (this.E != 3) {
         this.z.rotateAngleX = ((float)Math.PI / 2F);
         if (this.E == 2) {
            this.d.rotateAngleX = MathHelper.cos(var1 * 0.6662F) * 1.0F * var2;
            this.N.rotateAngleX = MathHelper.cos(var1 * 0.6662F + 0.3F) * 1.0F * var2;
            this.b.rotateAngleX = MathHelper.cos(var1 * 0.6662F + (float)Math.PI + 0.3F) * 1.0F * var2;
            this.P.rotateAngleX = MathHelper.cos(var1 * 0.6662F + (float)Math.PI) * 1.0F * var2;
            this.r.rotateAngleX = 1.7278761F + ((float)Math.PI / 10F) * MathHelper.cos(var1) * var2;
         } else {
            this.d.rotateAngleX = MathHelper.cos(var1 * 0.6662F) * 1.0F * var2;
            this.N.rotateAngleX = MathHelper.cos(var1 * 0.6662F + (float)Math.PI) * 1.0F * var2;
            this.b.rotateAngleX = MathHelper.cos(var1 * 0.6662F + (float)Math.PI) * 1.0F * var2;
            this.P.rotateAngleX = MathHelper.cos(var1 * 0.6662F) * 1.0F * var2;
            if (this.E == 1) {
               this.r.rotateAngleX = 1.7278761F + ((float)Math.PI / 4F) * MathHelper.cos(var1) * var2;
            } else {
               this.r.rotateAngleX = 1.7278761F + 0.47123894F * MathHelper.cos(var1) * var2;
            }
         }
      }

   }

   public void setLivingAnimations(EntityLivingBase var1, float var2, float var3, float var4) {
      EntityOcelot var6 = (EntityOcelot)var1;
      this.z.rotationPointY = 12.0F;
      this.z.rotationPointZ = -10.0F;
      this.G.rotationPointY = 15.0F;
      this.G.rotationPointZ = -9.0F;
      this.X.rotationPointY = 15.0F;
      this.X.rotationPointZ = 8.0F;
      this.r.rotationPointY = 20.0F;
      this.r.rotationPointZ = 14.0F;
      this.b.rotationPointY = this.P.rotationPointY = 13.8F;
      this.b.rotationPointZ = this.P.rotationPointZ = -5.0F;
      this.d.rotationPointY = this.N.rotationPointY = 18.0F;
      this.d.rotationPointZ = this.N.rotationPointZ = 5.0F;
      this.X.rotateAngleX = 0.9F;
      if (var6.isSneaking()) {
         ++this.z.rotationPointY;
         ModelRenderer var10000 = this.G;
         var10000.rotationPointY += 2.0F;
         ++this.X.rotationPointY;
         var10000 = this.r;
         var10000.rotationPointY += -4.0F;
         var10000 = this.r;
         var10000.rotationPointZ += 2.0F;
         this.X.rotateAngleX = ((float)Math.PI / 2F);
         this.r.rotateAngleX = ((float)Math.PI / 2F);
         this.E = 0;
      } else if (var6.isSprinting()) {
         this.r.rotationPointY = this.X.rotationPointY;
         ModelRenderer var9 = this.r;
         var9.rotationPointZ += 2.0F;
         this.X.rotateAngleX = ((float)Math.PI / 2F);
         this.r.rotateAngleX = ((float)Math.PI / 2F);
         this.E = 2;
      } else if (var6._w()) {
         this.z.rotateAngleX = ((float)Math.PI / 4F);
         ModelRenderer var10 = this.z;
         var10.rotationPointY += -4.0F;
         var10 = this.z;
         var10.rotationPointZ += 5.0F;
         var10 = this.G;
         var10.rotationPointY += -3.3F;
         ++this.G.rotationPointZ;
         var10 = this.X;
         var10.rotationPointY += 8.0F;
         var10 = this.X;
         var10.rotationPointZ += -2.0F;
         var10 = this.r;
         var10.rotationPointY += 2.0F;
         var10 = this.r;
         var10.rotationPointZ += -0.8F;
         this.X.rotateAngleX = 1.7278761F;
         this.r.rotateAngleX = 2.670354F;
         this.b.rotateAngleX = this.P.rotateAngleX = -0.15707964F;
         this.b.rotationPointY = this.P.rotationPointY = 15.8F;
         this.b.rotationPointZ = this.P.rotationPointZ = -7.0F;
         this.d.rotateAngleX = this.N.rotateAngleX = (-(float)Math.PI / 2F);
         this.d.rotationPointY = this.N.rotationPointY = 21.0F;
         this.d.rotationPointZ = this.N.rotationPointZ = 1.0F;
         this.E = 3;
      } else {
         this.E = 1;
      }

   }
}
