package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderChicken extends RenderLiving {
   public static final ResourceLocation chickenTextures;

   public RenderChicken(RenderManager var1, ModelBase var2, float var3) {
      super(var1, var2, var3);
   }

   public ResourceLocation getEntityTexture(EntityChicken var1) {
      return chickenTextures;
   }

   public float handleRotationFloat(EntityChicken var1, float var2) {
      float var3 = var1.p9 + (var1.wingRotation - var1.p9) * var2;
      float var4 = var1.pY + (var1.destPos - var1.pY) * var2;
      return (MathHelper.sin(var3) + 1.0F) * var4;
   }

   public float handleRotationFloat(EntityLivingBase var1, float var2) {
      return this.handleRotationFloat((EntityChicken)var1, var2);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityChicken)var1);
   }

   static {
      String var0 = "textures/entity/chicken.png";
      chickenTextures = new ResourceLocation(var0);
   }
}
