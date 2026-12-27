package net.minecraft.client.model;

import net.minecraft.entity.Entity;

public class ModelSquid extends ModelBase {
   ModelRenderer squidBody;
   ModelRenderer[] squidTentacles = new ModelRenderer[8];

   public ModelSquid() {
      byte var2 = -16;
      this.squidBody = new ModelRenderer(this, 0, 0);
      this.squidBody.addBox(-6.0F, -8.0F, -6.0F, 12, 16, 12);
      ModelRenderer var10000 = this.squidBody;
      var10000.rotationPointY += (float)(24 + var2);

      for(int var3 = 0; var3 < this.squidTentacles.length; ++var3) {
         this.squidTentacles[var3] = new ModelRenderer(this, 48, 0);
         double var4 = (double)var3 * Math.PI * (double)2.0F / (double)this.squidTentacles.length;
         float var6 = (float)Math.cos(var4) * 5.0F;
         float var7 = (float)Math.sin(var4) * 5.0F;
         this.squidTentacles[var3].addBox(-1.0F, 0.0F, -1.0F, 2, 18, 2);
         this.squidTentacles[var3].rotationPointX = var6;
         this.squidTentacles[var3].rotationPointZ = var7;
         this.squidTentacles[var3].rotationPointY = (float)(31 + var2);
         var4 = (double)var3 * Math.PI * (double)-2.0F / (double)this.squidTentacles.length + (Math.PI / 2D);
         this.squidTentacles[var3].rotateAngleY = (float)var4;
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      for(ModelRenderer var12 : this.squidTentacles) {
         var12.rotateAngleX = var3;
      }

   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      this.squidBody.Y(var7);

      for(int var9 = 0; var9 < this.squidTentacles.length; ++var9) {
         this.squidTentacles[var9].Y(var7);
      }

   }
}
