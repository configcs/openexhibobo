package exhibition.management.font;

import client.util.ColorUtil;
import client.util.FontGlyph;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector2f;

public class TTFFontRenderer {
   public Font font;
   public boolean fractionalMetrics;
   public FontGlyph[] fontGlyphArray;
   public FontGlyph[] fontGlyphArray_2;
   public FontGlyph[] fontGlyphArray_3;
   public int[] valueArray;
   public static final int SHADOW_COLOR_DIVISOR;
   public static final char CH;
   public static int baseColorDivisor;
   public final boolean antialiasing;
   public Random random;
   public static final char CH_2;
   public static final Pattern PATTERN;

   public TTFFontRenderer(Font var1, boolean var2) {
      this(var1, 256, var2);
   }

   public TTFFontRenderer(Font var1, int var2, boolean var3) {
      this(var1, var2, true, var3);
   }

   public TTFFontRenderer(Font var1, int var2, boolean var3, boolean var4) {
      this.fractionalMetrics = false;
      this.valueArray = new int[32];
      this.random = new Random();
      this.font = var1;
      this.fractionalMetrics = var3;
      this.antialiasing = var4;
      this.fontGlyphArray = this.computeFontGlyphArray(new FontGlyph[var2], 0);
      this.fontGlyphArray_2 = this.computeFontGlyphArray(new FontGlyph[var2], 1);
      this.fontGlyphArray_3 = this.computeFontGlyphArray(new FontGlyph[var2], 2);
   }

   public FontGlyph[] computeFontGlyphArray(FontGlyph[] var1, int var2) {
      this.initColorTable();
      Font var4 = this.font.deriveFont(var2);
      BufferedImage var5 = new BufferedImage(1, 1, 2);
      Graphics2D var6 = (Graphics2D)var5.getGraphics();
      var6.setFont(var4);
      FontMetrics var7 = var6.getFontMetrics();

      for(int var8 = 0; var8 < var1.length; ++var8) {
         char var9 = (char)var8;
         Rectangle2D var10 = var7.getStringBounds("" + var9, var6);
         float var11 = (float)var10.getWidth() + 8.0F;
         float var12 = (float)var10.getHeight();
         BufferedImage var13 = new BufferedImage(MathHelper.ceilDouble((double)var11), MathHelper.ceilDouble((double)var12), 2);
         Graphics2D var14 = (Graphics2D)var13.getGraphics();
         var14.setFont(var4);
         var14.setColor(new Color(255, 255, 255, 0));
         var14.fillRect(0, 0, var13.getWidth(), var13.getHeight());
         var14.setColor(Color.WHITE);
         if (this.antialiasing) {
            var14.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            var14.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var14.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            var14.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, this.fractionalMetrics ? RenderingHints.VALUE_FRACTIONALMETRICS_ON : RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
         }

         var14.drawString("" + var9, 4, var7.getAscent());
         int var15 = GL11.glGenTextures();
         this.uploadTexture(var15, var13);
         var1[var8] = new FontGlyph(this, var9, (float)var13.getWidth(), (float)var13.getHeight(), var15);
      }

      return var1;
   }

   public void uploadTexture(int var1, BufferedImage var2) {
      int[] var4 = new int[var2.getWidth() * var2.getHeight()];
      var2.getRGB(0, 0, var2.getWidth(), var2.getHeight(), var4, 0, var2.getWidth());
      ByteBuffer var5 = BufferUtils.createByteBuffer(var2.getWidth() * var2.getHeight() * 4);

      for(int var6 = 0; var6 < var2.getHeight(); ++var6) {
         for(int var7 = 0; var7 < var2.getWidth(); ++var7) {
            int var8 = var4[var6 * var2.getWidth() + var7];
            var5.put((byte)(var8 >> 16 & 255));
            var5.put((byte)(var8 >> 8 & 255));
            var5.put((byte)(var8 & 255));
            var5.put((byte)(var8 >> 24 & 255));
         }
      }

      var5.flip();
      GlStateManager.bindTexture(var1);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexImage2D(3553, 0, 6408, var2.getWidth(), var2.getHeight(), 0, 6408, 5121, var5);
   }

   public void drawString(String var1, double var2, double var4, int var6) {
      this.drawStringInternal(var1, var2, var4, var6, false);
   }

   public void drawCenteredString(String var1, double var2, double var4, int var6) {
      float var7 = this.getStringWidth(var1) / 2.0F;
      float var8 = this.getStringHeight(var1) / 2.0F;
      this.drawStringInternal(var1, var2 - (double)var7, var4 - (double)var8, var6, false);
   }

   public void drawStringWithShadow(String var1, double var2, double var4, int var6) {
      GL11.glTranslated((double)0.5F, (double)0.5F, (double)0.0F);
      this.drawStringInternal(var1, var2, var4, ColorUtil.grayscale(0, var6 >> 24 & 255), true);
      GL11.glTranslated((double)-0.5F, (double)-0.5F, (double)0.0F);
      this.drawStringInternal(var1, var2, var4, var6, false);
   }

   public void drawStringWithOutline(String var1, double var2, double var4, int var6, int var7) {
      GlStateManager.pushMatrix();
      this.drawStringInternal(var1, var2 + (double)0.5F, var4, var7, true);
      this.drawStringInternal(var1, var2 - (double)0.5F, var4, var7, true);
      this.drawStringInternal(var1, var2, var4 + (double)0.5F, var7, true);
      this.drawStringInternal(var1, var2, var4 - (double)0.5F, var7, true);
      this.drawStringInternal(var1, var2, var4, var6, false);
      GlStateManager.popMatrix();
   }

   public void drawStringInternal(String var1, double var2, double var4, int var6, boolean var7) {
      if (var1 != "" && var1.length() != 0) {
         GL11.glPushMatrix();
         GlStateManager.scale((double)0.5F, (double)0.5F, (double)1.0F);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         var2 -= (double)2.0F;
         var4 -= (double)2.0F;
         var2 += (double)0.5F;
         var4 += (double)0.5F;
         var2 *= (double)2.0F;
         var4 *= (double)2.0F;
         FontGlyph[] var9 = this.fontGlyphArray;
         boolean var10 = false;
         boolean var11 = false;
         boolean var12 = false;
         int var13 = var1.length();
         double var14 = (double)255.0F * (double)(var7 ? 4 : 1);
         Color var16 = new Color(var6);
         GL11.glColor4d((double)var16.getRed() / var14, (double)var16.getGreen() / var14, (double)var16.getBlue() / var14, (double)(var6 >> 24 & 255) / (double)255.0F);

         for(int var17 = 0; var17 < var13; ++var17) {
            char var18 = var1.charAt(var17);
            char var19 = var17 > 0 ? var1.charAt(var17 - 1) : 46;
            if (var19 != 167) {
               if (var18 == 167 && var17 < var13) {
                  int var29 = "0123456789abcdefklmnor".indexOf(var1.toLowerCase(Locale.ENGLISH).charAt(var17 + 1));
                  if (var29 >= 16) {
                     if (var29 == 16) {
                        var12 = true;
                     } else if (var29 == 17) {
                        var9 = this.fontGlyphArray_2;
                     } else if (var29 == 18) {
                        var11 = true;
                     } else if (var29 == 19) {
                        var10 = true;
                     } else if (var29 == 20) {
                        var9 = this.fontGlyphArray_3;
                     } else if (var29 == 21) {
                        var12 = false;
                        var11 = false;
                        var10 = false;
                        var9 = this.fontGlyphArray;
                        GL11.glColor4d((double)1.0F * (var7 ? (double)0.25F : (double)1.0F), (double)1.0F * (var7 ? (double)0.25F : (double)1.0F), (double)1.0F * (var7 ? (double)0.25F : (double)1.0F), (double)1.0F);
                     }
                  } else {
                     var12 = false;
                     var11 = false;
                     var10 = false;
                     var9 = this.fontGlyphArray;
                     if (var29 < 0 || var29 > 15) {
                        var29 = 15;
                     }

                     if (var7) {
                        var29 += 16;
                     }

                     int var21 = this.valueArray[var29];
                     GL11.glColor4d((double)(var21 >> 16) / (double)255.0F, (double)(var21 >> 8 & 255) / (double)255.0F, (double)(var21 & 255) / (double)255.0F, (double)(var6 >> 24 & 255) / (double)255.0F);
                  }
               } else if (var18 <= 255) {
                  if (var12) {
                     char var20;
                     do {
                        var20 = var9[this.random.nextInt(var9.length)].ch;
                     } while(var9[var18] != var9[var20]);

                     var18 = var20;
                  }

                  this.drawGlyph(var18, var9, var2, var4);
                  FontGlyph var28 = var9[var18];
                  if (var11) {
                     this.drawLine(new Vector2f(0.0F, var28.height / 2.0F), new Vector2f(var28.width, var28.height / 2.0F), 3.0F);
                  }

                  if (var10) {
                     this.drawLine(new Vector2f(0.0F, var28.height - 15.0F), new Vector2f(var28.width, var28.height - 15.0F), 3.0F);
                  }

                  var2 += (double)(var28.width - 8.0F);
               }
            }
         }

         GlStateManager.disableBlend();
         GL11.glPopMatrix();
         GlStateManager.bindTexture(0);
         GL11.glColor4d((double)1.0F, (double)1.0F, (double)1.0F, (double)1.0F);
      }
   }

   public float getStringWidth(String var1) {
      float var3 = 0.0F;
      FontGlyph[] var4 = this.fontGlyphArray;
      int var5 = var1.length();

      for(int var6 = 0; var6 < var5; ++var6) {
         char var7 = var1.charAt(var6);
         char var8 = var6 > 0 ? var1.charAt(var6 - 1) : 46;
         if (var8 != 167) {
            if (var7 == 167) {
               int var9 = "0123456789abcdefklmnor".indexOf(var1.toLowerCase(Locale.ENGLISH).charAt(var6 + 1));
               if (var9 == 17) {
                  var4 = this.fontGlyphArray_2;
               } else if (var9 == 20) {
                  var4 = this.fontGlyphArray_3;
               } else if (var9 == 21) {
                  var4 = this.fontGlyphArray;
               }
            } else if (var7 <= 255) {
               FontGlyph var10 = var4[var7];
               var3 += (var10.width - 8.0F) / 2.0F;
            }
         }
      }

      return var3 + 2.0F;
   }

   public float getStringHeight(String var1) {
      float var3 = 0.0F;
      FontGlyph[] var4 = this.fontGlyphArray;
      int var5 = var1.length();

      for(int var6 = 0; var6 < var5; ++var6) {
         char var7 = var1.charAt(var6);
         char var8 = var6 > 0 ? var1.charAt(var6 - 1) : 46;
         if (var8 != 167) {
            if (var7 == 167 && var6 < var5) {
               int var10 = "0123456789abcdefklmnor".indexOf(var1.toLowerCase(Locale.ENGLISH).charAt(var6 + 1));
               if (var10 == 17) {
                  var4 = this.fontGlyphArray_2;
               } else if (var10 == 20) {
                  var4 = this.fontGlyphArray_3;
               } else if (var10 == 21) {
                  var4 = this.fontGlyphArray;
               }
            } else if (var7 <= 255) {
               FontGlyph var9 = var4[var7];
               var3 = Math.max(var3, var9.height);
            }
         }
      }

      return var3 / 2.0F - 2.0F;
   }

   public String trimStringToWidth(String var1, float var2, boolean var3) {
      StringBuilder var5 = new StringBuilder();
      float var6 = 0.0F;
      int var7 = var3 ? var1.length() - 1 : 0;
      int var8 = var3 ? -1 : 1;
      boolean var9 = false;
      boolean var10 = false;

      for(int var11 = var7; var11 >= 0 && var11 < var1.length() && var6 < var2; var11 += var8) {
         char var12 = var1.charAt(var11);
         float var13 = this.getStringWidth(String.valueOf(var12));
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
            String var10001 = var5.toString();
            var6 = this.getStringWidth(var10001 + var12) - var13;
            if (var10) {
               ++var6;
            }
         }

         if (var6 > var2) {
            break;
         }

         var5.append(var12);
      }

      return var5.toString();
   }

   public void drawGlyph(char var1, FontGlyph[] var2, double var3, double var5) {
      FontGlyph var7 = var2[var1];
      var7.bindTexture();
      if (this.antialiasing) {
      }

      GL11.glBegin(7);
      GL11.glTexCoord2f(0.0F, 0.0F);
      GL11.glVertex2d(var3, var5);
      GL11.glTexCoord2f(0.0F, 1.0F);
      GL11.glVertex2d(var3, var5 + (double)var7.height);
      GL11.glTexCoord2f(1.0F, 1.0F);
      GL11.glVertex2d(var3 + (double)var7.width, var5 + (double)var7.height);
      GL11.glTexCoord2f(1.0F, 0.0F);
      GL11.glVertex2d(var3 + (double)var7.width, var5);
      GL11.glEnd();
   }

   public void drawLine(Vector2f var1, Vector2f var2, float var3) {
      GL11.glDisable(3553);
      GL11.glLineWidth(var3);
      GL11.glBegin(1);
      GL11.glVertex2f(var1.x, var1.y);
      GL11.glVertex2f(var2.x, var2.y);
      GL11.glEnd();
      GL11.glEnable(3553);
   }

   public void initColorTable() {
      for(int var2 = 0; var2 < 32; ++var2) {
         int var3 = (var2 >> 3 & 1) * 85;
         int var4 = (var2 >> 2 & 1) * 170 + var3;
         int var5 = (var2 >> 1 & 1) * 170 + var3;
         int var6 = (var2 >> 0 & 1) * 170 + var3;
         if (var2 == 6) {
            var4 += 85;
         }

         if (var2 >= 16) {
            var4 /= 4;
            var5 /= 4;
            var6 /= 4;
         }

         this.valueArray[var2] = (var4 & 255) << 16 | (var5 & 255) << 8 | var6 & 255;
      }

   }

   static {
      long[] var0 = new long[]{-5633729527243865945L, 5548034763501076484L};
      CH = (char)((int)var0[0]);
      CH_2 = (char)((int)var0[0]);
      SHADOW_COLOR_DIVISOR = (int)var0[1];
      baseColorDivisor = 1;
      PATTERN = Pattern.compile("(?i)" + String.valueOf("§") + "[0-9A-F]");
   }
}
