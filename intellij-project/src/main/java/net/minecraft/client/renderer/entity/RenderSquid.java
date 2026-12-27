package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.util.ResourceLocation;

public class RenderSquid extends RenderLiving {
   public static final ResourceLocation squidTextures;

   public RenderSquid(RenderManager var1, ModelBase var2, float var3) {
      super(var1, var2, var3);
   }

   public ResourceLocation getEntityTexture(EntitySquid var1) {
      return squidTextures;
   }

   public void rotateCorpse(EntitySquid var1, float var2, float var3, float var4) {
      float var5 = var1.prevSquidPitch + (var1.D4 - var1.prevSquidPitch) * var4;
      float var6 = var1.prevSquidYaw + (var1.Dm - var1.prevSquidYaw) * var4;
      GlStateManager.translate(0.0F, 0.5F, 0.0F);
      GlStateManager.rotate(180.0F - var3, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(var5, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(var6, 0.0F, 1.0F, 0.0F);
      GlStateManager.translate(0.0F, -1.2F, 0.0F);
   }

   public float handleRotationFloat(EntitySquid var1, float var2) {
      return var1.lastTentacleAngle + (var1.DT - var1.lastTentacleAngle) * var2;
   }

   public float handleRotationFloat(EntityLivingBase var1, float var2) {
      return this.handleRotationFloat((EntitySquid)var1, var2);
   }

   public void rotateCorpse(EntityLivingBase var1, float var2, float var3, float var4) {
      this.rotateCorpse((EntitySquid)var1, var2, var3, var4);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntitySquid)var1);
   }

   static {
      String var0 = "textures/entity/squid.png";
      squidTextures = new ResourceLocation(var0);
   }
}
