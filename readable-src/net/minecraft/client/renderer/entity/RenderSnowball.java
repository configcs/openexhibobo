package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class RenderSnowball extends Render {
   public final Item G;
   public final RenderItem m;

   public RenderSnowball(RenderManager var1, Item var2, RenderItem var3) {
      super(var1);
      this.G = var2;
      this.m = var3;
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var2, (float)var4, (float)var6);
      GlStateManager.enableRescaleNormal();
      GlStateManager.scale(0.5F, 0.5F, 0.5F);
      RenderManager var10000 = this.renderManager;
      GlStateManager.rotate(-RenderManager.j, 0.0F, 1.0F, 0.0F);
      var10000 = this.renderManager;
      GlStateManager.rotate(RenderManager.e, 1.0F, 0.0F, 0.0F);
      this.bindTexture(TextureMap.locationBlocksTexture);
      this.m.renderItem(this.b(var1), ItemCameraTransforms$TransformType.GROUND);
      GlStateManager.disableRescaleNormal();
      GlStateManager.popMatrix();
      super.doRender(var1, var2, var4, var6, var8, var9);
   }

   public ItemStack b(Entity var1) {
      return new ItemStack(this.G, 1, 0);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return TextureMap.locationBlocksTexture;
   }
}
