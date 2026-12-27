package net.minecraft.client.renderer.entity.layers;

import client.minecraft.CustomItems;
import client.minecraft.Reflector;
import client.minecraft.ReflectorForge;
import client.minecraft.Shaders;
import client.minecraft.ShadersRender;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public abstract class LayerArmorBase implements LayerRenderer {
   public static final ResourceLocation ENCHANTED_ITEM_GLINT_RES = new ResourceLocation("textures/misc/enchanted_item_glint.png");
   public ModelBase j;
   public ModelBase p;
   public final RendererLivingEntity renderer;
   public float u = 1.0F;
   public float h = 1.0F;
   public float H = 1.0F;
   public float O = 1.0F;
   public boolean skipRenderGlint;
   public static final Map ARMOR_TEXTURE_RES_MAP = Maps.newHashMap();

   public LayerArmorBase(RendererLivingEntity var1) {
      this.renderer = var1;
      this.initArmor();
   }

   @Override
   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      this.renderLayer(var1, var2, var3, var4, var5, var6, var7, var8, 4);
      this.renderLayer(var1, var2, var3, var4, var5, var6, var7, var8, 3);
      this.renderLayer(var1, var2, var3, var4, var5, var6, var7, var8, 2);
      this.renderLayer(var1, var2, var3, var4, var5, var6, var7, var8, 1);
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

   public void renderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
      ItemStack var11 = this.getCurrentArmor(var1, var9);
      if (var11 != null && var11.getItem() instanceof ItemArmor) {
         ItemArmor var12 = (ItemArmor)var11.getItem();
         ModelBase var13 = this.getArmorModel(var9);
         var13.setModelAttributes(this.renderer.getMainModel());
         var13.setLivingAnimations(var1, var2, var3, var4);
         if (Reflector.reflectorClass_22.exists()) {
            var13 = this.getArmorModelHook(var1, var11, var9, var13);
         }

         this.setModelPartVisible(var13, var9);
         boolean var14 = this.isSlotForLeggings(var9);
         if (!Config.isCustomItems() || !CustomItems.isItemStack(var11, var14 ? 2 : 1, (String)null)) {
            if (Reflector.reflectorMethod_58.exists()) {
               this.renderer.bindTexture(this.getArmorResource(var1, var11, var14 ? 2 : 1, (String)null));
            } else {
               this.renderer.bindTexture(this.getArmorResource(var12, var14));
            }
         }

         if (Reflector.reflectorMethod_58.exists()) {
            if (ReflectorForge.isItemArmor(var12, var11)) {
               int var19 = var12.getColor(var11);
               float var20 = (var19 >> 16 & 0xFF) / 255.0F;
               float var21 = (var19 >> 8 & 0xFF) / 255.0F;
               float var22 = (var19 & 0xFF) / 255.0F;
               GlStateManager.color(this.h * var20, this.H * var21, this.O * var22, this.u);
               var13.render(var1, var2, var3, var5, var6, var7, var8);
               if (!Config.isCustomItems() || !CustomItems.isItemStack(var11, var14 ? 2 : 1, "overlay")) {
                  this.renderer.bindTexture(this.getArmorResource(var1, var11, var14 ? 2 : 1, "overlay"));
               }
            }

            GlStateManager.color(this.h, this.H, this.O, this.u);
            var13.render(var1, var2, var3, var5, var6, var7, var8);
            if (!this.skipRenderGlint
               && var11.hasEffect()
               && (!Config.isCustomItems() || !CustomItems.isEntityLivingBase(var1, var11, var13, var2, var3, var4, var5, var6, var7, var8))) {
               this.renderGlint(var1, var13, var2, var3, var4, var5, var6, var7, var8);
            }

            return;
         }

         switch (LayerArmorBase$1.H[var12.getArmorMaterial().ordinal()]) {
            case 1:
               int var15 = var12.getColor(var11);
               float var16 = (var15 >> 16 & 0xFF) / 255.0F;
               float var17 = (var15 >> 8 & 0xFF) / 255.0F;
               float var18 = (var15 & 0xFF) / 255.0F;
               GlStateManager.color(this.h * var16, this.H * var17, this.O * var18, this.u);
               var13.render(var1, var2, var3, var5, var6, var7, var8);
               if (!Config.isCustomItems() || !CustomItems.isItemStack(var11, var14 ? 2 : 1, "overlay")) {
                  this.renderer.bindTexture(this.getArmorResource(var12, var14, "overlay"));
               }
            case 2:
            case 3:
            case 4:
            case 5:
               GlStateManager.color(this.h, this.H, this.O, this.u);
               var13.render(var1, var2, var3, var5, var6, var7, var8);
         }

         if (!this.skipRenderGlint
            && var11.isItemEnchanted()
            && (!Config.isCustomItems() || !CustomItems.isEntityLivingBase(var1, var11, var13, var2, var3, var4, var5, var6, var7, var8))) {
            this.renderGlint(var1, var13, var2, var3, var4, var5, var6, var7, var8);
         }
      }
   }

   public ItemStack getCurrentArmor(EntityLivingBase var1, int var2) {
      return var1.getCurrentArmor(var2 - 1);
   }

   public ModelBase getArmorModel(int var1) {
      return this.isSlotForLeggings(var1) ? this.j : this.p;
   }

   public boolean isSlotForLeggings(int var1) {
      return var1 == 2;
   }

   public void renderGlint(EntityLivingBase var1, ModelBase var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      if (!Config.isShaders() || !Shaders.isShadowPass) {
         float var11 = var1.ticksExisted + var5;
         this.renderer.bindTexture(ENCHANTED_ITEM_GLINT_RES);
         if (Config.isShaders()) {
            ShadersRender.beginArmorGlint();
         }

         GlStateManager.enableBlend();
         GlStateManager.depthFunc(514);
         GlStateManager.depthMask(false);
         float var12 = 0.5F;
         GlStateManager.color(var12, var12, var12, 1.0F);

         for (int var13 = 0; var13 < 2; var13++) {
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(768, 1);
            float var14 = 0.76F;
            GlStateManager.color(0.5F * var14, 0.25F * var14, 0.8F * var14, 1.0F);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float var15 = 0.33333334F;
            GlStateManager.scale(var15, var15, var15);
            GlStateManager.rotate(30.0F - var13 * 60.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(0.0F, var11 * (0.001F + var13 * 0.003F) * 20.0F, 0.0F);
            GlStateManager.matrixMode(5888);
            var2.render(var1, var3, var4, var6, var7, var8, var9);
         }

         GlStateManager.matrixMode(5890);
         GlStateManager.loadIdentity();
         GlStateManager.matrixMode(5888);
         GlStateManager.enableLighting();
         GlStateManager.depthMask(true);
         GlStateManager.depthFunc(515);
         GlStateManager.disableBlend();
         if (Config.isShaders()) {
            ShadersRender.endArmorGlint();
         }
      }
   }

   public ResourceLocation getArmorResource(ItemArmor var1, boolean var2) {
      return this.getArmorResource(var1, var2, (String)null);
   }

   public ResourceLocation getArmorResource(ItemArmor var1, boolean var2, String var3) {
      String var4 = String.format(
         "textures/models/armor/%s_layer_%d%s.png", var1.getArmorMaterial().getName(), var2 ? 2 : 1, var3 == null ? "" : String.format("_%s", var3)
      );
      ResourceLocation var5 = (ResourceLocation)ARMOR_TEXTURE_RES_MAP.get(var4);
      if (var5 == null) {
         var5 = new ResourceLocation(var4);
         ARMOR_TEXTURE_RES_MAP.put(var4, var5);
      }

      return var5;
   }

   public abstract void initArmor();

   public abstract void setModelPartVisible(ModelBase var1, int var2);

   public ModelBase getArmorModelHook(EntityLivingBase var1, ItemStack var2, int var3, ModelBase var4) {
      return var4;
   }

   public ResourceLocation getArmorResource(Entity var1, ItemStack var2, int var3, String var4) {
      ItemArmor var5 = (ItemArmor)var2.getItem();
      String var6 = var5.getArmorMaterial().getName();
      String var7 = "minecraft";
      int var8 = var6.indexOf(58);
      if (var8 != -1) {
         var7 = var6.substring(0, var8);
         var6 = var6.substring(var8 + 1);
      }

      String var9 = String.format(
         "%s:textures/models/armor/%s_layer_%d%s.png", var7, var6, this.isSlotForLeggings(var3) ? 2 : 1, var4 == null ? "" : String.format("_%s", var4)
      );
      var9 = Reflector.invokeStaticString(Reflector.reflectorMethod_58, new Object[]{var1, var2, var9, var3, var4});
      ResourceLocation var10 = (ResourceLocation)ARMOR_TEXTURE_RES_MAP.get(var9);
      if (var10 == null) {
         var10 = new ResourceLocation(var9);
         ARMOR_TEXTURE_RES_MAP.put(var9, var10);
      }

      return var10;
   }
}
