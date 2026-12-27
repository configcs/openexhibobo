package client.util;

import java.awt.Font;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;

public class FontManager {
   public exhibition.management.font.TTFFontRenderer tTFFontRenderer;
   public exhibition.management.font.TTFFontRenderer tTFFontRenderer_2;
   public exhibition.management.font.TTFFontRenderer tTFFontRenderer_3;
   public exhibition.management.font.TTFFontRenderer tTFFontRenderer_4;

   public FontManager(Font var1, boolean var2) {
      this.tTFFontRenderer = new exhibition.management.font.TTFFontRenderer(var1.deriveFont((float)var1.getSize() * 0.666F), false);
      this.tTFFontRenderer_2 = new exhibition.management.font.TTFFontRenderer(var1, var2);
      this.tTFFontRenderer_3 = new exhibition.management.font.TTFFontRenderer(var1.deriveFont((float)var1.getSize() * 1.666F), var2);
      this.tTFFontRenderer_4 = new exhibition.management.font.TTFFontRenderer(var1.deriveFont((float)var1.getSize() * 2.0F), var2);
   }

   public void drawString(String var1, double var2, double var4, int var6) {
      GlStateManager.pushMatrix();
      Minecraft var7 = Minecraft.getMinecraft();
      ScaledResolution var8 = new ScaledResolution(var7);
      double var9 = (double)var8.getScaleFactor() / Math.pow((double)var8.getScaleFactor(), (double)2.0F) * (double)2.0F;
      GlStateManager.translate(var2, var4, (double)0.0F);
      GlStateManager.scale(var9, var9, var9);
      this.getTTFFontRenderer().drawString(var1, (double)0.0F, (double)0.0F, var6);
      GlStateManager.translate(-var2, -var4, (double)0.0F);
      GlStateManager.scale((double)1.0F / var9, (double)1.0F / var9, (double)1.0F / var9);
      GlStateManager.popMatrix();
   }

   public void drawCenteredString(String var1, double var2, double var4, int var6) {
      GlStateManager.pushMatrix();
      Minecraft var7 = Minecraft.getMinecraft();
      ScaledResolution var8 = new ScaledResolution(var7);
      double var9 = (double)var8.getScaleFactor() / Math.pow((double)var8.getScaleFactor(), (double)2.0F) * (double)2.0F;
      GlStateManager.translate(var2, var4, (double)0.0F);
      GlStateManager.scale(var9, var9, var9);
      this.getTTFFontRenderer().drawCenteredString(var1, (double)0.0F, (double)0.0F, var6);
      GlStateManager.translate(-var2, -var4, (double)0.0F);
      GlStateManager.scale((double)1.0F / var9, (double)1.0F / var9, (double)1.0F / var9);
      GlStateManager.popMatrix();
   }

   public void drawStringWithShadow(String var1, double var2, double var4, int var6) {
      GlStateManager.pushMatrix();
      Minecraft var8 = Minecraft.getMinecraft();
      ScaledResolution var9 = new ScaledResolution(var8);
      double var10 = (double)var9.getScaleFactor() / Math.pow((double)var9.getScaleFactor(), (double)2.0F) * (double)2.0F;
      GlStateManager.translate(var2, var4, (double)0.0F);
      GlStateManager.scale(var10, var10, var10);
      this.getTTFFontRenderer().drawStringWithShadow(var1, (double)0.0F, (double)0.0F, var6);
      GlStateManager.translate(-var2, -var4, (double)0.0F);
      GlStateManager.scale((double)1.0F / var10, (double)1.0F / var10, (double)1.0F / var10);
      GlStateManager.popMatrix();
   }

   public void drawStringWithOutline(String var1, double var2, double var4, int var6, int var7) {
      Minecraft var9 = Minecraft.getMinecraft();
      GlStateManager.pushMatrix();
      ScaledResolution var10 = new ScaledResolution(var9);
      double var11 = (double)var10.getScaleFactor() / Math.pow((double)var10.getScaleFactor(), (double)2.0F) * (double)2.0F;
      GlStateManager.translate(var2, var4, (double)0.0F);
      GlStateManager.scale(var11, var11, var11);
      this.getTTFFontRenderer().drawStringWithOutline(var1, (double)0.0F, (double)0.0F, var6, var7);
      GlStateManager.translate(-var2, -var4, (double)0.0F);
      GlStateManager.scale((double)1.0F / var11, (double)1.0F / var11, (double)1.0F / var11);
      GlStateManager.popMatrix();
   }

   public float getStringWidth(String var1) {
      Minecraft var2 = Minecraft.getMinecraft();
      ScaledResolution var3 = new ScaledResolution(var2);
      double var4 = (double)var3.getScaleFactor() / Math.pow((double)var3.getScaleFactor(), (double)2.0F) * (double)2.0F;
      return (float)((double)this.getTTFFontRenderer().getStringWidth(var1) * var4);
   }

   public float getStringHeight(String var1) {
      Minecraft var2 = Minecraft.getMinecraft();
      ScaledResolution var3 = new ScaledResolution(var2);
      double var4 = (double)var3.getScaleFactor() / Math.pow((double)var3.getScaleFactor(), (double)2.0F) * (double)2.0F;
      return (float)((double)this.getTTFFontRenderer().getStringHeight(var1) * var4);
   }

   public exhibition.management.font.TTFFontRenderer getTTFFontRenderer() {
      Minecraft var1 = Minecraft.getMinecraft();
      int var2 = var1.gameSettings.guiScale;
      ScaledResolution var3 = new ScaledResolution(var1);
      double var4 = (double)var3.getScaleFactor() / Math.pow((double)var3.getScaleFactor(), (double)2.0F) * (double)2.0F;
      if (var4 != (double)1.0F) {
         switch (var2) {
            case 0 -> {
               return this.tTFFontRenderer_4;
            }
            case 1 -> {
               return this.tTFFontRenderer;
            }
            case 2 -> {
               return this.tTFFontRenderer_2;
            }
            case 3 -> {
               return this.tTFFontRenderer_3;
            }
         }
      }

      return this.tTFFontRenderer_2;
   }

   public exhibition.management.font.TTFFontRenderer getTTFFontRenderer_2() {
      return this.tTFFontRenderer_2;
   }
}
