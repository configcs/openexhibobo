package client.minecraft;

import client.minecraft.optifine.CustomLoadingScreenManager;
import java.util.Properties;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class LoadingScreenBackground {
   public final ResourceLocation resource;
   public int scaleMode = 0;
   public int scale = 2;
   public final boolean center;
   public static final int SCALE_MODE_STRETCH = 2;
   public static final int SCALE_MODE_FIXED = 0;
   public static final int SCALE_MODE_FULL = 1;
   public static final int DEFAULT_SCALE = 2;
   public static final Integer[] intValArray = new Integer[]{2, null};

   public LoadingScreenBackground(ResourceLocation var1, int var2, int var3, boolean var4) {
      this.resource = var1;
      this.scaleMode = var2;
      this.scale = var3;
      this.center = var4;
   }

   public static LoadingScreenBackground computeLoadingScreenBackground(String var0, int var1, Properties var2) {
      ResourceLocation var3 = new ResourceLocation(var0);
      int var4 = parseScaleMode(getProperty("scaleMode", var1, var2));
      int var5 = var4 == 0 ? 2 : 1;
      int var6 = parseScale(getProperty("scale", var1, var2), var5);
      boolean var7 = Config.parseBoolean(getProperty("center", var1, var2), false);
      LoadingScreenBackground var8 = new LoadingScreenBackground(var3, var4, var6, var7);
      return var8;
   }

   public static String getProperty(String var0, int var1, Properties var2) {
      if (var2 == null) {
         return null;
      } else {
         String var3 = var2.getProperty("dim" + var1 + "." + var0);
         if (var3 != null) {
            return var3;
         } else {
            var3 = var2.getProperty(var0);
            return var3;
         }
      }
   }

   public static int parseScaleMode(String var0) {
      if (var0 == null) {
         return 0;
      } else {
         var0 = var0.toLowerCase().trim();
         if (var0.equals("fixed")) {
            return 0;
         } else if (var0.equals("full")) {
            return 1;
         } else if (var0.equals("stretch")) {
            return 2;
         } else {
            CustomLoadingScreenManager.logWarning("Invalid scale mode: " + var0);
            return 0;
         }
      }
   }

   public static int parseScale(String var0, int var1) {
      if (var0 == null) {
         return var1;
      } else {
         var0 = var0.trim();
         int var2 = Config.parseInt(var0, -1);
         if (var2 < 1) {
            CustomLoadingScreenManager.logWarning("Invalid scale: " + var0);
            return var1;
         } else {
            return var2;
         }
      }
   }

   public void renderBackground(int var1, int var2) {
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      Tessellator var4 = Tessellator.getInstance();
      WorldRenderer var5 = var4.getWorldRenderer();
      Config.getTextureManager().bindTexture(this.resource);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      double var6 = (double)(16 * this.scale);
      double var8 = (double)var1 / var6;
      double var10 = (double)var2 / var6;
      double var12 = (double)0.0F;
      double var14 = (double)0.0F;
      if (this.center) {
         var12 = (var6 - (double)var1) / (var6 * (double)2.0F);
         var14 = (var6 - (double)var2) / (var6 * (double)2.0F);
      }

      switch (this.scaleMode) {
         case 1:
            var6 = (double)Math.max(var1, var2);
            var8 = (double)(this.scale * var1) / var6;
            var10 = (double)(this.scale * var2) / var6;
            if (!this.center) {
               break;
            }

            var12 = (double)this.scale * (var6 - (double)var1) / (var6 * (double)2.0F);
            var14 = (double)this.scale * (var6 - (double)var2) / (var6 * (double)2.0F);
         case 2:
            var8 = (double)this.scale;
            var10 = (double)this.scale;
            var12 = (double)0.0F;
            var14 = (double)0.0F;
      }

      var5.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      var5.pos((double)0.0F, (double)var2, (double)0.0F).tex(var12, var14 + var10).color(255, 255, 255, 255).w();
      var5.pos((double)var1, (double)var2, (double)0.0F).tex(var12 + var8, var14 + var10).color(255, 255, 255, 255).w();
      var5.pos((double)var1, (double)0.0F, (double)0.0F).tex(var12 + var8, var14).color(255, 255, 255, 255).w();
      var5.pos((double)0.0F, (double)0.0F, (double)0.0F).tex(var12, var14).color(255, 255, 255, 255).w();
      var4.draw();
   }
}
