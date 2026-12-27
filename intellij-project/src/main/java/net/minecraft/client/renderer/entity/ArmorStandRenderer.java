package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelArmorStand;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.util.ResourceLocation;

public class ArmorStandRenderer extends RendererLivingEntity {
   public static final ResourceLocation TEXTURE_ARMOR_STAND;

   public ArmorStandRenderer(RenderManager var1) {
      super(var1, new ModelArmorStand(), 0.0F);
      ArmorStandRenderer$1 var2 = new ArmorStandRenderer$1(this, this);
      this.addLayer(var2);
      this.addLayer(new LayerHeldItem(this));
      this.addLayer(new LayerCustomHead(this.getMainModel().bipedHead));
   }

   public ResourceLocation getEntityTexture(EntityArmorStand var1) {
      return TEXTURE_ARMOR_STAND;
   }

   public ModelArmorStand getMainModel() {
      return (ModelArmorStand)super.getMainModel();
   }

   public void rotateCorpse(EntityArmorStand var1, float var2, float var3, float var4) {
      GlStateManager.rotate(180.0F - var3, 0.0F, 1.0F, 0.0F);
   }

   public boolean canRenderName(EntityArmorStand var1) {
      return var1.getAlwaysRenderNameTag();
   }

   public boolean canRenderName(EntityLivingBase var1) {
      return this.canRenderName((EntityArmorStand)var1);
   }

   public void rotateCorpse(EntityLivingBase var1, float var2, float var3, float var4) {
      this.rotateCorpse((EntityArmorStand)var1, var2, var3, var4);
   }

   public ModelBase getMainModel2() {
      return this.getMainModel();
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityArmorStand)var1);
   }

   public boolean canRenderName(Entity var1) {
      return this.canRenderName((EntityArmorStand)var1);
   }

   static {
      String var0 = "textures/entity/armorstand/wood.png";
      TEXTURE_ARMOR_STAND = new ResourceLocation(var0);
   }
}
