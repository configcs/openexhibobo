package client.util;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public class TexturedQuadRenderer {
   public ModelRenderer modelRenderer = null;
   public int textureOffsetX = 0;
   public int textureOffsetY = 0;
   public float offsetX = 0.0F;
   public float offsetY = 0.0F;
   public float offsetZ = 0.0F;
   public int width = 0;
   public int height = 0;
   public int depth = 0;
   public float growth = 0.0F;
   public float minU = 0.0F;
   public float minV = 0.0F;
   public float maxU = 0.0F;
   public float maxV = 0.0F;

   public TexturedQuadRenderer(ModelRenderer var1, int var2, int var3, float var4, float var5, float var6, int var7, int var8, int var9, float var10) {
      this.modelRenderer = var1;
      this.textureOffsetX = var2;
      this.textureOffsetY = var3;
      this.offsetX = var4;
      this.offsetY = var5;
      this.offsetZ = var6;
      this.width = var7;
      this.height = var8;
      this.depth = var9;
      this.growth = var10;
      this.minU = (float)var2 / var1.e;
      this.minV = (float)var3 / var1.F;
      this.maxU = (float)(var2 + var7) / var1.e;
      this.maxV = (float)(var3 + var8) / var1.F;
   }

   public void render(Tessellator var1, float var2) {
      GlStateManager.translate(this.offsetX * var2, this.offsetY * var2, this.offsetZ * var2);
      float var3 = this.minU;
      float var4 = this.maxU;
      float var5 = this.minV;
      float var6 = this.maxV;
      if (this.modelRenderer.mirror) {
         var3 = this.maxU;
         var4 = this.minU;
      }

      if (this.modelRenderer.t) {
         var5 = this.maxV;
         var6 = this.minV;
      }

      drawTexturedBox(var1, var3, var5, var4, var6, this.width, this.height, var2 * (float)this.depth, this.modelRenderer.e, this.modelRenderer.F);
      GlStateManager.translate(-this.offsetX * var2, -this.offsetY * var2, -this.offsetZ * var2);
   }

   public static void drawTexturedBox(Tessellator var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7, float var8, float var9) {
      if (var7 < 6.25E-4F) {
         var7 = 6.25E-4F;
      }

      float var11 = var3 - var1;
      float var12 = var4 - var2;
      double var13 = (double)(net.minecraft.util.MathHelper.abs(var11) * (var8 / 16.0F));
      double var15 = (double)(net.minecraft.util.MathHelper.abs(var12) * (var9 / 16.0F));
      WorldRenderer var17 = var0.getWorldRenderer();
      GL11.glNormal3f(0.0F, 0.0F, -1.0F);
      var17.begin(7, DefaultVertexFormats.POSITION_TEX);
      var17.pos((double)0.0F, var15, (double)0.0F).tex((double)var1, (double)var4).w();
      var17.pos(var13, var15, (double)0.0F).tex((double)var3, (double)var4).w();
      var17.pos(var13, (double)0.0F, (double)0.0F).tex((double)var3, (double)var2).w();
      var17.pos((double)0.0F, (double)0.0F, (double)0.0F).tex((double)var1, (double)var2).w();
      var0.draw();
      GL11.glNormal3f(0.0F, 0.0F, 1.0F);
      var17.begin(7, DefaultVertexFormats.POSITION_TEX);
      var17.pos((double)0.0F, (double)0.0F, (double)var7).tex((double)var1, (double)var2).w();
      var17.pos(var13, (double)0.0F, (double)var7).tex((double)var3, (double)var2).w();
      var17.pos(var13, var15, (double)var7).tex((double)var3, (double)var4).w();
      var17.pos((double)0.0F, var15, (double)var7).tex((double)var1, (double)var4).w();
      var0.draw();
      float var18 = 0.5F * var11 / (float)var5;
      float var19 = 0.5F * var12 / (float)var6;
      GL11.glNormal3f(-1.0F, 0.0F, 0.0F);
      var17.begin(7, DefaultVertexFormats.POSITION_TEX);

      for(int var20 = 0; var20 < var5; ++var20) {
         float var21 = (float)var20 / (float)var5;
         float var22 = var1 + var11 * var21 + var18;
         var17.pos((double)var21 * var13, var15, (double)var7).tex((double)var22, (double)var4).w();
         var17.pos((double)var21 * var13, var15, (double)0.0F).tex((double)var22, (double)var4).w();
         var17.pos((double)var21 * var13, (double)0.0F, (double)0.0F).tex((double)var22, (double)var2).w();
         var17.pos((double)var21 * var13, (double)0.0F, (double)var7).tex((double)var22, (double)var2).w();
      }

      var0.draw();
      GL11.glNormal3f(1.0F, 0.0F, 0.0F);
      var17.begin(7, DefaultVertexFormats.POSITION_TEX);

      for(int var24 = 0; var24 < var5; ++var24) {
         float var27 = (float)var24 / (float)var5;
         float var30 = var1 + var11 * var27 + var18;
         float var23 = var27 + 1.0F / (float)var5;
         var17.pos((double)var23 * var13, (double)0.0F, (double)var7).tex((double)var30, (double)var2).w();
         var17.pos((double)var23 * var13, (double)0.0F, (double)0.0F).tex((double)var30, (double)var2).w();
         var17.pos((double)var23 * var13, var15, (double)0.0F).tex((double)var30, (double)var4).w();
         var17.pos((double)var23 * var13, var15, (double)var7).tex((double)var30, (double)var4).w();
      }

      var0.draw();
      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      var17.begin(7, DefaultVertexFormats.POSITION_TEX);

      for(int var25 = 0; var25 < var6; ++var25) {
         float var28 = (float)var25 / (float)var6;
         float var31 = var2 + var12 * var28 + var19;
         float var33 = var28 + 1.0F / (float)var6;
         var17.pos((double)0.0F, (double)var33 * var15, (double)var7).tex((double)var1, (double)var31).w();
         var17.pos(var13, (double)var33 * var15, (double)var7).tex((double)var3, (double)var31).w();
         var17.pos(var13, (double)var33 * var15, (double)0.0F).tex((double)var3, (double)var31).w();
         var17.pos((double)0.0F, (double)var33 * var15, (double)0.0F).tex((double)var1, (double)var31).w();
      }

      var0.draw();
      GL11.glNormal3f(0.0F, -1.0F, 0.0F);
      var17.begin(7, DefaultVertexFormats.POSITION_TEX);

      for(int var26 = 0; var26 < var6; ++var26) {
         float var29 = (float)var26 / (float)var6;
         float var32 = var2 + var12 * var29 + var19;
         var17.pos(var13, (double)var29 * var15, (double)var7).tex((double)var3, (double)var32).w();
         var17.pos((double)0.0F, (double)var29 * var15, (double)var7).tex((double)var1, (double)var32).w();
         var17.pos((double)0.0F, (double)var29 * var15, (double)0.0F).tex((double)var1, (double)var32).w();
         var17.pos(var13, (double)var29 * var15, (double)0.0F).tex((double)var3, (double)var32).w();
      }

      var0.draw();
   }
}
