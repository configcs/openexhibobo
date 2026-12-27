package client.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.opengl.GL11;

public class GlyphFontRenderer {
   public int textureWidth = 1024;
   public int textureHeight = 1024;
   public int textureId;
   public GlyphMetrics[] glyphMetricsArray = new GlyphMetrics[2048];
   public final Font font;
   public boolean antiAlias;
   public int maxGlyphHeight = -1;
   public int spacing = 8;

   public GlyphFontRenderer(Font var1, boolean var2, int var3, boolean var4, int var5) {
      this.font = var1;
      this.antiAlias = var2;
      this.spacing = var3;
      if (var3 == 0) {
         this.spacing = 8;
      }

      this.buildAtlas(var2, var4, var5);
   }

   public void buildAtlas(boolean var1, boolean var2, int var3) {
      if (this.font.getSize() <= 15) {
         this.textureWidth = 256;
         this.textureHeight = 256;
      }

      if (this.font.getSize() <= 43) {
         this.textureWidth = 512;
         this.textureHeight = 512;
      } else if (this.font.getSize() <= 91) {
         this.textureWidth = 1024;
         this.textureHeight = 1024;
      } else {
         this.textureWidth = 2048;
         this.textureHeight = 2048;
      }

      if (var2) {
         this.glyphMetricsArray = new GlyphMetrics['\uffff'];
         this.textureWidth = 8192;
         this.textureHeight = 8192;
      }

      BufferedImage var5 = new BufferedImage(this.textureWidth, this.textureHeight, 2);
      Graphics2D var6 = (Graphics2D)var5.getGraphics();
      var6.setFont(this.font);
      var6.setColor(new Color(255, 255, 255, 0));
      var6.fillRect(0, 0, this.textureWidth, this.textureHeight);
      var6.setColor(Color.white);
      int var7 = 0;
      int var8 = 0;
      int var9 = 0;

      for(int var10 = 0; var10 < this.glyphMetricsArray.length; ++var10) {
         char var11 = (char)var10;
         BufferedImage var12 = this.computeBufferedImage(var11, var1, var3);
         GlyphMetrics var13 = new GlyphMetrics();
         var13.width = var12.getWidth();
         var13.height = var12.getHeight();
         if (var8 + var13.width >= this.textureWidth) {
            var8 = 0;
            var9 += var7;
            var7 = 0;
         }

         var13.atlasX = var8;
         var13.atlasY = var9;
         if (var13.height > this.maxGlyphHeight) {
            this.maxGlyphHeight = var13.height;
         }

         if (var13.height > var7) {
            var7 = var13.height;
         }

         this.glyphMetricsArray[var10] = var13;
         var6.drawImage(var12, var8, var9, (ImageObserver)null);
         var8 += var13.width;
      }

      try {
         this.textureId = TextureUtil.uploadTextureImageAllocate(TextureUtil.glGenTextures(), var5, false, false);
      } catch (NullPointerException var14) {
         var14.printStackTrace();
      }

   }

   public BufferedImage computeBufferedImage(char var1, boolean var2, int var3) {
      BufferedImage var5 = new BufferedImage(1, 1, 2);
      Graphics2D var6 = (Graphics2D)var5.getGraphics();
      if (var2) {
         var6.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      } else {
         var6.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
      }

      var6.setFont(this.font);
      FontMetrics var7 = var6.getFontMetrics();
      int var8 = var7.charWidth(var1) + 7;
      if (var8 <= 0) {
         var8 = 7;
      }

      int var9 = var7.getHeight() + 1 + var3;
      if (var9 <= 0) {
         var9 = this.font.getSize();
      }

      BufferedImage var10 = new BufferedImage(var8, var9, 2);
      Graphics2D var11 = (Graphics2D)var10.getGraphics();
      if (var2) {
         var11.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      } else {
         var11.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
      }

      var11.setFont(this.font);
      var11.setColor(Color.WHITE);
      boolean var12 = true;
      boolean var13 = true;
      var11.drawString(String.valueOf(var1), 3, 1 + var7.getAscent());
      return var10;
   }

   public void drawGlyph(char var1, float var2, float var3) throws ArrayIndexOutOfBoundsException {
      try {
         this.drawGlyphQuad(var2, var3, (float)this.glyphMetricsArray[var1].width, (float)this.glyphMetricsArray[var1].height, (float)this.glyphMetricsArray[var1].atlasX, (float)this.glyphMetricsArray[var1].atlasY, (float)this.glyphMetricsArray[var1].width, (float)this.glyphMetricsArray[var1].height);
      } catch (Exception var5) {
         var5.printStackTrace();
      }

   }

   public void drawGlyphQuad(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float var9 = var5 / (float)this.textureWidth;
      float var10 = var6 / (float)this.textureHeight;
      float var11 = var7 / (float)this.textureWidth;
      float var12 = var8 / (float)this.textureHeight;
      GL11.glBegin(4);
      GL11.glTexCoord2f(var9 + var11, var10);
      GL11.glVertex2d((double)(var1 + var3), (double)var2);
      GL11.glTexCoord2f(var9, var10);
      GL11.glVertex2d((double)var1, (double)var2);
      GL11.glTexCoord2f(var9, var10 + var12);
      GL11.glVertex2d((double)var1, (double)(var2 + var4));
      GL11.glTexCoord2f(var9, var10 + var12);
      GL11.glVertex2d((double)var1, (double)(var2 + var4));
      GL11.glTexCoord2f(var9 + var11, var10 + var12);
      GL11.glVertex2d((double)(var1 + var3), (double)(var2 + var4));
      GL11.glTexCoord2f(var9 + var11, var10);
      GL11.glVertex2d((double)(var1 + var3), (double)var2);
      GL11.glEnd();
   }

   public void drawString(String var1, double var2, double var4, int var6, boolean var7) {
      var2 -= (double)3.0F;
      --var4;
      GL11.glPushMatrix();
      GlStateManager.bindTexture(this.textureId);
      setColor(var6);
      int var9 = var1.length();

      for(int var10 = 0; var10 < var9; ++var10) {
         char var11 = var1.charAt(var10);
         if (var11 < this.glyphMetricsArray.length && var11 >= 0) {
            this.drawGlyph(var11, (float)var2, (float)var4);
            var2 += (double)(this.glyphMetricsArray[var11].width - this.spacing);
         }
      }

      GL11.glPopMatrix();
   }

   public void setColor(Color var1) {
      float var2 = (float)var1.getRed() / 255.0F;
      float var3 = (float)var1.getGreen() / 255.0F;
      float var4 = (float)var1.getBlue() / 255.0F;
      float var5 = (float)var1.getAlpha() / 255.0F;
      GL11.glColor4f(var2, var3, var4, var5);
   }

   public int getStringHeight(String var1) {
      int var3 = 1;

      for(char var7 : var1.toCharArray()) {
         if (var7 == '\n') {
            ++var3;
         }
      }

      return this.maxGlyphHeight * var3;
   }

   public int getFontHeight() {
      return this.maxGlyphHeight;
   }

   public int getStringWidth(String var1) {
      int var3 = 0;

      for(char var7 : var1.toCharArray()) {
         if (var7 < this.glyphMetricsArray.length && var7 >= 0) {
            var3 += this.glyphMetricsArray[var7].width - this.spacing;
         }
      }

      return var3;
   }

   public Font getFont() {
      return this.font;
   }

   public static void setColor(int var0) {
      float var1 = (float)(var0 >> 24 & 255) / 255.0F;
      float var2 = (float)(var0 >> 16 & 255) / 255.0F;
      float var3 = (float)(var0 >> 8 & 255) / 255.0F;
      float var4 = (float)(var0 & 255) / 255.0F;
      GL11.glColor4f(var2, var3, var4, var1);
   }
}
