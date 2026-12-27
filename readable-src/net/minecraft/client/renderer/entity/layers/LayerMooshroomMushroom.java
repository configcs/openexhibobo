package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderMooshroom;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class LayerMooshroomMushroom implements LayerRenderer {
   public final RenderMooshroom mooshroomRenderer;
   public ModelRenderer F;
   public static final ResourceLocation w;
   public static boolean e;

   public static void Q() {
      e = Config.hasResource(w);
   }

   public LayerMooshroomMushroom(RenderMooshroom var1) {
      this.mooshroomRenderer = var1;
      this.F = new ModelRenderer(this.mooshroomRenderer.mainModel);
      this.F.C(16, 16);
      this.F.rotationPointX = -6.0F;
      this.F.rotationPointZ = -8.0F;
      this.F.rotateAngleY = MathHelper.PI / 4.0F;
      int[][] var3 = new int[][]{null, null, {16, 16, 0, 0}, {16, 16, 0, 0}, null, null};
      this.F.i(var3, 0.0F, 0.0F, 10.0F, 20.0F, 16.0F, 0.0F, 0.0F);
      int[][] var4 = new int[][]{null, null, null, null, {16, 16, 0, 0}, {16, 16, 0, 0}};
      this.F.i(var4, 10.0F, 0.0F, 0.0F, 0.0F, 16.0F, 20.0F, 0.0F);
   }

   public void doRenderLayer(EntityMooshroom var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (!var1.isChild() && !var1.isInvisible()) {
         BlockRendererDispatcher var10 = Minecraft.getMinecraft().getBlockRendererDispatcher();
         if (e) {
            this.mooshroomRenderer.bindTexture(w);
         } else {
            this.mooshroomRenderer.bindTexture(TextureMap.locationBlocksTexture);
         }

         GlStateManager.enableCull();
         GlStateManager.cullFace(1028);
         GlStateManager.pushMatrix();
         GlStateManager.scale(1.0F, -1.0F, 1.0F);
         GlStateManager.translate(0.2F, 0.35F, 0.5F);
         GlStateManager.rotate(42.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.pushMatrix();
         GlStateManager.translate(-0.5F, -0.5F, 0.5F);
         if (e) {
            this.F.Y(0.0625F);
         } else {
            var10.renderBlockBrightness(Blocks.red_mushroom.getDefaultState(), 1.0F);
         }

         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         GlStateManager.translate(0.1F, 0.0F, -0.6F);
         GlStateManager.rotate(42.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.translate(-0.5F, -0.5F, 0.5F);
         if (e) {
            this.F.Y(0.0625F);
         } else {
            var10.renderBlockBrightness(Blocks.red_mushroom.getDefaultState(), 1.0F);
         }

         GlStateManager.popMatrix();
         GlStateManager.popMatrix();
         GlStateManager.pushMatrix();
         ((ModelQuadruped)this.mooshroomRenderer.getMainModel()).head.postRender(0.0625F);
         GlStateManager.scale(1.0F, -1.0F, 1.0F);
         GlStateManager.translate(0.0F, 0.7F, -0.2F);
         GlStateManager.rotate(12.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.translate(-0.5F, -0.5F, 0.5F);
         if (e) {
            this.F.Y(0.0625F);
         } else {
            var10.renderBlockBrightness(Blocks.red_mushroom.getDefaultState(), 1.0F);
         }

         GlStateManager.popMatrix();
         GlStateManager.cullFace(1029);
         GlStateManager.disableCull();
      }

   }

   public boolean shouldCombineTextures() {
      return true;
   }

   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.doRenderLayer((EntityMooshroom)var1, var2, var3, var4, var5, var6, var7, var8);
   }

   static {
      String var0 = "textures/entity/cow/mushroom_red.png";
      w = new ResourceLocation(var0);
      e = false;
   }
}
