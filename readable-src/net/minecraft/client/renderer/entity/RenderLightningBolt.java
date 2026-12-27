package net.minecraft.client.renderer.entity;

import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.ResourceLocation;

public class RenderLightningBolt extends Render {
   public RenderLightningBolt(RenderManager var1) {
      super(var1);
   }

   public void doRender(EntityLightningBolt var1, double var2, double var4, double var6, float var8, float var9) {
      Tessellator var11 = Tessellator.getInstance();
      WorldRenderer var12 = var11.getWorldRenderer();
      GlStateManager.disableTexture2D();
      GlStateManager.disableLighting();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 1);
      double[] var13 = new double[8];
      double[] var14 = new double[8];
      double var15 = (double)0.0F;
      double var17 = (double)0.0F;
      Random var19 = new Random(var1.boltVertex);

      for(int var20 = 7; var20 >= 0; --var20) {
         var13[var20] = var15;
         var14[var20] = var17;
         var15 += (double)(var19.nextInt(11) - 5);
         var17 += (double)(var19.nextInt(11) - 5);
      }

      for(int var51 = 0; var51 < 4; ++var51) {
         Random var21 = new Random(var1.boltVertex);

         for(int var22 = 0; var22 < 3; ++var22) {
            int var23 = 7;
            int var24 = 0;
            if (var22 > 0) {
               var23 = 7 - var22;
            }

            if (var22 > 0) {
               var24 = var23 - 2;
            }

            double var25 = var13[var23] - var15;
            double var27 = var14[var23] - var17;

            for(int var29 = var23; var29 >= var24; --var29) {
               double var30 = var25;
               double var32 = var27;
               if (var22 == 0) {
                  var25 += (double)(var21.nextInt(11) - 5);
                  var27 += (double)(var21.nextInt(11) - 5);
               } else {
                  var25 += (double)(var21.nextInt(31) - 15);
                  var27 += (double)(var21.nextInt(31) - 15);
               }

               var12.begin(5, DefaultVertexFormats.POSITION_COLOR);
               float var34 = 0.5F;
               float var35 = 0.45F;
               float var36 = 0.45F;
               float var37 = 0.5F;
               double var38 = 0.1 + (double)var51 * 0.2;
               if (var22 == 0) {
                  var38 *= (double)var29 * 0.1 + (double)1.0F;
               }

               double var40 = 0.1 + (double)var51 * 0.2;
               if (var22 == 0) {
                  var40 *= (double)(var29 - 1) * 0.1 + (double)1.0F;
               }

               for(int var42 = 0; var42 < 5; ++var42) {
                  double var43 = var2 + (double)0.5F - var38;
                  double var45 = var6 + (double)0.5F - var38;
                  if (var42 == 1 || var42 == 2) {
                     var43 += var38 * (double)2.0F;
                  }

                  if (var42 == 2 || var42 == 3) {
                     var45 += var38 * (double)2.0F;
                  }

                  double var47 = var2 + (double)0.5F - var40;
                  double var49 = var6 + (double)0.5F - var40;
                  if (var42 == 1 || var42 == 2) {
                     var47 += var40 * (double)2.0F;
                  }

                  if (var42 == 2 || var42 == 3) {
                     var49 += var40 * (double)2.0F;
                  }

                  var12.pos(var47 + var25, var4 + (double)(var29 * 16), var49 + var27).color(0.45F, 0.45F, 0.5F, 0.3F).w();
                  var12.pos(var43 + var30, var4 + (double)((var29 + 1) * 16), var45 + var32).color(0.45F, 0.45F, 0.5F, 0.3F).w();
               }

               var11.draw();
            }
         }
      }

      GlStateManager.disableBlend();
      GlStateManager.enableLighting();
      GlStateManager.enableTexture2D();
   }

   public ResourceLocation getEntityTexture(EntityLightningBolt var1) {
      return null;
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityLightningBolt)var1);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityLightningBolt)var1, var2, var4, var6, var8, var9);
   }
}
