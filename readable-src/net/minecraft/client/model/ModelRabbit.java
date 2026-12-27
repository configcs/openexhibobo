package net.minecraft.client.model;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.util.MathHelper;

public class ModelRabbit extends ModelBase {
   ModelRenderer a;
   ModelRenderer S;
   ModelRenderer i;
   ModelRenderer m;
   ModelRenderer v;
   ModelRenderer t;
   ModelRenderer q;
   ModelRenderer d;
   ModelRenderer u;
   ModelRenderer L;
   ModelRenderer M;
   ModelRenderer V;
   public float Z = 0.0F;
   public float W = 0.0F;

   public ModelRabbit() {
      this.setTextureOffset("head.main", 0, 0);
      this.setTextureOffset("head.nose", 0, 24);
      this.setTextureOffset("head.ear1", 0, 10);
      this.setTextureOffset("head.ear2", 6, 10);
      this.a = new ModelRenderer(this, 26, 24);
      this.a.addBox(-1.0F, 5.5F, -3.7F, 2, 1, 7);
      this.a.setRotationPoint(3.0F, 17.5F, 3.7F);
      this.a.mirror = true;
      this.setRotationOffset(this.a, 0.0F, 0.0F, 0.0F);
      this.S = new ModelRenderer(this, 8, 24);
      this.S.addBox(-1.0F, 5.5F, -3.7F, 2, 1, 7);
      this.S.setRotationPoint(-3.0F, 17.5F, 3.7F);
      this.S.mirror = true;
      this.setRotationOffset(this.S, 0.0F, 0.0F, 0.0F);
      this.i = new ModelRenderer(this, 30, 15);
      this.i.addBox(-1.0F, 0.0F, 0.0F, 2, 4, 5);
      this.i.setRotationPoint(3.0F, 17.5F, 3.7F);
      this.i.mirror = true;
      this.setRotationOffset(this.i, -0.34906584F, 0.0F, 0.0F);
      this.m = new ModelRenderer(this, 16, 15);
      this.m.addBox(-1.0F, 0.0F, 0.0F, 2, 4, 5);
      this.m.setRotationPoint(-3.0F, 17.5F, 3.7F);
      this.m.mirror = true;
      this.setRotationOffset(this.m, -0.34906584F, 0.0F, 0.0F);
      this.v = new ModelRenderer(this, 0, 0);
      this.v.addBox(-3.0F, -2.0F, -10.0F, 6, 5, 10);
      this.v.setRotationPoint(0.0F, 19.0F, 8.0F);
      this.v.mirror = true;
      this.setRotationOffset(this.v, -0.34906584F, 0.0F, 0.0F);
      this.t = new ModelRenderer(this, 8, 15);
      this.t.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2);
      this.t.setRotationPoint(3.0F, 17.0F, -1.0F);
      this.t.mirror = true;
      this.setRotationOffset(this.t, -0.17453292F, 0.0F, 0.0F);
      this.q = new ModelRenderer(this, 0, 15);
      this.q.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2);
      this.q.setRotationPoint(-3.0F, 17.0F, -1.0F);
      this.q.mirror = true;
      this.setRotationOffset(this.q, -0.17453292F, 0.0F, 0.0F);
      this.d = new ModelRenderer(this, 32, 0);
      this.d.addBox(-2.5F, -4.0F, -5.0F, 5, 4, 5);
      this.d.setRotationPoint(0.0F, 16.0F, -1.0F);
      this.d.mirror = true;
      this.setRotationOffset(this.d, 0.0F, 0.0F, 0.0F);
      this.u = new ModelRenderer(this, 52, 0);
      this.u.addBox(-2.5F, -9.0F, -1.0F, 2, 5, 1);
      this.u.setRotationPoint(0.0F, 16.0F, -1.0F);
      this.u.mirror = true;
      this.setRotationOffset(this.u, 0.0F, -0.2617994F, 0.0F);
      this.L = new ModelRenderer(this, 58, 0);
      this.L.addBox(0.5F, -9.0F, -1.0F, 2, 5, 1);
      this.L.setRotationPoint(0.0F, 16.0F, -1.0F);
      this.L.mirror = true;
      this.setRotationOffset(this.L, 0.0F, 0.2617994F, 0.0F);
      this.M = new ModelRenderer(this, 52, 6);
      this.M.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 2);
      this.M.setRotationPoint(0.0F, 20.0F, 7.0F);
      this.M.mirror = true;
      this.setRotationOffset(this.M, -0.3490659F, 0.0F, 0.0F);
      this.V = new ModelRenderer(this, 32, 9);
      this.V.addBox(-0.5F, -2.5F, -5.5F, 1, 1, 1);
      this.V.setRotationPoint(0.0F, 16.0F, -1.0F);
      this.V.mirror = true;
      this.setRotationOffset(this.V, 0.0F, 0.0F, 0.0F);
   }

   public void setRotationOffset(ModelRenderer var1, float var2, float var3, float var4) {
      var1.rotateAngleX = var2;
      var1.rotateAngleY = var3;
      var1.rotateAngleZ = var4;
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      if (this.isChild) {
         float var9 = 2.0F;
         GlStateManager.pushMatrix();
         GlStateManager.translate(0.0F, 5.0F * var7, 2.0F * var7);
         this.d.Y(var7);
         this.L.Y(var7);
         this.u.Y(var7);
         this.V.Y(var7);
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0F / var9, 1.0F / var9, 1.0F / var9);
         GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
         this.a.Y(var7);
         this.S.Y(var7);
         this.i.Y(var7);
         this.m.Y(var7);
         this.v.Y(var7);
         this.t.Y(var7);
         this.q.Y(var7);
         this.M.Y(var7);
         GlStateManager.popMatrix();
      } else {
         this.a.Y(var7);
         this.S.Y(var7);
         this.i.Y(var7);
         this.m.Y(var7);
         this.v.Y(var7);
         this.t.Y(var7);
         this.q.Y(var7);
         this.d.Y(var7);
         this.u.Y(var7);
         this.L.Y(var7);
         this.M.Y(var7);
         this.V.Y(var7);
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      float var8 = var3 - (float)var7.ticksExisted;
      EntityRabbit var9 = (EntityRabbit)var7;
      this.V.rotateAngleX = this.d.rotateAngleX = this.u.rotateAngleX = this.L.rotateAngleX = var5 * ((float)Math.PI / 180F);
      this.V.rotateAngleY = this.d.rotateAngleY = var4 * ((float)Math.PI / 180F);
      this.u.rotateAngleY = this.V.rotateAngleY - 0.2617994F;
      this.L.rotateAngleY = this.V.rotateAngleY + 0.2617994F;
      this.Z = MathHelper.sin(var9.i(var8) * (float)Math.PI);
      this.i.rotateAngleX = this.m.rotateAngleX = (this.Z * 50.0F - 21.0F) * ((float)Math.PI / 180F);
      this.a.rotateAngleX = this.S.rotateAngleX = this.Z * 50.0F * ((float)Math.PI / 180F);
      this.t.rotateAngleX = this.q.rotateAngleX = (this.Z * -40.0F - 11.0F) * ((float)Math.PI / 180F);
   }

   public void setLivingAnimations(EntityLivingBase var1, float var2, float var3, float var4) {
   }
}
