package client.minecraft;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class PlayerItemModel {
   public Dimension dimension = null;
   public boolean usePlayerSkin = false;
   public PlayerModelPart[] playerModelPartArray = new PlayerModelPart[0];
   public ResourceLocation resource = null;
   public BufferedImage bufferedImage = null;
   public DynamicTexture dynamicTexture = null;
   public final ResourceLocation resource_2 = new ResourceLocation("textures/blocks/wool_colored_red.png");
   public static final int PART_BODY = 0;
   public static final int PART_HEAD = 1;
   public static final int PART_LEFT_ARM = 2;
   public static final int PART_RIGHT_ARM = 3;
   public static final int PART_LEFT_LEG = 4;
   public static final int PART_RIGHT_LEG = 5;
   public static final int PART_CAPE = 6;
   public static final String DEFAULT_TEXTURE_PATH = "textures/blocks/wool_colored_red.png";

   public PlayerItemModel(Dimension var1, boolean var2, PlayerModelPart[] var3) {
      this.dimension = var1;
      this.usePlayerSkin = var2;
      this.playerModelPartArray = var3;
   }

   public void render(ModelBiped var1, AbstractClientPlayer var2, float var3, float var4) {
      TextureManager var6 = Config.getTextureManager();
      if (this.usePlayerSkin) {
         var6.bindTexture(var2.getLocationSkin());
      } else if (this.resource != null) {
         if (this.dynamicTexture == null && this.bufferedImage != null) {
            this.dynamicTexture = new DynamicTexture(this.bufferedImage);
            Minecraft.getMinecraft().getTextureManager().loadTexture(this.resource, this.dynamicTexture);
         }

         var6.bindTexture(this.resource);
      } else {
         var6.bindTexture(this.resource_2);
      }

      for(int var7 = 0; var7 < this.playerModelPartArray.length; ++var7) {
         PlayerModelPart var8 = this.playerModelPartArray[var7];
         GlStateManager.pushMatrix();
         if (var2.isSneaking()) {
            GlStateManager.translate(0.0F, 0.2F, 0.0F);
         }

         var8.render(var1, var3);
         GlStateManager.popMatrix();
      }

   }

   public static ModelRenderer computeModelRenderer(ModelBiped var0, int var1) {
      switch (var1) {
         case 0 -> {
            return var0.bipedBody;
         }
         case 1 -> {
            return var0.bipedHead;
         }
         case 2 -> {
            return var0.bipedLeftArm;
         }
         case 3 -> {
            return var0.bipedRightArm;
         }
         case 4 -> {
            return var0.bipedLeftLeg;
         }
         case 5 -> {
            return var0.bipedRightLeg;
         }
         default -> {
            return null;
         }
      }
   }

   public BufferedImage getBufferedImage() {
      return this.bufferedImage;
   }

   public void setBufferedImage(BufferedImage var1) {
      this.bufferedImage = var1;
   }

   public DynamicTexture getDynamicTexture() {
      return this.dynamicTexture;
   }

   public ResourceLocation getResource() {
      return this.resource;
   }

   public void setResource(ResourceLocation var1) {
      this.resource = var1;
   }

   public boolean isUsePlayerSkin() {
      return this.usePlayerSkin;
   }
}
