package net.minecraft.client.renderer.tileentity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBanner;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.LayeredColorMaskTexture;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityBanner$EnumBannerPattern;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class TileEntityBannerRenderer extends TileEntitySpecialRenderer {
   public static final Map DESIGNS = Maps.newHashMap();
   public static final ResourceLocation BANNERTEXTURES = new ResourceLocation("textures/entity/banner_base.png");
   public ModelBanner bannerModel = new ModelBanner();
   public static final long b = 60000L;

   public void renderTileEntityAt(TileEntityBanner var1, double var2, double var4, double var6, float var8, int var9) {
      boolean var11 = var1.getWorld() != null;
      boolean var12 = !var11 || var1.getBlockType() == Blocks.standing_banner;
      int var13 = var11 ? var1.getBlockMetadata() : 0;
      long var14 = var11 ? var1.getWorld().j() : 0L;
      GlStateManager.pushMatrix();
      float var16 = 0.6666667F;
      if (var12) {
         GlStateManager.translate((float)var2 + 0.5F, (float)var4 + 0.75F * var16, (float)var6 + 0.5F);
         float var17 = (float)(var13 * 360) / 16.0F;
         GlStateManager.rotate(-var17, 0.0F, 1.0F, 0.0F);
         this.bannerModel.bannerStand.showModel = true;
      } else {
         float var20 = 0.0F;
         if (var13 == 2) {
            var20 = 180.0F;
         }

         if (var13 == 4) {
            var20 = 90.0F;
         }

         if (var13 == 5) {
            var20 = -90.0F;
         }

         GlStateManager.translate((float)var2 + 0.5F, (float)var4 - 0.25F * var16, (float)var6 + 0.5F);
         GlStateManager.rotate(-var20, 0.0F, 1.0F, 0.0F);
         GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
         this.bannerModel.bannerStand.showModel = false;
      }

      BlockPos var21 = var1.getPos();
      float var18 = (float)(var21.getX() * 7 + var21.getY() * 9 + var21.getZ() * 13) + (float)var14 + var8;
      this.bannerModel.bannerSlate.rotateAngleX = (-0.0125F + 0.01F * MathHelper.cos(var18 * (float)Math.PI * 0.02F)) * (float)Math.PI;
      GlStateManager.enableRescaleNormal();
      ResourceLocation var19 = this.M(var1);
      if (var19 != null) {
         this.bindTexture(var19);
         GlStateManager.pushMatrix();
         GlStateManager.scale(var16, -var16, -var16);
         this.bannerModel.renderBanner();
         GlStateManager.popMatrix();
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.popMatrix();
   }

   public ResourceLocation M(TileEntityBanner var1) {
      String var3 = var1.getPatternResourceLocation();
      if (var3.isEmpty()) {
         return null;
      } else {
         TileEntityBannerRenderer$TimedBannerTexture var4 = (TileEntityBannerRenderer$TimedBannerTexture)DESIGNS.get(var3);
         if (var4 == null) {
            if (DESIGNS.size() >= 256) {
               long var5 = System.currentTimeMillis();
               Iterator var7 = DESIGNS.keySet().iterator();

               while(var7.hasNext()) {
                  String var8 = (String)var7.next();
                  TileEntityBannerRenderer$TimedBannerTexture var9 = (TileEntityBannerRenderer$TimedBannerTexture)DESIGNS.get(var8);
                  if (var5 - var9.systemTime > b) {
                     Minecraft.getMinecraft().getTextureManager().deleteTexture(var9.bannerTexture);
                     var7.remove();
                  }
               }

               if (DESIGNS.size() >= 256) {
                  return null;
               }
            }

            List var10 = var1.getPatternList();
            List var6 = var1.getColorList();
            ArrayList var11 = Lists.newArrayList();

            for(TileEntityBanner$EnumBannerPattern var13 : client.util.DecompilerRuntime.<TileEntityBanner$EnumBannerPattern>asIterable(var10)) {
               var11.add("textures/entity/banner/" + var13.w() + ".png");
            }

            var4 = new TileEntityBannerRenderer$TimedBannerTexture();
            var4.bannerTexture = new ResourceLocation(var3);
            Minecraft.getMinecraft().getTextureManager().loadTexture(var4.bannerTexture, new LayeredColorMaskTexture(BANNERTEXTURES, var11, var6));
            DESIGNS.put(var3, var4);
         }

         var4.systemTime = System.currentTimeMillis();
         return var4.bannerTexture;
      }
   }

   public void renderTileEntityAt(TileEntity var1, double var2, double var4, double var6, float var8, int var9) {
      this.renderTileEntityAt((TileEntityBanner)var1, var2, var4, var6, var8, var9);
   }
}
