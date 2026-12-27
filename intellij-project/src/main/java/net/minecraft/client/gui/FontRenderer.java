package net.minecraft.client.gui;

import client.minecraft.CustomColors;
import client.minecraft.TextureProperties;
import client.module.misc.Performance;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;

public class FontRenderer implements IResourceManagerReloadListener {
   public static final ResourceLocation[] unicodePageLocations = new ResourceLocation[256];
   public float[] charWidth = new float[256];
   public int FONT_HEIGHT = 9;
   public Random fontRandom = new Random();
   public byte[] glyphWidth = new byte[65536];
   public int[] colorCode = new int[32];
   public ResourceLocation locationFontTexture;
   public final TextureManager renderEngine;
   public float posX;
   public float posY;
   public boolean unicodeFlag;
   public boolean bidiFlag;
   public float y;
   public float green;
   public float blue;
   public float alpha;
   public int textColor;
   public boolean randomStyle;
   public boolean boldStyle;
   public boolean italicStyle;
   public boolean underlineStyle;
   public boolean b;
   public GameSettings gameSettings;
   public ResourceLocation z;
   public boolean enabled = true;
   public float boldOffset = 1.0F;
   public final Map widthCache = new FontRenderer$GlyphCache(this, 256, 0.75F, true);

   public FontRenderer(GameSettings var1, ResourceLocation var2, TextureManager var3, boolean var4) {
      this.gameSettings = var1;
      this.z = var2;
      this.locationFontTexture = var2;
      this.renderEngine = var3;
      this.unicodeFlag = var4;
      this.locationFontTexture = TextureProperties.getResourceLocationForResourceLocation(this.z);
      this.bindTexture(this.locationFontTexture);

      for(int var6 = 0; var6 < 32; ++var6) {
         int var7 = (var6 >> 3 & 1) * 85;
         int var8 = (var6 >> 2 & 1) * 170 + var7;
         int var9 = (var6 >> 1 & 1) * 170 + var7;
         int var10 = (var6 >> 0 & 1) * 170 + var7;
         if (var6 == 6) {
            var8 += 85;
         }

         if (var1.anaglyph) {
            int var11 = (var8 * 30 + var9 * 59 + var10 * 11) / 100;
            int var12 = (var8 * 30 + var9 * 70) / 100;
            int var13 = (var8 * 30 + var10 * 70) / 100;
            var8 = var11;
            var9 = var12;
            var10 = var13;
         }

         if (var6 >= 16) {
            var8 /= 4;
            var9 /= 4;
            var10 /= 4;
         }

         this.colorCode[var6] = (var8 & 255) << 16 | (var9 & 255) << 8 | var10 & 255;
      }

      this.readGlyphSizes();
   }

   public void onResourceManagerReload(IResourceManager var1) {
      this.locationFontTexture = TextureProperties.getResourceLocationForResourceLocation(this.z);

      for(int var3 = 0; var3 < unicodePageLocations.length; ++var3) {
         unicodePageLocations[var3] = null;
      }

      this.readFontTexture();
      this.readGlyphSizes();
   }

   public void readFontTexture() {
      BufferedImage var2;
      try {
         var2 = TextureUtil.readBufferedImage(this.getResourceInputStream(this.locationFontTexture));
      } catch (IOException var22) {
         throw new RuntimeException(var22);
      }

      Properties var3 = TextureProperties.getPropertiesForResourceLocation(this.locationFontTexture);
      int var4 = var2.getWidth();
      int var5 = var2.getHeight();
      int var6 = var4 / 16;
      int var7 = var5 / 16;
      float var8 = (float)var4 / 128.0F;
      float var9 = Config.clamp(var8, 1.0F, 2.0F);
      this.boldOffset = 1.0F / var9;
      float var10 = TextureProperties.getFloatProperty(var3, "offsetBold", -1.0F);
      if (var10 >= 0.0F) {
         this.boldOffset = var10;
      }

      int[] var11 = new int[var4 * var5];
      var2.getRGB(0, 0, var4, var5, var11, 0, var4);

      for(int var12 = 0; var12 < 256; ++var12) {
         int var13 = var12 % 16;
         int var14 = var12 / 16;
         int var15 = 0;

         for(var15 = var6 - 1; var15 >= 0; --var15) {
            int var16 = var13 * var6 + var15;
            boolean var17 = true;

            for(int var18 = 0; var18 < var7 && var17; ++var18) {
               int var19 = (var14 * var7 + var18) * var4;
               int var20 = var11[var16 + var19];
               int var21 = var20 >> 24 & 255;
               if (var21 > 16) {
                  var17 = false;
               }
            }

            if (!var17) {
               break;
            }
         }

         if (var12 == 65) {
            var12 = var12;
         }

         if (var12 == 32) {
            if (var6 <= 8) {
               var15 = (int)(2.0F * var8);
            } else {
               var15 = (int)(1.5F * var8);
            }
         }

         this.charWidth[var12] = (float)(var15 + 1) / var8 + 1.0F;
      }

      TextureProperties.loadWidths(var3, this.charWidth);
   }

   public void readGlyphSizes() {
      InputStream var1 = null;

      try {
         var1 = this.getResourceInputStream(new ResourceLocation("font/glyph_sizes.bin"));
         var1.read(this.glyphWidth);
      } catch (IOException var6) {
         throw new RuntimeException(var6);
      } finally {
         IOUtils.closeQuietly(var1);
      }

   }

   public float renderChar(char var1, boolean var2) {
      if (var1 == ' ') {
         return !this.unicodeFlag ? this.charWidth[var1] : 4.0F;
      } else {
         int var3 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000".indexOf(var1);
         return var3 != -1 && !this.unicodeFlag ? this.renderDefaultChar(var3, var2) : this.renderUnicodeChar(var1, var2);
      }
   }

   public float renderDefaultChar(int var1, boolean var2) {
      int var3 = var1 % 16 * 8;
      int var4 = var1 / 16 * 8;
      int var5 = var2 ? 1 : 0;
      this.bindTexture(this.locationFontTexture);
      float var6 = this.charWidth[var1];
      float var7 = 7.99F;
      GL11.glBegin(5);
      GL11.glTexCoord2f((float)var3 / 128.0F, (float)var4 / 128.0F);
      GL11.glVertex3f(this.posX + (float)var5, this.posY, 0.0F);
      GL11.glTexCoord2f((float)var3 / 128.0F, ((float)var4 + 7.99F) / 128.0F);
      GL11.glVertex3f(this.posX - (float)var5, this.posY + 7.99F, 0.0F);
      GL11.glTexCoord2f(((float)var3 + var7 - 1.0F) / 128.0F, (float)var4 / 128.0F);
      GL11.glVertex3f(this.posX + var7 - 1.0F + (float)var5, this.posY, 0.0F);
      GL11.glTexCoord2f(((float)var3 + var7 - 1.0F) / 128.0F, ((float)var4 + 7.99F) / 128.0F);
      GL11.glVertex3f(this.posX + var7 - 1.0F - (float)var5, this.posY + 7.99F, 0.0F);
      GL11.glEnd();
      return var6;
   }

   public ResourceLocation getUnicodePageLocation(int var1) {
      if (unicodePageLocations[var1] == null) {
         unicodePageLocations[var1] = new ResourceLocation(String.format("textures/font/unicode_page_%02x.png", var1));
         unicodePageLocations[var1] = TextureProperties.getResourceLocationForResourceLocation(unicodePageLocations[var1]);
      }

      return unicodePageLocations[var1];
   }

   public void loadGlyphTexture(int var1) {
      this.bindTexture(this.getUnicodePageLocation(var1));
   }

   public float renderUnicodeChar(char var1, boolean var2) {
      if (this.glyphWidth[var1] == 0) {
         return 0.0F;
      } else {
         int var3 = var1 / 256;
         this.loadGlyphTexture(var3);
         int var4 = this.glyphWidth[var1] >>> 4;
         int var5 = this.glyphWidth[var1] & 15;
         var4 &= 15;
         float var6 = (float)var4;
         float var7 = (float)(var5 + 1);
         float var8 = (float)(var1 % 16 * 16) + var6;
         float var9 = (float)((var1 & 255) / 16 * 16);
         float var10 = var7 - var6 - 0.02F;
         float var11 = var2 ? 1.0F : 0.0F;
         GL11.glBegin(5);
         GL11.glTexCoord2f(var8 / 256.0F, var9 / 256.0F);
         GL11.glVertex3f(this.posX + var11, this.posY, 0.0F);
         GL11.glTexCoord2f(var8 / 256.0F, (var9 + 15.98F) / 256.0F);
         GL11.glVertex3f(this.posX - var11, this.posY + 7.99F, 0.0F);
         GL11.glTexCoord2f((var8 + var10) / 256.0F, var9 / 256.0F);
         GL11.glVertex3f(this.posX + var10 / 2.0F + var11, this.posY, 0.0F);
         GL11.glTexCoord2f((var8 + var10) / 256.0F, (var9 + 15.98F) / 256.0F);
         GL11.glVertex3f(this.posX + var10 / 2.0F - var11, this.posY + 7.99F, 0.0F);
         GL11.glEnd();
         return (var7 - var6) / 2.0F + 1.0F;
      }
   }

   public int drawStringWithShadow(String var1, double var2, double var4, int var6) {
      return this.drawString(var1, var2, var4, var6, true);
   }

   public int drawStringWithShadowOffset(String var1, double var2, double var4, int var6, float var7) {
      return this.renderStringWithShadowOffset(var1, var2, var4, var6, var7);
   }

   public int drawStringWithShadow(String var1, float var2, float var3, int var4) {
      return !this.enabled ? 0 : this.drawString(var1, (double)var2, (double)var3, var4, false);
   }

   public int drawString(String var1, double var2, double var4, int var6, boolean var7) {
      this.enableAlpha();
      this.resetStyles();
      int var10;
      if (var7) {
         var10 = this.renderString(var1, var2 + (double)1.0F, var4 + (double)1.0F, var6, true);
         var10 = Math.max(var10, this.renderString(var1, var2, var4, var6, false));
      } else {
         var10 = this.renderString(var1, var2, var4, var6, false);
      }

      return var10;
   }

   public int renderStringWithShadowOffset(String var1, double var2, double var4, int var6, float var7) {
      this.enableAlpha();
      this.resetStyles();
      int var8 = this.renderString(var1, var2 + (double)var7, var4 + (double)var7, var6, true);
      var8 = Math.max(var8, this.renderString(var1, var2, var4, var6, false));
      return var8;
   }

   public String bidiReorder(String var1) {
      try {
         Bidi var2 = new Bidi((new ArabicShaping(8)).shape(var1), 127);
         var2.setReorderingMode(0);
         return var2.writeReordered(2);
      } catch (ArabicShapingException var3) {
         return var1;
      }
   }

   public void resetStyles() {
      this.randomStyle = false;
      this.boldStyle = false;
      this.italicStyle = false;
      this.underlineStyle = false;
      this.b = false;
   }

   public void renderStringAtPos(String var1, boolean var2) {
      for(int var4 = 0; var4 < var1.length(); ++var4) {
         char var5 = var1.charAt(var4);
         if (var5 == 167 && var4 + 1 < var1.length()) {
            int var13 = "0123456789abcdefklmnor".indexOf(var1.toLowerCase().charAt(var4 + 1));
            if (var13 < 16) {
               this.randomStyle = false;
               this.boldStyle = false;
               this.b = false;
               this.underlineStyle = false;
               this.italicStyle = false;
               if (var13 < 0 || var13 > 15) {
                  var13 = 15;
               }

               if (var2) {
                  var13 += 16;
               }

               int var15 = this.colorCode[var13];
               if (Config.isCustomColors()) {
                  var15 = CustomColors.getTextColor(var13, var15);
               }

               this.textColor = var15;
               this.setColor((float)(var15 >> 16) / 255.0F, (float)(var15 >> 8 & 255) / 255.0F, (float)(var15 & 255) / 255.0F, this.alpha);
            } else if (var13 == 16) {
               this.randomStyle = true;
            } else if (var13 == 17) {
               this.boldStyle = true;
            } else if (var13 == 18) {
               this.b = true;
            } else if (var13 == 19) {
               this.underlineStyle = true;
            } else if (var13 == 20) {
               this.italicStyle = true;
            } else if (var13 == 21) {
               this.randomStyle = false;
               this.boldStyle = false;
               this.b = false;
               this.underlineStyle = false;
               this.italicStyle = false;
               this.setColor(this.y, this.green, this.blue, this.alpha);
            }

            ++var4;
         } else {
            int var6 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000".indexOf(var5);
            if (this.randomStyle && var6 != -1) {
               int var7 = this.getCharWidth(var5);

               char var8;
               do {
                  var6 = this.fontRandom.nextInt("ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000".length());
                  var8 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000".charAt(var6);
               } while(var7 != this.getCharWidth(var8));

               var5 = var8;
            }

            float var14 = var6 != -1 && !this.unicodeFlag ? this.boldOffset : 0.5F;
            boolean var16 = (var5 == 0 || var6 == -1 || this.unicodeFlag) && var2;
            if (var16) {
               this.posX -= var14;
               this.posY -= var14;
            }

            float var9 = this.renderChar(var5, this.italicStyle);
            if (var16) {
               this.posX += var14;
               this.posY += var14;
            }

            if (this.boldStyle) {
               this.posX += var14;
               if (var16) {
                  this.posX -= var14;
                  this.posY -= var14;
               }

               this.renderChar(var5, this.italicStyle);
               this.posX -= var14;
               if (var16) {
                  this.posX += var14;
                  this.posY += var14;
               }

               var9 += var14;
            }

            if (this.b) {
               Tessellator var10 = Tessellator.getInstance();
               WorldRenderer var11 = var10.getWorldRenderer();
               GlStateManager.disableTexture2D();
               var11.begin(7, DefaultVertexFormats.POSITION);
               var11.pos((double)this.posX, (double)(this.posY + (float)(this.FONT_HEIGHT / 2)), (double)0.0F).w();
               var11.pos((double)(this.posX + var9), (double)(this.posY + (float)(this.FONT_HEIGHT / 2)), (double)0.0F).w();
               var11.pos((double)(this.posX + var9), (double)(this.posY + (float)(this.FONT_HEIGHT / 2) - 1.0F), (double)0.0F).w();
               var11.pos((double)this.posX, (double)(this.posY + (float)(this.FONT_HEIGHT / 2) - 1.0F), (double)0.0F).w();
               var10.draw();
               GlStateManager.enableTexture2D();
            }

            if (this.underlineStyle) {
               Tessellator var17 = Tessellator.getInstance();
               WorldRenderer var18 = var17.getWorldRenderer();
               GlStateManager.disableTexture2D();
               var18.begin(7, DefaultVertexFormats.POSITION);
               int var12 = this.underlineStyle ? -1 : 0;
               var18.pos((double)(this.posX + (float)var12), (double)(this.posY + (float)this.FONT_HEIGHT), (double)0.0F).w();
               var18.pos((double)(this.posX + var9), (double)(this.posY + (float)this.FONT_HEIGHT), (double)0.0F).w();
               var18.pos((double)(this.posX + var9), (double)(this.posY + (float)this.FONT_HEIGHT - 1.0F), (double)0.0F).w();
               var18.pos((double)(this.posX + (float)var12), (double)(this.posY + (float)this.FONT_HEIGHT - 1.0F), (double)0.0F).w();
               var17.draw();
               GlStateManager.enableTexture2D();
            }

            this.posX += var9;
         }
      }

   }

   public int renderStringAligned(String var1, int var2, int var3, int var4, int var5, boolean var6) {
      if (this.bidiFlag) {
         int var7 = this.getStringWidthCached(this.bidiReorder(var1));
         var2 = var2 + var4 - var7;
      }

      return this.renderString(var1, (double)((float)var2), (double)((float)var3), var5, var6);
   }

   public int renderString(String var1, double var2, double var4, int var6, boolean var7) {
      if (var1 == null) {
         return 0;
      } else {
         if (this.bidiFlag) {
            var1 = this.bidiReorder(var1);
         }

         if ((var6 & -67108864) == 0) {
            var6 |= -16777216;
         }

         if (var7) {
            var6 = (var6 & 16579836) >> 2 | var6 & -16777216;
         }

         this.y = (float)(var6 >> 16 & 255) / 255.0F;
         this.green = (float)(var6 >> 8 & 255) / 255.0F;
         this.blue = (float)(var6 & 255) / 255.0F;
         this.alpha = (float)(var6 >> 24 & 255) / 255.0F;
         this.setColor(this.y, this.green, this.blue, this.alpha);
         this.posX = (float)var2;
         this.posY = (float)var4;
         this.renderStringAtPos(var1, var7);
         return (int)this.posX;
      }
   }

   public int getStringWidthCached(String var1) {
      if (var1 == null) {
         return 0;
      } else if (Performance.enabled && (Boolean)Performance.fontrenderer.getValue()) {
         Integer var2 = (Integer)this.widthCache.get(var1);
         if (var2 != null) {
            return var2;
         } else {
            int var3 = this.getStringWidth(var1);
            this.widthCache.put(var1, var3);
            return var3;
         }
      } else {
         return this.getStringWidth(var1);
      }
   }

   public int getStringWidth(String var1) {
      float var3 = 0.0F;
      boolean var4 = false;

      for(int var5 = 0; var5 < var1.length(); ++var5) {
         char var6 = var1.charAt(var5);
         float var7 = this.getCharWidthFloat(var6);
         if (var7 < 0.0F && var5 < var1.length() - 1) {
            ++var5;
            var6 = var1.charAt(var5);
            var4 = var6 == 'l' || var6 == 'L';
            var7 = 0.0F;
         }

         var3 += var7;
         if (var4 && var7 > 0.0F) {
            var3 += this.unicodeFlag ? 1.0F : this.boldOffset;
         }
      }

      return (int)var3;
   }

   public int getCharWidth(char var1) {
      return Math.round(this.getCharWidthFloat(var1));
   }

   public float getCharWidthFloat(char var1) {
      if (var1 == 167) {
         return -1.0F;
      } else if (var1 == ' ') {
         return this.charWidth[32];
      } else {
         int var2 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000".indexOf(var1);
         if (var1 > 0 && var2 != -1 && !this.unicodeFlag) {
            return this.charWidth[var2];
         } else if (this.glyphWidth[var1] != 0) {
            int var3 = this.glyphWidth[var1] >>> 4;
            int var4 = this.glyphWidth[var1] & 15;
            var3 &= 15;
            ++var4;
            return (float)((var4 - var3) / 2 + 1);
         } else {
            return 0.0F;
         }
      }
   }

   public String trimStringToWidth(String var1, int var2) {
      return this.trimStringToWidth(var1, var2, false);
   }

   public String trimStringToWidth(String var1, int var2, boolean var3) {
      StringBuilder var5 = new StringBuilder();
      float var6 = 0.0F;
      int var7 = var3 ? var1.length() - 1 : 0;
      int var8 = var3 ? -1 : 1;
      boolean var9 = false;
      boolean var10 = false;

      for(int var11 = var7; var11 >= 0 && var11 < var1.length() && var6 < (float)var2; var11 += var8) {
         char var12 = var1.charAt(var11);
         float var13 = this.getCharWidthFloat(var12);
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

   public String trimStringNewline(String var1) {
      while(var1 != null && var1.endsWith("\n")) {
         var1 = var1.substring(0, var1.length() - 1);
      }

      return var1;
   }

   public void drawSplitString(String var1, int var2, int var3, int var4, int var5) {
      this.resetStyles();
      this.textColor = var5;
      var1 = this.trimStringNewline(var1);
      this.renderSplitString(var1, var2, var3, var4, false);
   }

   public void renderSplitString(String var1, int var2, int var3, int var4, boolean var5) {
      for(Object var8 : this.listFormattedStringToWidth(var1, var4)) {
         this.renderStringAligned((String)var8, var2, var3, var4, this.textColor, var5);
         var3 += this.FONT_HEIGHT;
      }

   }

   public int splitStringWidth(String var1, int var2) {
      return this.FONT_HEIGHT * this.listFormattedStringToWidth(var1, var2).size();
   }

   public void setUnicodeFlag(boolean var1) {
      this.unicodeFlag = var1;
   }

   public boolean getUnicodeFlag() {
      return this.unicodeFlag;
   }

   public void setBidiFlag(boolean var1) {
      this.bidiFlag = var1;
   }

   public List listFormattedStringToWidth(String var1, int var2) {
      return Arrays.asList(this.wrapFormattedStringToWidth(var1, var2).split("\n"));
   }

   String wrapFormattedStringToWidth(String var1, int var2) {
      int var3 = this.sizeStringToWidth(var1, var2);
      if (var1.length() <= var3) {
         return var1;
      } else {
         String var4 = var1.substring(0, var3);
         char var5 = var1.charAt(var3);
         boolean var6 = var5 == ' ' || var5 == '\n';
         String var10000 = getFormatFromString(var4);
         String var7 = var10000 + var1.substring(var3 + (var6 ? 1 : 0));
         return var4 + "\n" + this.wrapFormattedStringToWidth(var7, var2);
      }
   }

   public int sizeStringToWidth(String var1, int var2) {
      int var4 = var1.length();
      float var5 = 0.0F;
      int var6 = 0;
      int var7 = -1;

      for(boolean var8 = false; var6 < var4; ++var6) {
         char var9 = var1.charAt(var6);
         switch (var9) {
            case '\n':
               --var6;
               break;
            case ' ':
               var7 = var6;
            default:
               var5 += this.getCharWidthFloat(var9);
               if (var8) {
                  ++var5;
               }
               break;
            case '§':
               if (var6 < var4 - 1) {
                  ++var6;
                  char var10 = var1.charAt(var6);
                  if (var10 != 'l' && var10 != 'L') {
                     if (var10 == 'r' || var10 == 'R' || isFormatColor(var10)) {
                        var8 = false;
                     }
                  } else {
                     var8 = true;
                  }
               }
         }

         if (var9 == '\n') {
            ++var6;
            var7 = var6;
            break;
         }

         if (var5 > (float)var2) {
            break;
         }
      }

      return var6 != var4 && var7 != -1 && var7 < var6 ? var7 : var6;
   }

   public static boolean isFormatColor(char var0) {
      return var0 >= '0' && var0 <= '9' || var0 >= 'a' && var0 <= 'f' || var0 >= 'A' && var0 <= 'F';
   }

   public static boolean isFormatSpecial(char var0) {
      return var0 >= 'k' && var0 <= 'o' || var0 >= 'K' && var0 <= 'O' || var0 == 'r' || var0 == 'R';
   }

   public static String getFormatFromString(String var0) {
      String var2 = "";
      int var3 = -1;
      int var4 = var0.length();

      while((var3 = var0.indexOf(167, var3 + 1)) != -1) {
         if (var3 < var4 - 1) {
            char var5 = var0.charAt(var3 + 1);
            if (isFormatColor(var5)) {
               var2 = "§" + var5;
            } else if (isFormatSpecial(var5)) {
               var2 = var2 + "§" + var5;
            }
         }
      }

      return var2;
   }

   public boolean getBidiFlag() {
      return this.bidiFlag;
   }

   public int getColorCode(char var1) {
      int var2 = "0123456789abcdef".indexOf(var1);
      if (var2 >= 0 && var2 < this.colorCode.length) {
         int var3 = this.colorCode[var2];
         if (Config.isCustomColors()) {
            var3 = CustomColors.getTextColor(var2, var3);
         }

         return var3;
      } else {
         return 16777215;
      }
   }

   public void setColor(float var1, float var2, float var3, float var4) {
      GlStateManager.color(var1, var2, var3, var4);
   }

   public void enableAlpha() {
      GlStateManager.enableAlpha();
   }

   public void bindTexture(ResourceLocation var1) {
      this.renderEngine.bindTexture(var1);
   }

   public InputStream getResourceInputStream(ResourceLocation var1) throws IOException {
      return Minecraft.getMinecraft().getResourceManager().getResource(var1).getInputStream();
   }

   public void drawCenteredString(String var1, double var2, double var4, int var6) {
      this.drawStringWithShadow(var1, var2 - (double)((float)this.getStringWidthCached(var1) / 2.0F), var4, var6);
   }

   public void drawCenteredScaledString(String var1, double var2, double var4, int var6, double var7) {
      int var9 = this.getStringWidthCached(var1);
      var9 = (int)((double)var9 * var7);
      double var10 = var2 - (double)((float)var9 / 2.0F);
      double var12 = var4 - (double)this.FONT_HEIGHT * var7 / (double)2.0F;
      var10 /= var7;
      var12 /= var7;
      GL11.glPushMatrix();
      GL11.glScaled(var7, var7, (double)1.0F);
      this.drawStringWithShadow(var1, (float)var10, (float)var12, var6);
      GL11.glPopMatrix();
   }
}
