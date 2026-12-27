package net.minecraft.client.model;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.MathHelper;

public class ModelHorse extends ModelBase {
   public ModelRenderer s;
   public ModelRenderer z;
   public ModelRenderer Y;
   public ModelRenderer U;
   public ModelRenderer B;
   public ModelRenderer X;
   public ModelRenderer K;
   public ModelRenderer H;
   public ModelRenderer o;
   public ModelRenderer L;
   public ModelRenderer h;
   public ModelRenderer e;
   public ModelRenderer O;
   public ModelRenderer a;
   public ModelRenderer G;
   public ModelRenderer f;
   public ModelRenderer n;
   public ModelRenderer F;
   public ModelRenderer q;
   public ModelRenderer I;
   public ModelRenderer t;
   public ModelRenderer P;
   public ModelRenderer l;
   public ModelRenderer D;
   public ModelRenderer W;
   public ModelRenderer m;
   public ModelRenderer Z;
   public ModelRenderer d;
   public ModelRenderer N;
   public ModelRenderer Q;
   public ModelRenderer S;
   public ModelRenderer M;
   public ModelRenderer i;
   public ModelRenderer r;
   public ModelRenderer E;
   public ModelRenderer v;
   public ModelRenderer V;
   public ModelRenderer C;
   public ModelRenderer b;

   public ModelHorse() {
      this.textureWidth = 128;
      this.textureHeight = 128;
      this.h = new ModelRenderer(this, 0, 34);
      this.h.addBox(-5.0F, -8.0F, -19.0F, 10, 10, 24);
      this.h.setRotationPoint(0.0F, 11.0F, 9.0F);
      this.e = new ModelRenderer(this, 44, 0);
      this.e.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 3);
      this.e.setRotationPoint(0.0F, 3.0F, 14.0F);
      this.setBoxRotation(this.e, -1.134464F, 0.0F, 0.0F);
      this.O = new ModelRenderer(this, 38, 7);
      this.O.addBox(-1.5F, -2.0F, 3.0F, 3, 4, 7);
      this.O.setRotationPoint(0.0F, 3.0F, 14.0F);
      this.setBoxRotation(this.O, -1.134464F, 0.0F, 0.0F);
      this.a = new ModelRenderer(this, 24, 3);
      this.a.addBox(-1.5F, -4.5F, 9.0F, 3, 4, 7);
      this.a.setRotationPoint(0.0F, 3.0F, 14.0F);
      this.setBoxRotation(this.a, -1.40215F, 0.0F, 0.0F);
      this.G = new ModelRenderer(this, 78, 29);
      this.G.addBox(-2.5F, -2.0F, -2.5F, 4, 9, 5);
      this.G.setRotationPoint(4.0F, 9.0F, 11.0F);
      this.f = new ModelRenderer(this, 78, 43);
      this.f.addBox(-2.0F, 0.0F, -1.5F, 3, 5, 3);
      this.f.setRotationPoint(4.0F, 16.0F, 11.0F);
      this.n = new ModelRenderer(this, 78, 51);
      this.n.addBox(-2.5F, 5.1F, -2.0F, 4, 3, 4);
      this.n.setRotationPoint(4.0F, 16.0F, 11.0F);
      this.F = new ModelRenderer(this, 96, 29);
      this.F.addBox(-1.5F, -2.0F, -2.5F, 4, 9, 5);
      this.F.setRotationPoint(-4.0F, 9.0F, 11.0F);
      this.q = new ModelRenderer(this, 96, 43);
      this.q.addBox(-1.0F, 0.0F, -1.5F, 3, 5, 3);
      this.q.setRotationPoint(-4.0F, 16.0F, 11.0F);
      this.I = new ModelRenderer(this, 96, 51);
      this.I.addBox(-1.5F, 5.1F, -2.0F, 4, 3, 4);
      this.I.setRotationPoint(-4.0F, 16.0F, 11.0F);
      this.t = new ModelRenderer(this, 44, 29);
      this.t.addBox(-1.9F, -1.0F, -2.1F, 3, 8, 4);
      this.t.setRotationPoint(4.0F, 9.0F, -8.0F);
      this.P = new ModelRenderer(this, 44, 41);
      this.P.addBox(-1.9F, 0.0F, -1.6F, 3, 5, 3);
      this.P.setRotationPoint(4.0F, 16.0F, -8.0F);
      this.l = new ModelRenderer(this, 44, 51);
      this.l.addBox(-2.4F, 5.1F, -2.1F, 4, 3, 4);
      this.l.setRotationPoint(4.0F, 16.0F, -8.0F);
      this.D = new ModelRenderer(this, 60, 29);
      this.D.addBox(-1.1F, -1.0F, -2.1F, 3, 8, 4);
      this.D.setRotationPoint(-4.0F, 9.0F, -8.0F);
      this.W = new ModelRenderer(this, 60, 41);
      this.W.addBox(-1.1F, 0.0F, -1.6F, 3, 5, 3);
      this.W.setRotationPoint(-4.0F, 16.0F, -8.0F);
      this.m = new ModelRenderer(this, 60, 51);
      this.m.addBox(-1.6F, 5.1F, -2.1F, 4, 3, 4);
      this.m.setRotationPoint(-4.0F, 16.0F, -8.0F);
      this.s = new ModelRenderer(this, 0, 0);
      this.s.addBox(-2.5F, -10.0F, -1.5F, 5, 5, 7);
      this.s.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.s, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.z = new ModelRenderer(this, 24, 18);
      this.z.addBox(-2.0F, -10.0F, -7.0F, 4, 3, 6);
      this.z.setRotationPoint(0.0F, 3.95F, -10.0F);
      this.setBoxRotation(this.z, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.Y = new ModelRenderer(this, 24, 27);
      this.Y.addBox(-2.0F, -7.0F, -6.5F, 4, 2, 5);
      this.Y.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.Y, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.s.addChild(this.z);
      this.s.addChild(this.Y);
      this.U = new ModelRenderer(this, 0, 0);
      this.U.addBox(0.45F, -12.0F, 4.0F, 2, 3, 1);
      this.U.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.U, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.B = new ModelRenderer(this, 0, 0);
      this.B.addBox(-2.45F, -12.0F, 4.0F, 2, 3, 1);
      this.B.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.B, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.X = new ModelRenderer(this, 0, 12);
      this.X.addBox(-2.0F, -16.0F, 4.0F, 2, 7, 1);
      this.X.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.X, ((float)Math.PI / 6F), 0.0F, 0.2617994F);
      this.K = new ModelRenderer(this, 0, 12);
      this.K.addBox(0.0F, -16.0F, 4.0F, 2, 7, 1);
      this.K.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.K, ((float)Math.PI / 6F), 0.0F, -0.2617994F);
      this.H = new ModelRenderer(this, 0, 12);
      this.H.addBox(-2.05F, -9.8F, -2.0F, 4, 14, 8);
      this.H.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.H, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.Z = new ModelRenderer(this, 0, 34);
      this.Z.addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3);
      this.Z.setRotationPoint(-7.5F, 3.0F, 10.0F);
      this.setBoxRotation(this.Z, 0.0F, ((float)Math.PI / 2F), 0.0F);
      this.d = new ModelRenderer(this, 0, 47);
      this.d.addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3);
      this.d.setRotationPoint(4.5F, 3.0F, 10.0F);
      this.setBoxRotation(this.d, 0.0F, ((float)Math.PI / 2F), 0.0F);
      this.N = new ModelRenderer(this, 80, 0);
      this.N.addBox(-5.0F, 0.0F, -3.0F, 10, 1, 8);
      this.N.setRotationPoint(0.0F, 2.0F, 2.0F);
      this.Q = new ModelRenderer(this, 106, 9);
      this.Q.addBox(-1.5F, -1.0F, -3.0F, 3, 1, 2);
      this.Q.setRotationPoint(0.0F, 2.0F, 2.0F);
      this.S = new ModelRenderer(this, 80, 9);
      this.S.addBox(-4.0F, -1.0F, 3.0F, 8, 1, 2);
      this.S.setRotationPoint(0.0F, 2.0F, 2.0F);
      this.i = new ModelRenderer(this, 74, 0);
      this.i.addBox(-0.5F, 6.0F, -1.0F, 1, 2, 2);
      this.i.setRotationPoint(5.0F, 3.0F, 2.0F);
      this.M = new ModelRenderer(this, 70, 0);
      this.M.addBox(-0.5F, 0.0F, -0.5F, 1, 6, 1);
      this.M.setRotationPoint(5.0F, 3.0F, 2.0F);
      this.E = new ModelRenderer(this, 74, 4);
      this.E.addBox(-0.5F, 6.0F, -1.0F, 1, 2, 2);
      this.E.setRotationPoint(-5.0F, 3.0F, 2.0F);
      this.r = new ModelRenderer(this, 80, 0);
      this.r.addBox(-0.5F, 0.0F, -0.5F, 1, 6, 1);
      this.r.setRotationPoint(-5.0F, 3.0F, 2.0F);
      this.v = new ModelRenderer(this, 74, 13);
      this.v.addBox(1.5F, -8.0F, -4.0F, 1, 2, 2);
      this.v.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.v, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.V = new ModelRenderer(this, 74, 13);
      this.V.addBox(-2.5F, -8.0F, -4.0F, 1, 2, 2);
      this.V.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.V, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.C = new ModelRenderer(this, 44, 10);
      this.C.addBox(2.6F, -6.0F, -6.0F, 0, 3, 16);
      this.C.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.b = new ModelRenderer(this, 44, 5);
      this.b.addBox(-2.6F, -6.0F, -6.0F, 0, 3, 16);
      this.b.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.L = new ModelRenderer(this, 58, 0);
      this.L.addBox(-1.0F, -11.5F, 5.0F, 2, 16, 4);
      this.L.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.L, ((float)Math.PI / 6F), 0.0F, 0.0F);
      this.o = new ModelRenderer(this, 80, 12);
      this.o.addBox(-2.5F, -10.1F, -7.0F, 5, 5, 12, 0.2F);
      this.o.setRotationPoint(0.0F, 4.0F, -10.0F);
      this.setBoxRotation(this.o, ((float)Math.PI / 6F), 0.0F, 0.0F);
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      EntityHorse var9 = (EntityHorse)var1;
      int var10 = var9.getHorseType();
      float var11 = var9.P(0.0F);
      boolean var12 = var9.VD();
      boolean var13 = var12 && var9.isHorseSaddled();
      boolean var14 = var12 && var9.isChested();
      boolean var15 = var10 == 1 || var10 == 2;
      float var16 = var9.getHorseSize();
      boolean var17 = var9.riddenByEntity != null;
      if (var13) {
         this.o.Y(var7);
         this.N.Y(var7);
         this.Q.Y(var7);
         this.S.Y(var7);
         this.M.Y(var7);
         this.i.Y(var7);
         this.r.Y(var7);
         this.E.Y(var7);
         this.v.Y(var7);
         this.V.Y(var7);
         if (var17) {
            this.C.Y(var7);
            this.b.Y(var7);
         }
      }

      if (!var12) {
         GlStateManager.pushMatrix();
         GlStateManager.scale(var16, 0.5F + var16 * 0.5F, var16);
         GlStateManager.translate(0.0F, 0.95F * (1.0F - var16), 0.0F);
      }

      this.G.Y(var7);
      this.f.Y(var7);
      this.n.Y(var7);
      this.F.Y(var7);
      this.q.Y(var7);
      this.I.Y(var7);
      this.t.Y(var7);
      this.P.Y(var7);
      this.l.Y(var7);
      this.D.Y(var7);
      this.W.Y(var7);
      this.m.Y(var7);
      if (!var12) {
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.scale(var16, var16, var16);
         GlStateManager.translate(0.0F, 1.35F * (1.0F - var16), 0.0F);
      }

      this.h.Y(var7);
      this.e.Y(var7);
      this.O.Y(var7);
      this.a.Y(var7);
      this.H.Y(var7);
      this.L.Y(var7);
      if (!var12) {
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         float var18 = 0.5F + var16 * var16 * 0.5F;
         GlStateManager.scale(var18, var18, var18);
         if (var11 <= 0.0F) {
            GlStateManager.translate(0.0F, 1.35F * (1.0F - var16), 0.0F);
         } else {
            GlStateManager.translate(0.0F, 0.9F * (1.0F - var16) * var11 + 1.35F * (1.0F - var16) * (1.0F - var11), 0.15F * (1.0F - var16) * var11);
         }
      }

      if (var15) {
         this.X.Y(var7);
         this.K.Y(var7);
      } else {
         this.U.Y(var7);
         this.B.Y(var7);
      }

      this.s.Y(var7);
      if (!var12) {
         GlStateManager.popMatrix();
      }

      if (var14) {
         this.Z.Y(var7);
         this.d.Y(var7);
      }

   }

   public void setBoxRotation(ModelRenderer var1, float var2, float var3, float var4) {
      var1.rotateAngleX = var2;
      var1.rotateAngleY = var3;
      var1.rotateAngleZ = var4;
   }

   public float updateHorseRotation(float var1, float var2, float var3) {
      float var5;
      for(var5 = var2 - var1; var5 < -180.0F; var5 += 360.0F) {
      }

      while(var5 >= 180.0F) {
         var5 -= 360.0F;
      }

      return var1 + var3 * var5;
   }

   public void setLivingAnimations(EntityLivingBase var1, float var2, float var3, float var4) {
      super.setLivingAnimations(var1, var2, var3, var4);
      float var6 = this.updateHorseRotation(var1.prevRenderYawOffset, var1.renderYawOffset, var4);
      float var7 = this.updateHorseRotation(var1.prevRotationYawHead, var1.rotationYawHead, var4);
      float var8 = var1.prevRotationPitch + (var1.rotationPitch - var1.prevRotationPitch) * var4;
      float var9 = var7 - var6;
      float var10 = var8 / (180F / (float)Math.PI);
      if (var9 > 20.0F) {
         var9 = 20.0F;
      }

      if (var9 < -20.0F) {
         var9 = -20.0F;
      }

      if (var3 > 0.2F) {
         var10 += MathHelper.cos(var2 * 0.4F) * 0.15F * var3;
      }

      EntityHorse var11 = (EntityHorse)var1;
      float var12 = var11.P(var4);
      float var13 = var11.getRearingAmount(var4);
      float var14 = 1.0F - var13;
      float var15 = var11.Z(var4);
      boolean var16 = var11.OC != 0;
      boolean var17 = var11.isHorseSaddled();
      boolean var18 = var11.riddenByEntity != null;
      float var19 = (float)var1.ticksExisted + var4;
      float var20 = MathHelper.cos(var2 * 0.6662F + (float)Math.PI);
      float var21 = var20 * 0.8F * var3;
      this.s.rotationPointY = 4.0F;
      this.s.rotationPointZ = -10.0F;
      this.e.rotationPointY = 3.0F;
      this.O.rotationPointZ = 14.0F;
      this.d.rotationPointY = 3.0F;
      this.d.rotationPointZ = 10.0F;
      this.h.rotateAngleX = 0.0F;
      this.s.rotateAngleX = ((float)Math.PI / 6F) + var10;
      this.s.rotateAngleY = var9 / (180F / (float)Math.PI);
      this.s.rotateAngleX = var13 * (0.2617994F + var10) + var12 * 2.18166F + (1.0F - Math.max(var13, var12)) * this.s.rotateAngleX;
      this.s.rotateAngleY = var13 * var9 / (180F / (float)Math.PI) + (1.0F - Math.max(var13, var12)) * this.s.rotateAngleY;
      this.s.rotationPointY = var13 * -6.0F + var12 * 11.0F + (1.0F - Math.max(var13, var12)) * this.s.rotationPointY;
      this.s.rotationPointZ = var13 * -1.0F + var12 * -10.0F + (1.0F - Math.max(var13, var12)) * this.s.rotationPointZ;
      this.e.rotationPointY = var13 * 9.0F + var14 * this.e.rotationPointY;
      this.O.rotationPointZ = var13 * 18.0F + var14 * this.O.rotationPointZ;
      this.d.rotationPointY = var13 * 5.5F + var14 * this.d.rotationPointY;
      this.d.rotationPointZ = var13 * 15.0F + var14 * this.d.rotationPointZ;
      this.h.rotateAngleX = var13 * -45.0F / (180F / (float)Math.PI) + var14 * this.h.rotateAngleX;
      this.U.rotationPointY = this.s.rotationPointY;
      this.B.rotationPointY = this.s.rotationPointY;
      this.X.rotationPointY = this.s.rotationPointY;
      this.K.rotationPointY = this.s.rotationPointY;
      this.H.rotationPointY = this.s.rotationPointY;
      this.z.rotationPointY = 0.02F;
      this.Y.rotationPointY = 0.0F;
      this.L.rotationPointY = this.s.rotationPointY;
      this.U.rotationPointZ = this.s.rotationPointZ;
      this.B.rotationPointZ = this.s.rotationPointZ;
      this.X.rotationPointZ = this.s.rotationPointZ;
      this.K.rotationPointZ = this.s.rotationPointZ;
      this.H.rotationPointZ = this.s.rotationPointZ;
      this.z.rotationPointZ = 0.02F - var15 * 1.0F;
      this.Y.rotationPointZ = 0.0F + var15 * 1.0F;
      this.L.rotationPointZ = this.s.rotationPointZ;
      this.U.rotateAngleX = this.s.rotateAngleX;
      this.B.rotateAngleX = this.s.rotateAngleX;
      this.X.rotateAngleX = this.s.rotateAngleX;
      this.K.rotateAngleX = this.s.rotateAngleX;
      this.H.rotateAngleX = this.s.rotateAngleX;
      this.z.rotateAngleX = 0.0F - 0.09424778F * var15;
      this.Y.rotateAngleX = 0.0F + 0.15707964F * var15;
      this.L.rotateAngleX = this.s.rotateAngleX;
      this.U.rotateAngleY = this.s.rotateAngleY;
      this.B.rotateAngleY = this.s.rotateAngleY;
      this.X.rotateAngleY = this.s.rotateAngleY;
      this.K.rotateAngleY = this.s.rotateAngleY;
      this.H.rotateAngleY = this.s.rotateAngleY;
      this.z.rotateAngleY = 0.0F;
      this.Y.rotateAngleY = 0.0F;
      this.L.rotateAngleY = this.s.rotateAngleY;
      this.Z.rotateAngleX = var21 / 5.0F;
      this.d.rotateAngleX = -var21 / 5.0F;
      float var22 = ((float)Math.PI / 2F);
      float var23 = ((float)Math.PI * 1.5F);
      float var24 = (-(float)Math.PI / 3F);
      float var25 = 0.2617994F * var13;
      float var26 = MathHelper.cos(var19 * 0.6F + (float)Math.PI);
      this.t.rotationPointY = -2.0F * var13 + 9.0F * var14;
      this.t.rotationPointZ = -2.0F * var13 + -8.0F * var14;
      this.D.rotationPointY = this.t.rotationPointY;
      this.D.rotationPointZ = this.t.rotationPointZ;
      this.f.rotationPointY = this.G.rotationPointY + MathHelper.sin(((float)Math.PI / 2F) + var25 + var14 * -var20 * 0.5F * var3) * 7.0F;
      this.f.rotationPointZ = this.G.rotationPointZ + MathHelper.cos(((float)Math.PI * 1.5F) + var25 + var14 * -var20 * 0.5F * var3) * 7.0F;
      this.q.rotationPointY = this.F.rotationPointY + MathHelper.sin(((float)Math.PI / 2F) + var25 + var14 * var20 * 0.5F * var3) * 7.0F;
      this.q.rotationPointZ = this.F.rotationPointZ + MathHelper.cos(((float)Math.PI * 1.5F) + var25 + var14 * var20 * 0.5F * var3) * 7.0F;
      float var27 = ((-(float)Math.PI / 3F) + var26) * var13 + var21 * var14;
      float var28 = ((-(float)Math.PI / 3F) + -var26) * var13 + -var21 * var14;
      this.P.rotationPointY = this.t.rotationPointY + MathHelper.sin(((float)Math.PI / 2F) + var27) * 7.0F;
      this.P.rotationPointZ = this.t.rotationPointZ + MathHelper.cos(((float)Math.PI * 1.5F) + var27) * 7.0F;
      this.W.rotationPointY = this.D.rotationPointY + MathHelper.sin(((float)Math.PI / 2F) + var28) * 7.0F;
      this.W.rotationPointZ = this.D.rotationPointZ + MathHelper.cos(((float)Math.PI * 1.5F) + var28) * 7.0F;
      this.G.rotateAngleX = var25 + -var20 * 0.5F * var3 * var14;
      this.f.rotateAngleX = -0.08726646F * var13 + (-var20 * 0.5F * var3 - Math.max(0.0F, var20 * 0.5F * var3)) * var14;
      this.n.rotateAngleX = this.f.rotateAngleX;
      this.F.rotateAngleX = var25 + var20 * 0.5F * var3 * var14;
      this.q.rotateAngleX = -0.08726646F * var13 + (var20 * 0.5F * var3 - Math.max(0.0F, -var20 * 0.5F * var3)) * var14;
      this.I.rotateAngleX = this.q.rotateAngleX;
      this.t.rotateAngleX = var27;
      this.P.rotateAngleX = (this.t.rotateAngleX + (float)Math.PI * Math.max(0.0F, 0.2F + var26 * 0.2F)) * var13 + (var21 + Math.max(0.0F, var20 * 0.5F * var3)) * var14;
      this.l.rotateAngleX = this.P.rotateAngleX;
      this.D.rotateAngleX = var28;
      this.W.rotateAngleX = (this.D.rotateAngleX + (float)Math.PI * Math.max(0.0F, 0.2F - var26 * 0.2F)) * var13 + (-var21 + Math.max(0.0F, -var20 * 0.5F * var3)) * var14;
      this.m.rotateAngleX = this.W.rotateAngleX;
      this.n.rotationPointY = this.f.rotationPointY;
      this.n.rotationPointZ = this.f.rotationPointZ;
      this.I.rotationPointY = this.q.rotationPointY;
      this.I.rotationPointZ = this.q.rotationPointZ;
      this.l.rotationPointY = this.P.rotationPointY;
      this.l.rotationPointZ = this.P.rotationPointZ;
      this.m.rotationPointY = this.W.rotationPointY;
      this.m.rotationPointZ = this.W.rotationPointZ;
      if (var17) {
         this.N.rotationPointY = var13 * 0.5F + var14 * 2.0F;
         this.N.rotationPointZ = var13 * 11.0F + var14 * 2.0F;
         this.Q.rotationPointY = this.N.rotationPointY;
         this.S.rotationPointY = this.N.rotationPointY;
         this.M.rotationPointY = this.N.rotationPointY;
         this.r.rotationPointY = this.N.rotationPointY;
         this.i.rotationPointY = this.N.rotationPointY;
         this.E.rotationPointY = this.N.rotationPointY;
         this.Z.rotationPointY = this.d.rotationPointY;
         this.Q.rotationPointZ = this.N.rotationPointZ;
         this.S.rotationPointZ = this.N.rotationPointZ;
         this.M.rotationPointZ = this.N.rotationPointZ;
         this.r.rotationPointZ = this.N.rotationPointZ;
         this.i.rotationPointZ = this.N.rotationPointZ;
         this.E.rotationPointZ = this.N.rotationPointZ;
         this.Z.rotationPointZ = this.d.rotationPointZ;
         this.N.rotateAngleX = this.h.rotateAngleX;
         this.Q.rotateAngleX = this.h.rotateAngleX;
         this.S.rotateAngleX = this.h.rotateAngleX;
         this.C.rotationPointY = this.s.rotationPointY;
         this.b.rotationPointY = this.s.rotationPointY;
         this.o.rotationPointY = this.s.rotationPointY;
         this.v.rotationPointY = this.s.rotationPointY;
         this.V.rotationPointY = this.s.rotationPointY;
         this.C.rotationPointZ = this.s.rotationPointZ;
         this.b.rotationPointZ = this.s.rotationPointZ;
         this.o.rotationPointZ = this.s.rotationPointZ;
         this.v.rotationPointZ = this.s.rotationPointZ;
         this.V.rotationPointZ = this.s.rotationPointZ;
         this.C.rotateAngleX = var10;
         this.b.rotateAngleX = var10;
         this.o.rotateAngleX = this.s.rotateAngleX;
         this.v.rotateAngleX = this.s.rotateAngleX;
         this.V.rotateAngleX = this.s.rotateAngleX;
         this.o.rotateAngleY = this.s.rotateAngleY;
         this.v.rotateAngleY = this.s.rotateAngleY;
         this.C.rotateAngleY = this.s.rotateAngleY;
         this.V.rotateAngleY = this.s.rotateAngleY;
         this.b.rotateAngleY = this.s.rotateAngleY;
         if (var18) {
            this.M.rotateAngleX = (-(float)Math.PI / 3F);
            this.i.rotateAngleX = (-(float)Math.PI / 3F);
            this.r.rotateAngleX = (-(float)Math.PI / 3F);
            this.E.rotateAngleX = (-(float)Math.PI / 3F);
            this.M.rotateAngleZ = 0.0F;
            this.i.rotateAngleZ = 0.0F;
            this.r.rotateAngleZ = 0.0F;
            this.E.rotateAngleZ = 0.0F;
         } else {
            this.M.rotateAngleX = var21 / 3.0F;
            this.i.rotateAngleX = var21 / 3.0F;
            this.r.rotateAngleX = var21 / 3.0F;
            this.E.rotateAngleX = var21 / 3.0F;
            this.M.rotateAngleZ = var21 / 5.0F;
            this.i.rotateAngleZ = var21 / 5.0F;
            this.r.rotateAngleZ = -var21 / 5.0F;
            this.E.rotateAngleZ = -var21 / 5.0F;
         }
      }

      var22 = -1.3089F + var3 * 1.5F;
      if (var22 > 0.0F) {
         var22 = 0.0F;
      }

      if (var16) {
         this.e.rotateAngleY = MathHelper.cos(var19 * 0.7F);
         var22 = 0.0F;
      } else {
         this.e.rotateAngleY = 0.0F;
      }

      this.O.rotateAngleY = this.e.rotateAngleY;
      this.a.rotateAngleY = this.e.rotateAngleY;
      this.O.rotationPointY = this.e.rotationPointY;
      this.a.rotationPointY = this.e.rotationPointY;
      this.O.rotationPointZ = this.e.rotationPointZ;
      this.a.rotationPointZ = this.e.rotationPointZ;
      this.e.rotateAngleX = var22;
      this.O.rotateAngleX = var22;
      this.a.rotateAngleX = -0.2618F + var22;
   }
}
