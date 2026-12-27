package client.util;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public final class Render2D implements Render2DBackend {
   public final Tessellator tessellator = Tessellator.getInstance();
   public final WorldRenderer worldRenderer;
   public boolean drawing;
   public int boundTextureId;
   public float red;
   public float green;
   public float blue;
   public float alpha;

   public Render2D() {
      this.worldRenderer = this.tessellator.getWorldRenderer();
      this.boundTextureId = -1;
      this.red = 1.0F;
      this.green = 1.0F;
      this.blue = 1.0F;
      this.alpha = 1.0F;
   }

   public void flushBatch() {
      if (this.drawing) {
         this.tessellator.draw();
         this.drawing = false;
      }

   }

   public void bindTexture(int var1, boolean var2) {
      this.flushBatch();
      if (this.boundTextureId != var1) {
         GlStateManager.bindTexture(var1);
         this.boundTextureId = var1;
      }

      TTFFontRenderer.setTextureFilter(var2);
   }

   public void setColor(float var1, float var2, float var3, float var4) {
      this.red = var1;
      this.green = var2;
      this.blue = var3;
      this.alpha = var4;
   }

   public void drawTexturedRect(double var1, double var3, float var5, float var6, float var7, float var8, float var9, float var10) {
      if (!this.drawing) {
         this.worldRenderer.begin(4, DefaultVertexFormats.POSITION_TEX_COLOR);
         this.drawing = true;
      }

      float var12 = var7 / var9;
      float var13 = var8 / var10;
      float var14 = (var7 + var5) / var9;
      float var15 = (var8 + var6) / var10;
      float var16 = (float)var1;
      float var17 = (float)var3;
      float var18 = var16 + var5;
      float var19 = var17 + var6;
      this.worldRenderer.pos((double)var18, (double)var17, (double)0.0F).tex((double)var14, (double)var13).color(this.red, this.green, this.blue, this.alpha).w();
      this.worldRenderer.pos((double)var16, (double)var17, (double)0.0F).tex((double)var12, (double)var13).color(this.red, this.green, this.blue, this.alpha).w();
      this.worldRenderer.pos((double)var16, (double)var19, (double)0.0F).tex((double)var12, (double)var15).color(this.red, this.green, this.blue, this.alpha).w();
      this.worldRenderer.pos((double)var16, (double)var19, (double)0.0F).tex((double)var12, (double)var15).color(this.red, this.green, this.blue, this.alpha).w();
      this.worldRenderer.pos((double)var18, (double)var19, (double)0.0F).tex((double)var14, (double)var15).color(this.red, this.green, this.blue, this.alpha).w();
      this.worldRenderer.pos((double)var18, (double)var17, (double)0.0F).tex((double)var14, (double)var13).color(this.red, this.green, this.blue, this.alpha).w();
   }

   public void drawLine(double var1, double var3, double var5, double var7) {
      this.flushBatch();
      GlStateManager.disableTexture2D();
      GlStateManager.color(this.red, this.green, this.blue, this.alpha);
      GL11.glLineWidth(1.0F);
      GL11.glBegin(1);
      GL11.glVertex2d(var1, var3);
      GL11.glVertex2d(var5, var7);
      GL11.glEnd();
      GlStateManager.enableTexture2D();
      if (this.boundTextureId >= 0) {
         GlStateManager.bindTexture(this.boundTextureId);
      }

   }

   public void flush() {
      this.flushBatch();
   }
}
