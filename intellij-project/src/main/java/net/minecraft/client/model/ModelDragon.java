package net.minecraft.client.model;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;

public class ModelDragon extends ModelBase {
   public ModelRenderer e;
   public ModelRenderer s;
   public ModelRenderer f;
   public ModelRenderer K;
   public ModelRenderer V;
   public ModelRenderer k;
   public ModelRenderer U;
   public ModelRenderer a;
   public ModelRenderer H;
   public ModelRenderer G;
   public ModelRenderer Z;
   public ModelRenderer C;
   public float partialTicks;

   public ModelDragon(float var1) {
      this.textureWidth = 256;
      this.textureHeight = 256;
      this.setTextureOffset("body.body", 0, 0);
      this.setTextureOffset("wing.skin", -56, 88);
      this.setTextureOffset("wingtip.skin", -56, 144);
      this.setTextureOffset("rearleg.main", 0, 0);
      this.setTextureOffset("rearfoot.main", 112, 0);
      this.setTextureOffset("rearlegtip.main", 196, 0);
      this.setTextureOffset("head.upperhead", 112, 30);
      this.setTextureOffset("wing.bone", 112, 88);
      this.setTextureOffset("head.upperlip", 176, 44);
      this.setTextureOffset("jaw.jaw", 176, 65);
      this.setTextureOffset("frontleg.main", 112, 104);
      this.setTextureOffset("wingtip.bone", 112, 136);
      this.setTextureOffset("frontfoot.main", 144, 104);
      this.setTextureOffset("neck.box", 192, 104);
      this.setTextureOffset("frontlegtip.main", 226, 138);
      this.setTextureOffset("body.scale", 220, 53);
      this.setTextureOffset("head.scale", 0, 0);
      this.setTextureOffset("neck.scale", 48, 0);
      this.setTextureOffset("head.nostril", 112, 0);
      float var2 = -16.0F;
      this.e = new ModelRenderer(this, "head");
      this.e.addBox("upperlip", -6.0F, -1.0F, -8.0F + var2, 12, 5, 16);
      this.e.addBox("upperhead", -8.0F, -8.0F, 6.0F + var2, 16, 16, 16);
      this.e.mirror = true;
      this.e.addBox("scale", -5.0F, -12.0F, 12.0F + var2, 2, 4, 6);
      this.e.addBox("nostril", -5.0F, -3.0F, -6.0F + var2, 2, 2, 4);
      this.e.mirror = false;
      this.e.addBox("scale", 3.0F, -12.0F, 12.0F + var2, 2, 4, 6);
      this.e.addBox("nostril", 3.0F, -3.0F, -6.0F + var2, 2, 2, 4);
      this.f = new ModelRenderer(this, "jaw");
      this.f.setRotationPoint(0.0F, 4.0F, 8.0F + var2);
      this.f.addBox("jaw", -6.0F, 0.0F, -16.0F, 12, 4, 16);
      this.e.addChild(this.f);
      this.s = new ModelRenderer(this, "neck");
      this.s.addBox("box", -5.0F, -5.0F, -5.0F, 10, 10, 10);
      this.s.addBox("scale", -1.0F, -9.0F, -3.0F, 2, 4, 6);
      this.K = new ModelRenderer(this, "body");
      this.K.setRotationPoint(0.0F, 4.0F, 8.0F);
      this.K.addBox("body", -12.0F, 0.0F, -16.0F, 24, 24, 64);
      this.K.addBox("scale", -1.0F, -6.0F, -10.0F, 2, 6, 12);
      this.K.addBox("scale", -1.0F, -6.0F, 10.0F, 2, 6, 12);
      this.K.addBox("scale", -1.0F, -6.0F, 30.0F, 2, 6, 12);
      this.Z = new ModelRenderer(this, "wing");
      this.Z.setRotationPoint(-12.0F, 5.0F, 2.0F);
      this.Z.addBox("bone", -56.0F, -4.0F, -4.0F, 56, 8, 8);
      this.Z.addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56);
      this.C = new ModelRenderer(this, "wingtip");
      this.C.setRotationPoint(-56.0F, 0.0F, 0.0F);
      this.C.addBox("bone", -56.0F, -2.0F, -2.0F, 56, 4, 4);
      this.C.addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56);
      this.Z.addChild(this.C);
      this.k = new ModelRenderer(this, "frontleg");
      this.k.setRotationPoint(-12.0F, 20.0F, 2.0F);
      this.k.addBox("main", -4.0F, -4.0F, -4.0F, 8, 24, 8);
      this.a = new ModelRenderer(this, "frontlegtip");
      this.a.setRotationPoint(0.0F, 20.0F, -1.0F);
      this.a.addBox("main", -3.0F, -1.0F, -3.0F, 6, 24, 6);
      this.k.addChild(this.a);
      this.G = new ModelRenderer(this, "frontfoot");
      this.G.setRotationPoint(0.0F, 23.0F, 0.0F);
      this.G.addBox("main", -4.0F, 0.0F, -12.0F, 8, 4, 16);
      this.a.addChild(this.G);
      this.V = new ModelRenderer(this, "rearleg");
      this.V.setRotationPoint(-16.0F, 16.0F, 42.0F);
      this.V.addBox("main", -8.0F, -4.0F, -8.0F, 16, 32, 16);
      this.U = new ModelRenderer(this, "rearlegtip");
      this.U.setRotationPoint(0.0F, 32.0F, -4.0F);
      this.U.addBox("main", -6.0F, -2.0F, 0.0F, 12, 32, 12);
      this.V.addChild(this.U);
      this.H = new ModelRenderer(this, "rearfoot");
      this.H.setRotationPoint(0.0F, 31.0F, 4.0F);
      this.H.addBox("main", -9.0F, 0.0F, -20.0F, 18, 6, 24);
      this.U.addChild(this.H);
   }

   public void setLivingAnimations(EntityLivingBase var1, float var2, float var3, float var4) {
      this.partialTicks = var4;
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      GlStateManager.pushMatrix();
      EntityDragon var9 = (EntityDragon)var1;
      float var10 = var9.prevAnimTime + (var9.UL - var9.prevAnimTime) * this.partialTicks;
      this.f.rotateAngleX = (float)(Math.sin((double)(var10 * (float)Math.PI * 2.0F)) + (double)1.0F) * 0.2F;
      float var11 = (float)(Math.sin((double)(var10 * (float)Math.PI * 2.0F - 1.0F)) + (double)1.0F);
      var11 = (var11 * var11 * 1.0F + var11 * 2.0F) * 0.05F;
      GlStateManager.translate(0.0F, var11 - 2.0F, -3.0F);
      GlStateManager.rotate(var11 * 2.0F, 1.0F, 0.0F, 0.0F);
      float var12 = -30.0F;
      float var13 = 0.0F;
      float var14 = 1.5F;
      double[] var15 = var9.getMovementOffsets(6, this.partialTicks);
      float var16 = this.updateRotations(var9.getMovementOffsets(5, this.partialTicks)[0] - var9.getMovementOffsets(10, this.partialTicks)[0]);
      float var17 = this.updateRotations(var9.getMovementOffsets(5, this.partialTicks)[0] + (double)(var16 / 2.0F));
      var12 += 2.0F;
      float var18 = var10 * (float)Math.PI * 2.0F;
      var12 = 20.0F;
      float var19 = -12.0F;

      for(int var20 = 0; var20 < 5; ++var20) {
         double[] var21 = var9.getMovementOffsets(5 - var20, this.partialTicks);
         float var22 = (float)Math.cos((double)((float)var20 * 0.45F + var18)) * 0.15F;
         this.s.rotateAngleY = this.updateRotations(var21[0] - var15[0]) * (float)Math.PI / 180.0F * var14;
         this.s.rotateAngleX = var22 + (float)(var21[1] - var15[1]) * (float)Math.PI / 180.0F * var14 * 5.0F;
         this.s.rotateAngleZ = -this.updateRotations(var21[0] - (double)var17) * (float)Math.PI / 180.0F * var14;
         this.s.rotationPointY = var12;
         this.s.rotationPointZ = var19;
         this.s.rotationPointX = var13;
         var12 = (float)((double)var12 + Math.sin((double)this.s.rotateAngleX) * (double)10.0F);
         var19 = (float)((double)var19 - Math.cos((double)this.s.rotateAngleY) * Math.cos((double)this.s.rotateAngleX) * (double)10.0F);
         var13 = (float)((double)var13 - Math.sin((double)this.s.rotateAngleY) * Math.cos((double)this.s.rotateAngleX) * (double)10.0F);
         this.s.Y(var7);
      }

      this.e.rotationPointY = var12;
      this.e.rotationPointZ = var19;
      this.e.rotationPointX = var13;
      double[] var31 = var9.getMovementOffsets(0, this.partialTicks);
      this.e.rotateAngleY = this.updateRotations(var31[0] - var15[0]) * (float)Math.PI / 180.0F * 1.0F;
      this.e.rotateAngleZ = -this.updateRotations(var31[0] - (double)var17) * (float)Math.PI / 180.0F * 1.0F;
      this.e.Y(var7);
      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(-var16 * var14 * 1.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.translate(0.0F, -1.0F, 0.0F);
      this.K.rotateAngleZ = 0.0F;
      this.K.Y(var7);

      for(int var33 = 0; var33 < 2; ++var33) {
         GlStateManager.enableCull();
         float var35 = var10 * (float)Math.PI * 2.0F;
         this.Z.rotateAngleX = 0.125F - (float)Math.cos((double)var35) * 0.2F;
         this.Z.rotateAngleY = 0.25F;
         this.Z.rotateAngleZ = (float)(Math.sin((double)var35) + (double)0.125F) * 0.8F;
         this.C.rotateAngleZ = -((float)(Math.sin((double)(var35 + 2.0F)) + (double)0.5F)) * 0.75F;
         this.V.rotateAngleX = 1.0F + var11 * 0.1F;
         this.U.rotateAngleX = 0.5F + var11 * 0.1F;
         this.H.rotateAngleX = 0.75F + var11 * 0.1F;
         this.k.rotateAngleX = 1.3F + var11 * 0.1F;
         this.a.rotateAngleX = -0.5F - var11 * 0.1F;
         this.G.rotateAngleX = 0.75F + var11 * 0.1F;
         this.Z.Y(var7);
         this.k.Y(var7);
         this.V.Y(var7);
         GlStateManager.scale(-1.0F, 1.0F, 1.0F);
         if (var33 == 0) {
            GlStateManager.cullFace(1028);
         }
      }

      GlStateManager.popMatrix();
      GlStateManager.cullFace(1029);
      GlStateManager.disableCull();
      float var34 = -((float)Math.sin((double)(var10 * (float)Math.PI * 2.0F))) * 0.0F;
      var18 = var10 * (float)Math.PI * 2.0F;
      var12 = 10.0F;
      var19 = 60.0F;
      var13 = 0.0F;
      var15 = var9.getMovementOffsets(11, this.partialTicks);

      for(int var36 = 0; var36 < 12; ++var36) {
         var31 = var9.getMovementOffsets(12 + var36, this.partialTicks);
         var34 = (float)((double)var34 + Math.sin((double)((float)var36 * 0.45F + var18)) * (double)0.05F);
         this.s.rotateAngleY = (this.updateRotations(var31[0] - var15[0]) * var14 + 180.0F) * (float)Math.PI / 180.0F;
         this.s.rotateAngleX = var34 + (float)(var31[1] - var15[1]) * (float)Math.PI / 180.0F * var14 * 5.0F;
         this.s.rotateAngleZ = this.updateRotations(var31[0] - (double)var17) * (float)Math.PI / 180.0F * var14;
         this.s.rotationPointY = var12;
         this.s.rotationPointZ = var19;
         this.s.rotationPointX = var13;
         var12 = (float)((double)var12 + Math.sin((double)this.s.rotateAngleX) * (double)10.0F);
         var19 = (float)((double)var19 - Math.cos((double)this.s.rotateAngleY) * Math.cos((double)this.s.rotateAngleX) * (double)10.0F);
         var13 = (float)((double)var13 - Math.sin((double)this.s.rotateAngleY) * Math.cos((double)this.s.rotateAngleX) * (double)10.0F);
         this.s.Y(var7);
      }

      GlStateManager.popMatrix();
   }

   public float updateRotations(double var1) {
      while(var1 >= (double)180.0F) {
         var1 -= (double)360.0F;
      }

      while(var1 < (double)-180.0F) {
         var1 += (double)360.0F;
      }

      return (float)var1;
   }
}
