package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

public class RenderBiped extends RenderLiving {
   public static final ResourceLocation DEFAULT_RES_LOC;
   public ModelBiped modelBipedMain;
   public float z;

   public RenderBiped(RenderManager var1, ModelBiped var2, float var3) {
      this(var1, var2, var3, 1.0F);
      this.addLayer(new LayerHeldItem(this));
   }

   public RenderBiped(RenderManager var1, ModelBiped var2, float var3, float var4) {
      super(var1, var2, var3);
      this.modelBipedMain = var2;
      this.z = var4;
      this.addLayer(new LayerCustomHead(var2.bipedHead));
   }

   public ResourceLocation getEntityTexture(EntityLiving var1) {
      return DEFAULT_RES_LOC;
   }

   public void transformHeldFull3DItemLayer() {
      GlStateManager.translate(0.0F, 0.1875F, 0.0F);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityLiving)var1);
   }

   static {
      String var0 = "textures/entity/steve.png";
      DEFAULT_RES_LOC = new ResourceLocation(var0);
   }
}
