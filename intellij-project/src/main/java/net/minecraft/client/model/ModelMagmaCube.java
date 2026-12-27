package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMagmaCube;

public class ModelMagmaCube extends ModelBase {
   ModelRenderer[] segments = new ModelRenderer[8];
   ModelRenderer core;

   public ModelMagmaCube() {
      for(int var2 = 0; var2 < this.segments.length; ++var2) {
         byte var3 = 0;
         int var4 = var2;
         if (var2 == 2) {
            var3 = 24;
            var4 = 10;
         } else if (var2 == 3) {
            var3 = 24;
            var4 = 19;
         }

         this.segments[var2] = new ModelRenderer(this, var3, var4);
         this.segments[var2].addBox(-4.0F, (float)(16 + var2), -4.0F, 8, 1, 8);
      }

      this.core = new ModelRenderer(this, 0, 16);
      this.core.addBox(-2.0F, 18.0F, -2.0F, 4, 4, 4);
   }

   public void setLivingAnimations(EntityLivingBase var1, float var2, float var3, float var4) {
      EntityMagmaCube var6 = (EntityMagmaCube)var1;
      float var7 = var6.prevSquishFactor + (var6.squishFactor - var6.prevSquishFactor) * var4;
      if (var7 < 0.0F) {
         var7 = 0.0F;
      }

      for(int var8 = 0; var8 < this.segments.length; ++var8) {
         this.segments[var8].rotationPointY = (float)(-(4 - var8)) * var7 * 1.7F;
      }

   }

   public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      this.setRotationAngles(var2, var3, var4, var5, var6, var7, var1);
      this.core.Y(var7);

      for(int var9 = 0; var9 < this.segments.length; ++var9) {
         this.segments[var9].Y(var7);
      }

   }
}
