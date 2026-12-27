package client.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.lwjgl.opengl.GL11;

public class TTFFontRenderer implements IFontRenderer {
   public static int[] valueArray = null;
   public static final String FORMAT_CODES = "0123456789abcdefklmnor";
   public static final float GLYPH_PADDING = 8.2F;
   public final Font font;
   public TTFFontRenderer tTFFontRenderer;
   public final FontGlyphPage fontGlyphPage = new FontGlyphPage(0);
   public final FontGlyphPage fontGlyphPage_2 = new FontGlyphPage(2);
   public int maxGlyphHeight;
   public final List wrappedLines = new ArrayList();

   public static float getGlyphPadding() {
      return 8.2F;
   }

   public TTFFontRenderer(Font var1) {
      initColorPalette();
      this.font = var1;
      this.processFontGlyphPage(this.fontGlyphPage);
      this.processFontGlyphPage(this.fontGlyphPage_2);
   }

   public Font getFont() {
      return this.font;
   }

   public TTFFontRenderer getTTFFontRenderer() {
      return this.tTFFontRenderer;
   }

   public void setTTFFontRenderer(TTFFontRenderer var1) {
      this.tTFFontRenderer = var1;
   }

   public void processFontGlyphPage(FontGlyphPage var1) {
      BufferedImage var2 = new BufferedImage(1, 1, 2);
      Graphics2D var3 = (Graphics2D)var2.getGraphics();
      Font var4 = var1.fontStyle == 0 ? this.font : this.font.deriveFont(var1.fontStyle);
      var3.setFont(var4);
      this.generateGlyphPage(var1, var4, var3);
   }

   public void drawStringAt(String var1, double var2, float var4, int var5) {
      this.renderString(var1, var2, (double)var4, var5, false, 8.2F, true);
   }

   public void drawStringAtWithShadow(String var1, double var2, float var4, int var5) {
      this.renderString(var1, var2 + (double)0.5F, (double)(var4 + 0.5F), var5, true, 8.2F, true);
      this.renderString(var1, var2, (double)var4, var5, false, 8.2F, true);
   }

   public int drawCenteredString(String var1, float var2, float var3, int var4) {
      return this.drawString(var1, var2 - this.getStringWidth(var1) / 2.0F, var3, var4);
   }

   public void drawCenteredString(String var1, float var2, float var3, Color var4) {
      this.drawCenteredString(var1, var2, var3, var4.getRGB());
   }

   public void drawCenteredStringWithShadow(String var1, float var2, float var3, int var4) {
      this.drawStringWithShadow(var1, var2 - this.getStringWidth(var1) / 2.0F, var3, var4);
   }

   public int drawStringWithShadow(String var1, float var2, float var3, int var4) {
      this.renderString(var1, (double)(var2 + 0.5F), (double)(var3 + 0.5F), var4, true, 8.2F, false);
      return (int)this.renderString(var1, (double)var2, (double)var3, var4, false, 8.2F, false);
   }

   public void drawCenteredStringWithShadow(String var1, float var2, float var3, Color var4) {
      this.drawStringWithShadow(var1, var2, var3, var4.getRGB());
   }

   public int drawString(String var1, float var2, float var3, int var4, boolean var5) {
      return var5 ? this.drawStringWithShadow(var1, var2, var3, var4) : (int)this.renderString(var1, (double)var2, (double)var3, var4, false, 8.2F, false);
   }

   public int drawString(String var1, float var2, float var3, int var4) {
      return this.drawString(var1, var2, var3, var4, false);
   }

   public void drawString(String var1, float var2, float var3, Color var4) {
      this.drawString(var1, var2, var3, var4.getRGB(), false);
   }

   public float renderString(String var1, double var2, double var4, int var6, boolean var7, float var8, boolean var9) {
      if (var1 == null) {
         return 0.0F;
      } else {
         var1 = FontLoader.transformText(var1);
         if (var7) {
            var6 = (var6 & 16579836) >> 2 | var6 & -16777216;
         }

         GlStateManager.pushMatrix();
         GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         resetColor();
         setGlColor(var6, (float)(var6 >> 24 & 255) / 255.0F);
         GlStateManager.enableTexture2D();
         float var10 = this.renderStringInternal(var1, var2, var4, var8, var6, var7, var9, new GlFontDrawer(this));
         GL11.glHint(3155, 4352);
         GlStateManager.popMatrix();
         resetColor();
         GlStateManager.bindTexture(0);
         return var10;
      }
   }

   public float renderString(String var1, float var2, float var3, float var4, int var5, boolean var6, boolean var7, Render2DBackend var8) {
      if (var1 == null) {
         return var2;
      } else {
         var1 = FontLoader.transformText(var1);
         float var9 = (float)(var5 >> 24 & 255) / 255.0F;
         var8.setColor((float)(var5 >> 16 & 255) / 255.0F, (float)(var5 >> 8 & 255) / 255.0F, (float)(var5 & 255) / 255.0F, var9);
         return this.renderStringInternal(var1, (double)var2, (double)var3, var4, var5, var6, var7, var8);
      }
   }

   public float renderStringInternal(String var1, double var2, double var4, float var6, int var7, boolean var8, boolean var9, Render2DBackend var10) {
      var2 = (var2 - (double)1.0F) * (double)2.0F;
      var4 = (var4 - (double)3.0F) * (double)2.0F;
      FontGlyphPage var12 = this.fontGlyphPage;
      float var13 = (float)(var7 >> 24 & 255) / 255.0F;
      boolean var14 = false;
      boolean var15 = false;
      boolean var16 = false;
      boolean var17 = false;
      var10.bindTexture(this.fontGlyphPage.dynamicTexture.getGlTextureId(), var9);

      for(int var18 = 0; var18 < var1.length(); ++var18) {
         char var19 = var1.charAt(var18);
         if (var19 == 167) {
            int var20 = 21;

            try {
               var20 = "0123456789abcdefklmnor".indexOf(var1.charAt(var18 + 1));
            } catch (Exception var22) {
            }

            if (var20 < 16) {
               var14 = false;
               var15 = false;
               var17 = false;
               var16 = false;
               var10.bindTexture(this.fontGlyphPage.dynamicTexture.getGlTextureId(), var9);
               var12 = this.fontGlyphPage;
               if (var20 < 0) {
                  var20 = 15;
               }

               if (var8) {
                  var20 += 16;
               }

               setPaletteColor(var10, valueArray[var20], var13);
            } else {
               switch (var20) {
                  case 17:
                     if (this.hasBoldFont()) {
                        var14 = true;
                        if (var15) {
                           var10.bindTexture(this.tTFFontRenderer.fontGlyphPage_2.dynamicTexture.getGlTextureId(), var9);
                           var12 = this.tTFFontRenderer.fontGlyphPage_2;
                        } else {
                           var10.bindTexture(this.tTFFontRenderer.fontGlyphPage.dynamicTexture.getGlTextureId(), var9);
                           var12 = this.tTFFontRenderer.fontGlyphPage;
                        }
                     }
                     break;
                  case 18:
                     var16 = true;
                     break;
                  case 19:
                     var17 = true;
                     break;
                  case 20:
                     var15 = true;
                     if (var14 && this.hasBoldFont()) {
                        var10.bindTexture(this.tTFFontRenderer.fontGlyphPage_2.dynamicTexture.getGlTextureId(), var9);
                        var12 = this.tTFFontRenderer.fontGlyphPage_2;
                        break;
                     }

                     var10.bindTexture(this.fontGlyphPage_2.dynamicTexture.getGlTextureId(), var9);
                     var12 = this.fontGlyphPage_2;
                     break;
                  default:
                     var14 = false;
                     var15 = false;
                     var17 = false;
                     var16 = false;
                     setArgbColor(var10, var7, var13);
                     var10.bindTexture(this.fontGlyphPage.dynamicTexture.getGlTextureId(), var9);
                     var12 = this.fontGlyphPage;
               }
            }

            ++var18;
         } else if (var19 < var12.glyphMetricsArray.length) {
            this.drawGlyph(var2, var4, var12, var16, var17, var19, var10);
            var2 += MathUtil.roundToHalf((double)(var12.glyphMetricsArray[var19].width - var6));
         }
      }

      return (float)(var2 / (double)2.0F);
   }

   public void drawGlyph(double var1, double var3, FontGlyphPage var5, boolean var6, boolean var7, char var8, Render2DBackend var9) {
      client.misc.GlyphMetrics var10 = var5.glyphMetricsArray[var8];
      var9.drawTexturedRect(var1, var3, var10.width, (float)var10.height, (float)var10.atlasX, (float)var10.atlasY, (float)var5.atlasWidth, (float)var5.atlasHeight);
      if (var6) {
         var9.drawLine(var1, var3 + (double)(var10.height / 2), var1 + (double)var10.width - (double)8.0F, var3 + (double)(var10.height / 2));
      }

      if (var7) {
         var9.drawLine(var1 + (double)2.5F, var3 + (double)var10.height - (double)1.0F, var1 + (double)var10.width - (double)6.0F, var3 + (double)var10.height - (double)1.0F);
      }

   }

   public static void setPaletteColor(Render2DBackend var0, int var1, float var2) {
      float var3 = (float)(var1 >> 16 & 255) / 255.0F;
      float var4 = (float)(var1 >> 8 & 255) / 255.0F;
      float var5 = (float)(var1 & 255) / 255.0F;
      var0.setColor(var3, var4, var5, var2);
   }

   public static void setArgbColor(Render2DBackend var0, int var1, float var2) {
      float var3 = (float)(var1 >> 16 & 255) / 255.0F;
      float var4 = (float)(var1 >> 8 & 255) / 255.0F;
      float var5 = (float)(var1 & 255) / 255.0F;
      var0.setColor(var3, var4, var5, var2);
   }

   static void setTextureFilter(boolean var0) {
      if (var0) {
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
      } else {
         GL11.glTexParameteri(3553, 10241, 9728);
         GL11.glTexParameteri(3553, 10240, 9728);
      }

   }

   public void drawTexturedQuad(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      float var10 = var5 / var7;
      float var11 = var6 / var8;
      float var12 = var3 / var7;
      float var13 = var4 / var8;
      GL11.glTexCoord2f(var10 + var12, var11);
      GL11.glVertex2d((double)(var1 + var3), (double)var2);
      GL11.glTexCoord2f(var10, var11);
      GL11.glVertex2d((double)var1, (double)var2);
      GL11.glTexCoord2f(var10, var11 + var13);
      GL11.glVertex2d((double)var1, (double)(var2 + var4));
      GL11.glTexCoord2f(var10, var11 + var13);
      GL11.glVertex2d((double)var1, (double)(var2 + var4));
      GL11.glTexCoord2f(var10 + var12, var11 + var13);
      GL11.glVertex2d((double)(var1 + var3), (double)(var2 + var4));
      GL11.glTexCoord2f(var10 + var12, var11);
      GL11.glVertex2d((double)(var1 + var3), (double)var2);
   }

   public float getCenteredY(float var1) {
      return var1 / 2.0F - (float)this.getFontHeight() / 2.0F;
   }

   public String trimStringToWidth(String var1, int var2) {
      return this.trimStringToWidth(var1, var2, false);
   }

   public String trimStringToWidth(String var1, int var2, boolean var3) {
      if (var1 == null) {
         return "";
      } else {
         StringBuilder var5 = new StringBuilder();
         float var6 = 0.0F;
         int var7 = var3 ? var1.length() - 1 : 0;
         int var8 = var3 ? -1 : 1;
         boolean var9 = false;
         boolean var10 = false;

         for(int var11 = var7; var11 >= 0 && var11 < var1.length() && var6 < (float)var2; var11 += var8) {
            char var12 = var1.charAt(var11);
            float var13 = this.getCharWidth(var12);
            if (var9) {
               var9 = false;
               if (var12 != 'l' && var12 != 'L') {
                  if (var12 == 'r' || var12 == 'R') {
                     var10 = false;
                  }
               } else {
                  var10 = true;
               }
            } else if (var13 < 0.0F) {
               var9 = true;
            } else {
               var6 += var13;
               if (var10) {
                  ++var6;
               }
            }

            if (var6 > (float)var2) {
               break;
            }

            if (var3) {
               var5.insert(0, var12);
            } else {
               var5.append(var12);
            }
         }

         return var5.toString();
      }
   }

   public float getCharWidth(char var1) {
      if (var1 == 167) {
         return -1.0F;
      } else if (var1 == ' ') {
         return 2.0F;
      } else {
         int var2 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000".indexOf(var1);
         if (var1 > 0 && var2 != -1) {
            return this.fontGlyphPage.glyphMetricsArray[var2].width / 2.0F - 4.0F;
         } else if (var1 < this.fontGlyphPage.glyphMetricsArray.length && this.fontGlyphPage.glyphMetricsArray[var1].width / 2.0F - 4.0F != 0.0F) {
            int var3 = (int)(this.fontGlyphPage.glyphMetricsArray[var1].width / 2.0F - 4.0F) >>> 4;
            int var4 = (int)(this.fontGlyphPage.glyphMetricsArray[var1].width / 2.0F - 4.0F) & 15;
            var3 &= 15;
            ++var4;
            return (float)((var4 - var3) / 2 + 1);
         } else {
            return 0.0F;
         }
      }
   }

   public int getFontHeight() {
      return (this.maxGlyphHeight - 8) / 2;
   }

   public float getStringWidth(String var1) {
      return (float)this.getStringWidthDouble(var1, 8.2F);
   }

   public double getStringWidthDouble(String var1, float var2) {
      if (var1 == null) {
         return (double)0.0F;
      } else {
         var1 = FontLoader.transformText(var1);
         float var4 = 0.0F;
         client.misc.GlyphMetrics[] var5 = this.fontGlyphPage.glyphMetricsArray;

         for(int var6 = 0; var6 < var1.length(); ++var6) {
            char var7 = var1.charAt(var6);
            if (var7 == 167) {
               int var8 = "0123456789abcdefklmnor".indexOf(var1.charAt(var6 + 1));
               switch (var8) {
                  case 17:
                     if (this.hasBoldFont()) {
                        var5 = this.tTFFontRenderer.fontGlyphPage.glyphMetricsArray;
                     }
                     break;
                  case 20:
                     var5 = this.fontGlyphPage.glyphMetricsArray;
                     break;
                  default:
                     var5 = this.fontGlyphPage.glyphMetricsArray;
               }

               ++var6;
            } else if (var7 < var5.length) {
               var4 += var5[var7].width - var2;
            }
         }

         return (double)(var4 / 2.0F);
      }
   }

   public boolean hasBoldFont() {
      return this.tTFFontRenderer != null;
   }

   public List wrapText(String var1, float var2, float var3, float var4) {
      this.splitLines(var1, var2, var3);
      return this.wrappedLines;
   }

   public float drawWrappedString(String var1, float var2, float var3, int var4, float var5, float var6) {
      this.splitLines(var1, var2, var5);
      float var8 = var3;

      for(String var10 : client.util.DecompilerRuntime.<String>asIterable(this.wrappedLines)) {
         resetColor();
         this.drawString(var10, var2, var8, var4);
         var8 += (float)this.getFontHeight() + var6;
      }

      return var8 - var3;
   }

   public void splitLines(String var1, float var2, float var3) {
      this.wrappedLines.clear();
      String[] var5 = var1.trim().split(" ");
      StringBuilder var6 = new StringBuilder();

      for(String var10 : var5) {
         String var10001 = String.valueOf(var6);
         float var11 = this.getStringWidth(var10001 + " " + var10);
         if (var2 + var11 >= var2 + var3) {
            this.wrappedLines.add(var6.toString());
            var6 = (new StringBuilder(var10)).append(" ");
         } else {
            var6.append(var10).append(" ");
         }
      }

      this.wrappedLines.add(var6.toString());
   }

   public void drawLine(double var1, double var3, double var5, double var7) {
      GL11.glDisable(3553);
      GL11.glLineWidth(1.0F);
      GL11.glBegin(1);
      GL11.glVertex2d(var1, var3);
      GL11.glVertex2d(var5, var7);
      GL11.glEnd();
      GL11.glEnable(3553);
   }

   public static void initColorPalette() {
      if (valueArray == null) {
         valueArray = new int[32];

         for(int var1 = 0; var1 < 32; ++var1) {
            int var2 = (var1 >> 3 & 1) * 85;
            int var3 = (var1 >> 2 & 1) * 170 + var2;
            int var4 = (var1 >> 1 & 1) * 170 + var2;
            int var5 = (var1 & 1) * 170 + var2;
            if (var1 == 6) {
               var3 += 85;
            }

            if (var1 >= 16) {
               var3 /= 4;
               var4 /= 4;
               var5 /= 4;
            }

            valueArray[var1] = (var3 & 255) << 16 | (var4 & 255) << 8 | var5 & 255;
         }
      }

   }

   public void generateGlyphPage(FontGlyphPage var1, Font var2, Graphics2D var3) {
      this.buildGlyphPage(var1, var2, var3, false);
   }

   public void buildGlyphPage(FontGlyphPage var1, Font var2, Graphics2D var3, boolean var4) {
      int var6 = 0;
      int var7 = 0;
      int var8 = 1;
      int var9 = 0;
      FontMetrics var10 = var3.getFontMetrics();
      if (var4) {
         BufferedImage var18 = new BufferedImage(var1.atlasWidth, var1.atlasHeight, 2);
         Graphics2D var19 = (Graphics2D)var18.getGraphics();
         var19.setFont(var2);
         var19.setColor(new Color(255, 255, 255, 0));
         var19.fillRect(0, 0, var1.atlasWidth, var1.atlasHeight);
         var19.setColor(Color.WHITE);
         var19.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
         var19.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
         var19.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

         for(client.misc.GlyphMetrics var16 : var1.glyphMetricsArray) {
            char var17 = (char)var9;
            var19.drawString(String.valueOf(var17), var16.atlasX + 2, var16.atlasY + var10.getAscent());
            ++var9;
         }

         var1.dynamicTexture = new DynamicTexture(var18);
      } else {
         while(var9 < var1.glyphMetricsArray.length) {
            client.misc.GlyphMetrics var11 = new client.misc.GlyphMetrics();
            Rectangle2D var12 = var10.getStringBounds(String.valueOf((char)var9), var3);
            var11.width = (float)var12.getBounds().width + 8.2F;
            var11.height = var12.getBounds().height;
            if ((float)var7 + var11.width >= (float)var1.atlasWidth) {
               var7 = 0;
               var8 += var6;
               var6 = 0;
            }

            if (var11.height > var6) {
               var6 = var11.height;
            }

            var11.atlasX = var7;
            var11.atlasY = var8;
            if (var11.height > this.maxGlyphHeight) {
               this.maxGlyphHeight = var11.height;
            }

            var1.glyphMetricsArray[var9] = var11;
            var7 += (int)var11.width;
            var1.atlasHeight = var8 + var10.getAscent();
            ++var9;
         }

         this.buildGlyphPage(var1, var2, var3, true);
      }

   }

   public static void resetColor() {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void setGlColor(int var0, float var1) {
      float var2 = (float)(var0 >> 16 & 255) / 255.0F;
      float var3 = (float)(var0 >> 8 & 255) / 255.0F;
      float var4 = (float)(var0 & 255) / 255.0F;
      GlStateManager.color(var2, var3, var4, var1);
   }
}
