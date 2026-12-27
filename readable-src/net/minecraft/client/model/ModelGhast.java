package net.minecraft.client.model;

import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelGhast extends ModelBase {
   ModelRenderer body;
   ModelRenderer[] tentacles = new ModelRenderer[9];
   public static final long a = 1660L;

   public ModelGhast() {
      byte var2 = -16;
      this.body = new ModelRenderer(this, 0, 0);
      this.body.addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16);
      ModelRenderer var10000 = this.body;
      var10000.rotationPointY += (float)(24 + var2);
      Random var3 = new Random(a);

      for(int var4 = 0; var4 < this.tentacles.length; ++var4) {
         this.tentacles[var4] = new ModelRenderer(this, 0, 0);
         float var5 = (((float)(var4 % 3) - (float)(var4 / 3 % 2) * 0.5F + 0.25F) / 2.0F * 2.0F - 1.0F) * 5.0F;
         float var6 = ((float)(var4 / 3) / 2.0F * 2.0F - 1.0F) * 5.0F;
         int var7 = var3.nextInt(7) + 8;
         this.tentacles[var4].addBox(-1.0F, 0.0F, -1.0F, 2, var7, 2);
         this.tentacles[var4].rotationPointX = var5;
         this.tentacles[var4].rotationPointZ = var6;
         this.tentacles[var4].rotationPointY = (float)(31 + var2);
      }

   }

   public void setRotationAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
      for(int var9 = 0; var9 < this.tentacles.length; ++var9) {
         this.tentacles[var9].rotateAngleX = 0.2F * MathHelper.sin(var3 * 0.3F + (float)var9) + 0.4F;
      }

   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0F, 0.6F, 0.0F);
      this.body.Y(var7);

      for(ModelRenderer var12 : this.tentacles) {
         var12.Y(var7);
      }

      GlStateManager.popMatrix();
   }
}
