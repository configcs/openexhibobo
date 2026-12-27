package client.gui;

import client.event.RenderGuiEvent;
import client.gui.component.HudElement;
import client.gui.component.RenderBatch;
import client.minecraft.MinecraftHolder;
import client.module.Module;
import client.module.hud.HudContext;
import client.util.ColorUtil;
import client.util.FontRenderCallback;
import client.util.Fonts;
import client.util.MathUtil;
import client.util.TTFFontRenderer;
import client.util.ThemeColors;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

public class HudElementsRenderer implements HudElement {
   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      ScaledResolution var5 = var3.scaledResolution;
      float[] var6 = new float[]{var3.colorOffset};
      boolean var7 = var3.arrayOnLeft;
      int[] var8 = new int[]{var7 ? 9 : 1};
      int var9 = ThemeColors.getThemeColor(var3.colorMode, var6[0], var8[0], var3.colorSpeed, true, 0);
      RenderBatch.processConsumer((java.lang.Object p0) -> HudElementsRenderer.lambda$render$0((client.module.hud.HudContext)null, 0, ((client.util.FontRenderCallback) p0)));
      if (var3.fontMode.equalsIgnoreCase("Minecraft")) {
         MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("A", (double)1.0F, (double)2.0F, var9);
         MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("stolfo", (double)7.3F, (double)2.0F, -1);
      }

      float var10 = MinecraftHolder.mc.currentScreen instanceof GuiChat ? 15.0F : 0.0F;
      float[] var11 = new float[]{(float)var5.getScaledHeight() - var10 - (float)(var3.fontMode.equalsIgnoreCase("Minecraft") ? MinecraftHolder.mc.fontRendererObj.FONT_HEIGHT : Fonts.INSTANCE.computeTTFFontRenderer(16).getFontHeight() + 2)};
      if (var3.fontMode.equalsIgnoreCase("Minecraft")) {
         if (var3.showCoords) {
            MinecraftHolder.mc.fontRendererObj.drawStringWithShadow(String.format("%d, %d, %d", (int)MinecraftHolder.mc.thePlayer.posX, (int)MinecraftHolder.mc.thePlayer.posY, (int)MinecraftHolder.mc.thePlayer.posZ), (double)1.0F, (double)var11[0], -1);
            var11[0] -= 10.0F;
            double var12 = Math.sqrt(Math.pow(MinecraftHolder.mc.thePlayer.posX - MinecraftHolder.mc.thePlayer.lastTickPosX, (double)2.0F) + Math.pow(MinecraftHolder.mc.thePlayer.posZ - MinecraftHolder.mc.thePlayer.lastTickPosZ, (double)2.0F)) * (double)20.0F;
            if (MinecraftHolder.mc.timer.timerSpeed > 1.0F) {
               var12 *= (double)MinecraftHolder.mc.timer.timerSpeed;
            }

            String var14 = String.format("%.2f blocks/sec", var12);
            MinecraftHolder.mc.fontRendererObj.drawStringWithShadow(var14, (double)1.0F, (double)var11[0], -1);
            var11[0] -= 10.0F;
         }

         if (var3.showFps) {
            MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("FPS: " + Minecraft.getDebugFPS(), (double)1.0F, (double)var11[0], -1);
            var11[0] -= 10.0F;
         }
      } else {
         RenderBatch.processConsumer((java.lang.Object p0) -> HudElementsRenderer.lambda$render$1((client.module.hud.HudContext)null, (float[])null, ((client.util.FontRenderCallback) p0)));
      }

      float[] var21 = new float[]{(float)var5.getScaledHeight() - var10 - (float)(var3.fontMode.equalsIgnoreCase("Minecraft") ? MinecraftHolder.mc.fontRendererObj.FONT_HEIGHT : Fonts.INSTANCE.computeTTFFontRenderer(16).getFontHeight() + 2)};
      if (var3.showInfo) {
         String var13 = Client.isBetaBuild() ? "Beta" : (Client.getAuthenticatedUser().getForumUsername().equals("Sunal") ? "Development" : "Release");
         String var10001 = Client.buildVersion;
         String var18 = Client.getAuthenticatedUser().getForumUsername();
         String var19 = var10001;
         String var24 = "§7" + var13 + " - §r" + var19 + "§7 - " + var18;
         float var15 = var3.fontMode.equalsIgnoreCase("Minecraft") ? (float)MinecraftHolder.mc.fontRendererObj.getStringWidthCached(var24) : Fonts.INSTANCE.computeTTFFontRenderer(16).getStringWidth(var24);
         if (var3.fontMode.equalsIgnoreCase("Minecraft")) {
            MinecraftHolder.mc.fontRendererObj.drawStringWithShadow(var24, (double)((float)var5.getScaledWidth() - var15), (double)var21[0], -1);
         } else {
            Fonts.INSTANCE.computeTTFFontRenderer(16).drawStringWithShadow(var24, (float)var5.getScaledWidth() - var15 - 2.0F, var21[0], -1);
         }

         var21[0] -= 10.0F;
      }

      if (var3.showPotion) {
         ArrayList var22 = new ArrayList();

         for(Object var28 : MinecraftHolder.mc.thePlayer.getActivePotionEffects()) {
            var22.add((PotionEffect)var28);
         }

         var22.sort(Comparator.comparingDouble(HudElementsRenderer::lambda$render$2));
         float[] var26 = new float[]{MinecraftHolder.mc.currentScreen instanceof GuiChat ? -26.0F : -11.0F};
         RenderBatch.processConsumer((java.lang.Object p0) -> HudElementsRenderer.lambda$render$3((java.util.List)null, (net.minecraft.client.gui.ScaledResolution)null, (float[])null, ((client.util.FontRenderCallback) p0)));
      }

      if (var3.showArrayList) {
         ArrayList var23 = new ArrayList();

         for(Module var17 : (Module[])Client.getModuleManager().getObjArray()) {
            if (var17.isEnabled() || var17.smoothValue.getPrimaryValue() != -100.0F) {
               var23.add(var17);
            }

            if (!var17.isEnabled() || var1.isModule(var17)) {
               var17.smoothValue.smoothTo(var7 ? (double)-100.0F : (double)(var5.getScaledWidth() + 5), (double)var17.smoothValue.getSecondaryValue(), (double)300.0F);
            }
         }

         var23.sort(Comparator.comparingDouble((java.lang.Object p0) -> HudElementsRenderer.lambda$render$4((client.module.hud.HudContext)null, ((client.module.Module) p0))));
         RenderBatch.processConsumer((java.lang.Object p0) -> HudElementsRenderer.lambda$render$5((java.util.List)null, (float[])null, (client.module.hud.HudContext)null, false, (net.minecraft.client.gui.ScaledResolution)null, (exhibition.module.impl.hud.HUD)null, (int[])null, ((client.util.FontRenderCallback) p0)));
      }

   }

   public static void lambda$render$5(List var0, float[] var1, HudContext var2, boolean var3, ScaledResolution var4, HUD var5, int[] var6, FontRenderCallback var7) {
      int var9 = 0;

      for(Module var11 : client.util.DecompilerRuntime.<Module>asIterable(var0)) {
         if (var1[0] > 255.0F) {
            var1[0] -= 255.0F;
         }

         String var10000 = var11.getMain().replaceAll("(?=[A-Z])", " ").trim();
         String var12 = var10000 + (var11.getText() == null && var2.showSuffix ? "" : " §7" + var11.getText());
         var10000 = (var2.showSuffix && var11.getText() != null) ? " §7" + var11.getText() : "";

         float var14 = var3 ? 3.0F : (float)var4.getScaledWidth() - Fonts.INSTANCE.computeTTFFontRenderer(16).getStringWidth(var12) - 0.5F;
         if (var11.isEnabled() && !var5.isModule(var11)) {
            if (var11.resetArrayListPosition) {
               var11.smoothValue.setVal_2((double)var6[0]);
               var11.resetArrayListPosition = false;
            }

            var11.smoothValue.smoothTo((double)var14, (double)var6[0], (double)300.0F);
         }

         int var15 = ThemeColors.getThemeColor(var2.colorMode, var1[0], var6[0], var2.colorSpeed, true, var9);
         double var19 = (double)Fonts.INSTANCE.computeTTFFontRenderer(16).getStringWidth(var12);
         var7.drawTextWithShadow(Fonts.INSTANCE.computeTTFFontRenderer(16), var12, var11.smoothValue.getPrimaryValue() - 1.0F, (float)((double)var11.smoothValue.getSecondaryValue() + (double)1.5F), var15);
         if (var11.isEnabled() && !var5.isModule(var11)) {
            var1[0] += 9.0F;
            var6[0] += 9;
            ++var9;
         }
      }

   }

   public static double lambda$render$4(HudContext var0, Module var1) {
      TTFFontRenderer var10000 = Fonts.INSTANCE.computeTTFFontRenderer(16);
      String var10001 = var1.getMain().replaceAll("(?=[A-Z])", " ").trim();
      return -MathUtil.roundToMultiple((double)var10000.getStringWidth(var10001 + (var1.getText() == null && var0.showSuffix ? "" : " §7" + var1.getText())), (double)0.5F);
   }

   public static void lambda$render$3(List var0, ScaledResolution var1, float[] var2, FontRenderCallback var3) {
      for(PotionEffect var6 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var0)) {
         Potion var7 = Potion.potionTypes[var6.getPotionID()];
         String var8 = I18n.format(var7.getName(), new Object[0]);
         String var9 = "";
         if (var6.getAmplifier() == 1) {
            var8 = var8 + "§7 2";
         } else if (var6.getAmplifier() == 2) {
            var8 = var8 + "§7 3";
         } else if (var6.getAmplifier() == 3) {
            var8 = var8 + "§7 4";
         }

         var8 = var8 + "§7 -";
         if (var6.getDuration() < 600 && var6.getDuration() > 300) {
            var9 = var9 + "§6 " + Potion.getDurationString(var6);
         } else if (var6.getDuration() < 300) {
            var9 = var9 + "§c " + Potion.getDurationString(var6);
         } else if (var6.getDuration() > 600) {
            var9 = var9 + "§7 " + Potion.getDurationString(var6);
         }

         GlStateManager.pushMatrix();
         GlStateManager.scale((double)0.5F, (double)0.5F, (double)0.5F);
         int var10 = var7.getStatusIconIndex();
         int var11 = var10 % 8 * 18;
         int var12 = 198 + var10 / 8 * 18;
         MinecraftHolder.mc.getTextureManager().bindTexture(new ResourceLocation("textures/gui/container/inventory.png"));
         Gui.s(((float)var1.getScaledWidth() - Fonts.INSTANCE.computeTTFFontRenderer(16).getStringWidth(var8 + var9) - 12.0F) / 0.5F, ((float)(var1.getScaledHeight() - 8) + var2[0]) / 0.5F, (float)var11, (float)var12, 18.0F, 18.0F, 256.0F, 256.0F);
         GlStateManager.popMatrix();
         Color var13 = new Color(var7.R());
         var3.drawTextWithShadow(Fonts.INSTANCE.computeTTFFontRenderer(16), var8, (float)var1.getScaledWidth() - Fonts.INSTANCE.computeTTFFontRenderer(16).getStringWidth(var8 + var9) - 2.0F, (float)var1.getScaledHeight() - 6.5F + var2[0], ColorUtil.toArgb(var13.getRed(), var13.getGreen(), var13.getBlue()));
         var3.drawTextWithShadow(Fonts.INSTANCE.computeTTFFontRenderer(16), var9, (float)var1.getScaledWidth() - Fonts.INSTANCE.computeTTFFontRenderer(16).getStringWidth(var9) - 2.0F, (float)var1.getScaledHeight() - 6.5F + var2[0], -1);
         var2[0] -= 9.0F;
      }

   }

   public static double lambda$render$2(PotionEffect var0) {
      return (double)(-Fonts.INSTANCE.computeTTFFontRenderer(16).getStringWidth(I18n.format(Potion.potionTypes[var0.getPotionID()].getName(), new Object[0])));
   }

   public static void lambda$render$1(HudContext var0, float[] var1, FontRenderCallback var2) {
      if (var0.showCoords) {
         var2.drawTextWithShadow(Fonts.INSTANCE.computeTTFFontRenderer(16), String.format("%d, %d, %d", (int)MinecraftHolder.mc.thePlayer.posX, (int)MinecraftHolder.mc.thePlayer.posY, (int)MinecraftHolder.mc.thePlayer.posZ), 1.0F, var1[0], -1);
         var1[0] -= 8.5F;
         double var3 = Math.sqrt(Math.pow(MinecraftHolder.mc.thePlayer.posX - MinecraftHolder.mc.thePlayer.lastTickPosX, (double)2.0F) + Math.pow(MinecraftHolder.mc.thePlayer.posZ - MinecraftHolder.mc.thePlayer.lastTickPosZ, (double)2.0F)) * (double)20.0F;
         if (MinecraftHolder.mc.timer.timerSpeed > 1.0F) {
            var3 *= (double)MinecraftHolder.mc.timer.timerSpeed;
         }

         String var5 = String.format("%.2f blocks/sec", var3);
         var2.drawTextWithShadow(Fonts.INSTANCE.computeTTFFontRenderer(16), var5, 1.0F, var1[0], -1);
         var1[0] -= 8.5F;
      }

      if (var0.showFps) {
         var2.drawTextWithShadow(Fonts.INSTANCE.computeTTFFontRenderer(16), "FPS: " + Minecraft.getDebugFPS(), 1.0F, var1[0], -1);
         var1[0] -= 8.5F;
      }

   }

   public static void lambda$render$0(HudContext var0, int var1, FontRenderCallback var2) {
      if (!var0.fontMode.equalsIgnoreCase("Minecraft")) {
         var2.drawTextWithShadow(Fonts.INSTANCE.computeTTFFontRenderer(16), "stolfo", 6.3F, 2.0F, -1);
         var2.drawTextWithShadow(Fonts.INSTANCE.computeTTFFontRenderer(16), "A", 1.0F, 2.0F, var1);
      }

   }
}
