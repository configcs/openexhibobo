package client.util;

import java.awt.Color;
import java.awt.Font;
import java.io.InputStream;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import org.lwjgl.opengl.GL11;

public class CustomFontRenderer {
   public float fontHeight;
   public final GlyphFontRenderer glyphFontRenderer;
   public final int[] valueArray;
   public float characterSpacing;
   public HashMap hashMap;
   public HashMap hashMap_2;
   public FontRenderer fontRenderer;
   public boolean flag;
   public boolean flag_2;
   public boolean flag_3;
   public boolean flag_4;
   public boolean flag_5;

   public CustomFontRenderer(String var1, int var2, int var3, int var4, boolean var5) {
      this(var1, var2, var3, var4, var5, 0);
   }

   public CustomFontRenderer(String var1, int var2, int var3, int var4, boolean var5, int var6) {
      this.fontHeight = 0.0F;
      this.valueArray = new int[32];
      this.hashMap = new HashMap();
      this.hashMap_2 = new HashMap();
      this.glyphFontRenderer = new GlyphFontRenderer(this.computeFont(var1, var2, var3), true, var4, var5, var6);
      this.characterSpacing = 0.0F;

      for(int var8 = 0; var8 < 32; ++var8) {
         int var9 = (var8 >> 3 & 1) * 85;
         int var10 = (var8 >> 2 & 1) * 170 + var9;
         int var11 = (var8 >> 1 & 1) * 170 + var9;
         int var12 = (var8 & 1) * 170 + var9;
         if (var8 == 6) {
            var10 += 85;
         }

         if (var8 >= 16) {
            var10 /= 4;
            var11 /= 4;
            var12 /= 4;
         }

         this.valueArray[var8] = (var10 & 255) << 16 | (var11 & 255) << 8 | var12 & 255;
      }

      this.fontHeight = this.getStringHeight("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789");
   }

   public Font computeFont(String var1, int var2, int var3) {
      Font var4 = null;

      try {
         InputStream var5 = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation("exhi/font/" + var1)).getInputStream();
         var4 = Font.createFont(0, var5);
         var4 = var4.deriveFont(var2, (float)var3);
      } catch (Exception var6) {
         var6.printStackTrace();
         System.err.println("Failed to load custom font");
      }

      return var4;
   }

   public int drawString(String var1, float var2, float var3, int var4) {
      if (var4 == 16777215) {
         var4 = ColorUtil.getIntForColor(Color.WHITE);
      }

      return this.drawStringWithAlpha(var1, var2, var3, var4, (float)(var4 >> 24 & 255) / 255.0F);
   }

   public int drawStringWithShadow(String var1, float var2, float var3, int var4, boolean var5) {
      this.enableAlpha();
      this.resetRenderState();
      int var8;
      if (var5) {
         var8 = this.fontRenderer.renderString(var1, (double)(var2 + 1.0F), (double)(var3 + 1.0F), var4, true);
         var8 = Math.max(var8, this.fontRenderer.renderString(var1, (double)var2, (double)var3, var4, false));
      } else {
         var8 = this.fontRenderer.renderString(var1, (double)var2, (double)var3, var4, false);
      }

      return var8;
   }

   public void resetRenderState() {
      this.flag = false;
      this.flag_2 = false;
      this.flag_3 = false;
      this.flag_4 = false;
      this.flag_5 = false;
   }

   public int drawStringWithAlpha(String var1, float var2, float var3, int var4, float var5) {
      var1 = this.sanitizeString(var1);
      var2 *= 2.0F;
      var3 *= 2.0F;
      float var7 = var2;
      GL11.glPushMatrix();
      GL11.glScaled((double)0.5F, (double)0.5F, (double)0.5F);
      boolean var8 = GL11.glGetBoolean(3042);
      GlStateManager.enableAlpha();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3553);
      int var9 = var4;
      char[] var10 = var1.toCharArray();
      int var11 = 0;

      for(char var15 : var10) {
         if (var15 == '\r') {
            var2 = var7;
         }

         if (var15 == '\n') {
            var3 += this.getStringHeight(Character.toString(var15)) * 2.0F;
         }

         if (var15 == 167 || var11 != 0 && var11 != var10.length - 1 && var10[var11 - 1] == 167) {
            if (var15 == ' ') {
               var2 += (float)this.glyphFontRenderer.getStringWidth(" ");
            } else if (var15 == 167 && var11 != var10.length - 1) {
               int var16 = "0123456789abcdefklmnor".indexOf(var1.charAt(var11 + 1));
               if (var16 < 0) {
                  continue;
               }

               if (var16 < 16) {
                  var9 = this.valueArray[var16];
               } else if (var16 == 21) {
                  var9 = Color.WHITE.getRGB();
               }
            }
         } else {
            if (var11 >= 1 && var10[var11 - 1] == 167) {
               continue;
            }

            GL11.glPushMatrix();
            this.glyphFontRenderer.drawString(Character.toString(var15), (double)var2, (double)var3, ShapeUtil.applyAlpha(var9, var5), false);
            GL11.glPopMatrix();
            var2 += this.getStringWidth(Character.toString(var15)) * 2.0F;
         }

         ++var11;
      }

      if (!var8) {
         GL11.glDisable(3042);
      }

      GL11.glPopMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      return (int)var2;
   }

   public String sanitizeString(String var1) {
      String var3 = "";

      for(char var7 : var1.toCharArray()) {
         if ((var7 < '썐' || var7 > '\uea60') && var7 != 9917) {
            var3 = var3 + var7;
         }
      }

      var1 = var3.replace("§r", "").replace('?', '=').replace('?', '?').replace('?', '☆').replace('?', '☆').replace('?', '☆').replace("?", "☆").replace("?", "+");
      var1 = var1.replace('?', '←').replace('?', '↑').replace('?', '↓').replace('?', '→').replace('?', '↗').replace('?', '↙').replace('?', '↖').replace('?', '↘');
      return var1;
   }

   public float getStringWidth(String var1) {
      if (this.hashMap.containsKey(var1)) {
         return (Float)this.hashMap.get(var1);
      } else {
         float var3 = 0.0F;
         String var4 = StringUtils.stripControlCodes(var1);

         for(char var8 : var4.toCharArray()) {
            var3 += (float)this.glyphFontRenderer.getStringWidth(Character.toString(var8)) + this.characterSpacing;
         }

         this.hashMap.put(var1, var3 / 2.0F);
         return var3 / 2.0F;
      }
   }

   public float getStringHeight(String var1) {
      if (this.hashMap_2.containsKey(var1)) {
         return (Float)this.hashMap_2.get(var1);
      } else {
         float var2 = (float)this.glyphFontRenderer.getStringHeight(var1) / 2.0F;
         this.hashMap_2.put(var1, var2);
         return var2;
      }
   }

   public void enableAlpha() {
      GlStateManager.enableAlpha();
   }

   public void clearCache() {
      this.hashMap.clear();
      this.hashMap_2.clear();
   }
}
