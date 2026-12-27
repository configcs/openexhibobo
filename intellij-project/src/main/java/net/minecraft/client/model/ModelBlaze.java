package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelBlaze extends ModelBase {
   public ModelRenderer[] blazeSticks = new ModelRenderer[12];
   public ModelRenderer blazeHead;

   public ModelBlaze() {
      for(int var2 = 0; var2 < this.blazeSticks.length; ++var2) {
         this.blazeSticks[var2] = new ModelRenderer(this, 0, 16);
         this.blazeSticks[var2].addBox(0.0F, 0.0F, 0.0F, 2, 8, 2);
      }

      this.blazeHead = new ModelRenderer(this, 0, 0);
      this.blazeHead.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      this.blazeHead.Y(var7);

      for(int var9 = 0; var9 < this.blazeSticks.length; ++var9) {
         this.blazeSticks[var9].Y(var7);
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      float var9 = var3 * (float)Math.PI * -0.1F;

      for(int var10 = 0; var10 < 4; ++var10) {
         this.blazeSticks[var10].rotationPointY = -2.0F + MathHelper.cos(((float)(var10 * 2) + var3) * 0.25F);
         this.blazeSticks[var10].rotationPointX = MathHelper.cos(var9) * 9.0F;
         this.blazeSticks[var10].rotationPointZ = MathHelper.sin(var9) * 9.0F;
         ++var9;
      }

      var9 = ((float)Math.PI / 4F) + var3 * (float)Math.PI * 0.03F;

      for(int var13 = 4; var13 < 8; ++var13) {
         this.blazeSticks[var13].rotationPointY = 2.0F + MathHelper.cos(((float)(var13 * 2) + var3) * 0.25F);
         this.blazeSticks[var13].rotationPointX = MathHelper.cos(var9) * 7.0F;
         this.blazeSticks[var13].rotationPointZ = MathHelper.sin(var9) * 7.0F;
         ++var9;
      }

      var9 = 0.47123894F + var3 * (float)Math.PI * -0.05F;

      for(int var14 = 8; var14 < 12; ++var14) {
         this.blazeSticks[var14].rotationPointY = 11.0F + MathHelper.cos(((float)var14 * 1.5F + var3) * 0.5F);
         this.blazeSticks[var14].rotationPointX = MathHelper.cos(var9) * 5.0F;
         this.blazeSticks[var14].rotationPointZ = MathHelper.sin(var9) * 5.0F;
         ++var9;
      }

      this.blazeHead.rotateAngleY = var4 / (180F / (float)Math.PI);
      this.blazeHead.rotateAngleX = var5 / (180F / (float)Math.PI);
   }
}
