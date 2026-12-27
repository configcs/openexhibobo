package net.minecraft.client.renderer.entity.layers;

import client.minecraft.CustomColors;
import net.minecraft.client.model.ModelSheep1;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class LayerSheepWool implements LayerRenderer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/sheep/sheep_fur.png");
   public final RenderSheep sheepRenderer;
   public ModelSheep1 sheepModel = new ModelSheep1();

   public LayerSheepWool(RenderSheep var1) {
      this.sheepRenderer = var1;
   }

   public void doRenderLayer(EntitySheep var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (!var1.getSheared() && !var1.isInvisible()) {
         this.sheepRenderer.bindTexture(TEXTURE);
         if (var1.hasCustomName() && "jeb_".equals(var1.getCustomNameTag())) {
            boolean var18 = true;
            int var11 = var1.ticksExisted / 25 + var1.getEntityId();
            int var12 = EnumDyeColor.values().length;
            int var13 = var11 % var12;
            int var14 = (var11 + 1) % var12;
            float var15 = ((float)(var1.ticksExisted % 25) + var4) / 25.0F;
            float[] var16 = EntitySheep.getDyeRgb(EnumDyeColor.byMetadata(var13));
            float[] var17 = EntitySheep.getDyeRgb(EnumDyeColor.byMetadata(var14));
            if (Config.isCustomColors()) {
               var16 = CustomColors.computeAmountArray_2(EnumDyeColor.byMetadata(var13), var16);
               var17 = CustomColors.computeAmountArray_2(EnumDyeColor.byMetadata(var14), var17);
            }

            GlStateManager.color(var16[0] * (1.0F - var15) + var17[0] * var15, var16[1] * (1.0F - var15) + var17[1] * var15, var16[2] * (1.0F - var15) + var17[2] * var15);
         } else {
            float[] var10 = EntitySheep.getDyeRgb(var1.getFleeceColor());
            if (Config.isCustomColors()) {
               var10 = CustomColors.computeAmountArray_2(var1.getFleeceColor(), var10);
            }

            GlStateManager.color(var10[0], var10[1], var10[2]);
         }

         this.sheepModel.setModelAttributes(this.sheepRenderer.getMainModel());
         this.sheepModel.setLivingAnimations(var1, var2, var3, var4);
         this.sheepModel.render(var1, var2, var3, var5, var6, var7, var8);
      }

   }

   public boolean shouldCombineTextures() {
      return true;
   }

   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.doRenderLayer((EntitySheep)var1, var2, var3, var4, var5, var6, var7, var8);
   }
}
