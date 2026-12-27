package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelSpider extends ModelBase {
   public ModelRenderer Y;
   public ModelRenderer K;
   public ModelRenderer q;
   public ModelRenderer d;
   public ModelRenderer r;
   public ModelRenderer s;
   public ModelRenderer Z;
   public ModelRenderer J;
   public ModelRenderer N;
   public ModelRenderer o;
   public ModelRenderer E;

   public ModelSpider() {
      float var1 = 0.0F;
      byte var2 = 15;
      this.Y = new ModelRenderer(this, 32, 4);
      this.Y.addBox(-4.0F, -4.0F, -8.0F, 8, 8, 8, var1);
      this.Y.setRotationPoint(0.0F, (float)var2, -3.0F);
      this.K = new ModelRenderer(this, 0, 0);
      this.K.addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6, var1);
      this.K.setRotationPoint(0.0F, (float)var2, 0.0F);
      this.q = new ModelRenderer(this, 0, 12);
      this.q.addBox(-5.0F, -4.0F, -6.0F, 10, 8, 12, var1);
      this.q.setRotationPoint(0.0F, (float)var2, 9.0F);
      this.d = new ModelRenderer(this, 18, 0);
      this.d.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2, var1);
      this.d.setRotationPoint(-4.0F, (float)var2, 2.0F);
      this.r = new ModelRenderer(this, 18, 0);
      this.r.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2, var1);
      this.r.setRotationPoint(4.0F, (float)var2, 2.0F);
      this.s = new ModelRenderer(this, 18, 0);
      this.s.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2, var1);
      this.s.setRotationPoint(-4.0F, (float)var2, 1.0F);
      this.Z = new ModelRenderer(this, 18, 0);
      this.Z.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2, var1);
      this.Z.setRotationPoint(4.0F, (float)var2, 1.0F);
      this.J = new ModelRenderer(this, 18, 0);
      this.J.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2, var1);
      this.J.setRotationPoint(-4.0F, (float)var2, 0.0F);
      this.N = new ModelRenderer(this, 18, 0);
      this.N.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2, var1);
      this.N.setRotationPoint(4.0F, (float)var2, 0.0F);
      this.o = new ModelRenderer(this, 18, 0);
      this.o.addBox(-15.0F, -1.0F, -1.0F, 16, 2, 2, var1);
      this.o.setRotationPoint(-4.0F, (float)var2, -1.0F);
      this.E = new ModelRenderer(this, 18, 0);
      this.E.addBox(-1.0F, -1.0F, -1.0F, 16, 2, 2, var1);
      this.E.setRotationPoint(4.0F, (float)var2, -1.0F);
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      this.Y.Y(var7);
      this.K.Y(var7);
      this.q.Y(var7);
      this.d.Y(var7);
      this.r.Y(var7);
      this.s.Y(var7);
      this.Z.Y(var7);
      this.J.Y(var7);
      this.N.Y(var7);
      this.o.Y(var7);
      this.E.Y(var7);
   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      this.Y.rotateAngleY = var4 / (180F / (float)Math.PI);
      this.Y.rotateAngleX = var5 / (180F / (float)Math.PI);
      float var8 = ((float)Math.PI / 4F);
      this.d.rotateAngleZ = -var8;
      this.r.rotateAngleZ = var8;
      this.s.rotateAngleZ = -var8 * 0.74F;
      this.Z.rotateAngleZ = var8 * 0.74F;
      this.J.rotateAngleZ = -var8 * 0.74F;
      this.N.rotateAngleZ = var8 * 0.74F;
      this.o.rotateAngleZ = -var8;
      this.E.rotateAngleZ = var8;
      float var9 = -0.0F;
      float var10 = ((float)Math.PI / 8F);
      this.d.rotateAngleY = var10 * 2.0F + var9;
      this.r.rotateAngleY = -var10 * 2.0F - var9;
      this.s.rotateAngleY = var10 * 1.0F + var9;
      this.Z.rotateAngleY = -var10 * 1.0F - var9;
      this.J.rotateAngleY = -var10 * 1.0F + var9;
      this.N.rotateAngleY = var10 * 1.0F - var9;
      this.o.rotateAngleY = -var10 * 2.0F + var9;
      this.E.rotateAngleY = var10 * 2.0F - var9;
      float var11 = -(MathHelper.cos(var1 * 0.6662F * 2.0F + 0.0F) * 0.4F) * var2;
      float var12 = -(MathHelper.cos(var1 * 0.6662F * 2.0F + (float)Math.PI) * 0.4F) * var2;
      float var13 = -(MathHelper.cos(var1 * 0.6662F * 2.0F + ((float)Math.PI / 2F)) * 0.4F) * var2;
      float var14 = -(MathHelper.cos(var1 * 0.6662F * 2.0F + ((float)Math.PI * 1.5F)) * 0.4F) * var2;
      float var15 = Math.abs(MathHelper.sin(var1 * 0.6662F + 0.0F) * 0.4F) * var2;
      float var16 = Math.abs(MathHelper.sin(var1 * 0.6662F + (float)Math.PI) * 0.4F) * var2;
      float var17 = Math.abs(MathHelper.sin(var1 * 0.6662F + ((float)Math.PI / 2F)) * 0.4F) * var2;
      float var18 = Math.abs(MathHelper.sin(var1 * 0.6662F + ((float)Math.PI * 1.5F)) * 0.4F) * var2;
      ModelRenderer var10000 = this.d;
      var10000.rotateAngleY += var11;
      var10000 = this.r;
      var10000.rotateAngleY += -var11;
      var10000 = this.s;
      var10000.rotateAngleY += var12;
      var10000 = this.Z;
      var10000.rotateAngleY += -var12;
      var10000 = this.J;
      var10000.rotateAngleY += var13;
      var10000 = this.N;
      var10000.rotateAngleY += -var13;
      var10000 = this.o;
      var10000.rotateAngleY += var14;
      var10000 = this.E;
      var10000.rotateAngleY += -var14;
      var10000 = this.d;
      var10000.rotateAngleZ += var15;
      var10000 = this.r;
      var10000.rotateAngleZ += -var15;
      var10000 = this.s;
      var10000.rotateAngleZ += var16;
      var10000 = this.Z;
      var10000.rotateAngleZ += -var16;
      var10000 = this.J;
      var10000.rotateAngleZ += var17;
      var10000 = this.N;
      var10000.rotateAngleZ += -var17;
      var10000 = this.o;
      var10000.rotateAngleZ += var18;
      var10000 = this.E;
      var10000.rotateAngleZ += -var18;
   }
}
