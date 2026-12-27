package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.util.MathHelper;

public class ModelBat extends ModelBase {
   public ModelRenderer batHead;
   public ModelRenderer batBody;
   public ModelRenderer K;
   public ModelRenderer f;
   public ModelRenderer G;
   public ModelRenderer F;

   public ModelBat() {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.batHead = new ModelRenderer(this, 0, 0);
      this.batHead.addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6);
      ModelRenderer var1 = new ModelRenderer(this, 24, 0);
      var1.addBox(-4.0F, -6.0F, -2.0F, 3, 4, 1);
      this.batHead.addChild(var1);
      ModelRenderer var2 = new ModelRenderer(this, 24, 0);
      var2.mirror = true;
      var2.addBox(1.0F, -6.0F, -2.0F, 3, 4, 1);
      this.batHead.addChild(var2);
      this.batBody = new ModelRenderer(this, 0, 16);
      this.batBody.addBox(-3.0F, 4.0F, -3.0F, 6, 12, 6);
      this.batBody.setTextureOffset(0, 34).addBox(-5.0F, 16.0F, 0.0F, 10, 6, 1);
      this.K = new ModelRenderer(this, 42, 0);
      this.K.addBox(-12.0F, 1.0F, 1.5F, 10, 16, 1);
      this.G = new ModelRenderer(this, 24, 16);
      this.G.setRotationPoint(-12.0F, 1.0F, 1.5F);
      this.G.addBox(-8.0F, 1.0F, 0.0F, 8, 12, 1);
      this.f = new ModelRenderer(this, 42, 0);
      this.f.mirror = true;
      this.f.addBox(2.0F, 1.0F, 1.5F, 10, 16, 1);
      this.F = new ModelRenderer(this, 24, 16);
      this.F.mirror = true;
      this.F.setRotationPoint(12.0F, 1.0F, 1.5F);
      this.F.addBox(0.0F, 1.0F, 0.0F, 8, 12, 1);
      this.batBody.addChild(this.K);
      this.batBody.addChild(this.f);
      this.K.addChild(this.G);
      this.f.addChild(this.F);
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      this.batHead.Y(var7);
      this.batBody.Y(var7);
   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      if (((EntityBat)var7).getIsBatHanging()) {
         float var9 = (180F / (float)Math.PI);
         this.batHead.rotateAngleX = var5 / (180F / (float)Math.PI);
         this.batHead.rotateAngleY = (float)Math.PI - var4 / (180F / (float)Math.PI);
         this.batHead.rotateAngleZ = (float)Math.PI;
         this.batHead.setRotationPoint(0.0F, -2.0F, 0.0F);
         this.K.setRotationPoint(-3.0F, 0.0F, 3.0F);
         this.f.setRotationPoint(3.0F, 0.0F, 3.0F);
         this.batBody.rotateAngleX = (float)Math.PI;
         this.K.rotateAngleX = -0.15707964F;
         this.K.rotateAngleY = -1.2566371F;
         this.G.rotateAngleY = -1.7278761F;
         this.f.rotateAngleX = this.K.rotateAngleX;
         this.f.rotateAngleY = -this.K.rotateAngleY;
         this.F.rotateAngleY = -this.G.rotateAngleY;
      } else {
         float var10 = (180F / (float)Math.PI);
         this.batHead.rotateAngleX = var5 / (180F / (float)Math.PI);
         this.batHead.rotateAngleY = var4 / (180F / (float)Math.PI);
         this.batHead.rotateAngleZ = 0.0F;
         this.batHead.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.K.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.f.setRotationPoint(0.0F, 0.0F, 0.0F);
         this.batBody.rotateAngleX = ((float)Math.PI / 4F) + MathHelper.cos(var3 * 0.1F) * 0.15F;
         this.batBody.rotateAngleY = 0.0F;
         this.K.rotateAngleY = MathHelper.cos(var3 * 1.3F) * (float)Math.PI * 0.25F;
         this.f.rotateAngleY = -this.K.rotateAngleY;
         this.G.rotateAngleY = this.K.rotateAngleY * 0.5F;
         this.F.rotateAngleY = -this.K.rotateAngleY * 0.5F;
      }

   }
}
