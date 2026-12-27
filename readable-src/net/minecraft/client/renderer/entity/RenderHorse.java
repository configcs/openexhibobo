package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelHorse;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.ResourceLocation;

public class RenderHorse extends RenderLiving {
   public static final Map X = Maps.newHashMap();
   public static final ResourceLocation whiteHorseTextures = new ResourceLocation("textures/entity/horse/horse_white.png");
   public static final ResourceLocation x = new ResourceLocation("textures/entity/horse/mule.png");
   public static final ResourceLocation n = new ResourceLocation("textures/entity/horse/donkey.png");
   public static final ResourceLocation zombieHorseTextures = new ResourceLocation("textures/entity/horse/horse_zombie.png");
   public static final ResourceLocation skeletonHorseTextures = new ResourceLocation("textures/entity/horse/horse_skeleton.png");

   public RenderHorse(RenderManager var1, ModelHorse var2, float var3) {
      super(var1, var2, var3);
   }

   public void preRenderCallback(EntityHorse var1, float var2) {
      float var4 = 1.0F;
      int var5 = var1.getHorseType();
      if (var5 == 1) {
         var4 *= 0.87F;
      } else if (var5 == 2) {
         var4 *= 0.92F;
      }

      GlStateManager.scale(var4, var4, var4);
      super.preRenderCallback(var1, var2);
   }

   public ResourceLocation getEntityTexture(EntityHorse var1) {
      if (!var1.Vd()) {
         switch (var1.getHorseType()) {
            case 0:
            default:
               return whiteHorseTextures;
            case 1:
               return n;
            case 2:
               return x;
            case 3:
               return zombieHorseTextures;
            case 4:
               return skeletonHorseTextures;
         }
      } else {
         return this.V(var1);
      }
   }

   public ResourceLocation V(EntityHorse var1) {
      String var2 = var1.getHorseTexture();
      if (!var1.V0()) {
         return null;
      } else {
         ResourceLocation var3 = (ResourceLocation)X.get(var2);
         if (var3 == null) {
            var3 = new ResourceLocation(var2);
            Minecraft.getMinecraft().getTextureManager().loadTexture(var3, new LayeredTexture(var1.getVariantTexturePaths()));
            X.put(var2, var3);
         }

         return var3;
      }
   }

   public void preRenderCallback(EntityLivingBase var1, float var2) {
      this.preRenderCallback((EntityHorse)var1, var2);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityHorse)var1);
   }
}
