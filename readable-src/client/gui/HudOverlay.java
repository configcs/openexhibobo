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
import client.util.RenderUtil;
import client.util.ThemeColors;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class HudOverlay implements HudElement {
   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      ScaledResolution var5 = var3.scaledResolution;
      float[] var6 = new float[]{var3.colorOffset};
      int[] var7 = new int[]{3};
      int var8 = ThemeColors.getThemeColor(var3.colorMode, var6[0], var7[0], var3.colorSpeed, true, 0);
      RenderBatch.processConsumer((java.lang.Object p0) -> HudOverlay.lambda$render$0((client.module.hud.HudContext)null, 0, ((client.util.FontRenderCallback) p0)));
      if (var3.showArrayList) {
         RenderBatch.processConsumer((java.lang.Object p0) -> HudOverlay.lambda$render$3((exhibition.module.impl.hud.HUD)null, (float[])null, (client.module.hud.HudContext)null, (int[])null, (net.minecraft.client.gui.ScaledResolution)null, ((client.util.FontRenderCallback) p0)));
      }

      RenderUtil.drawRectImmediate((double)5.5F, (double)18.0F, (double)75.5F, (double)80.0F, -15001316);
      RenderUtil.drawRectImmediate((double)5.5F, (double)18.0F, (double)75.5F, (double)29.0F, var3.colorMode.equalsIgnoreCase("White") ? -14501777 : var8);
      RenderBatch.processConsumer((java.lang.Object p0) -> HudOverlay.lambda$render$4(((client.util.FontRenderCallback) p0)));
      String var9 = var3.showCoords ? String.format("XYZ: §7%d, %d, %d", (int)MinecraftHolder.mc.thePlayer.posX, (int)MinecraftHolder.mc.thePlayer.posY, (int)MinecraftHolder.mc.thePlayer.posZ) : "";
      String var10 = var3.showFps ? String.format("FPS: §7" + Minecraft.getDebugFPS()) : "";
      String var11 = var3.showTps ? String.format("TPS: §7" + Client.getTps()) : "";
      float[] var12 = new float[]{3.0F};
      boolean var13 = MinecraftHolder.mc.currentScreen instanceof GuiChat;
      RenderBatch.processConsumer((java.lang.Object p0) -> HudOverlay.lambda$render$5((java.lang.String)null, (float[])null, (net.minecraft.client.gui.ScaledResolution)null, false, (java.lang.String)null, (java.lang.String)null, ((client.util.FontRenderCallback) p0)));
      if (var3.showInfo) {
         String var10000 = Client.accountUid == -1 ? "§7Offline - §r" : String.format("§7%04d - §r", Client.accountUid);
         String var14 = var10000 + HUD.getProtocolVersion().replaceAll("\\.[^.]+$", "");
         Fonts.ROBOTO.computeTTFFontRenderer(17).drawStringWithShadow(var14, (float)var5.getScaledWidth() - Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(var14) - 3.0F, (float)(var5.getScaledHeight() - (var13 ? 25 : 10)), -1);
      }

      if (var3.showPotion) {
         ArrayList var17 = new ArrayList();

         for(Object var16 : MinecraftHolder.mc.thePlayer.getActivePotionEffects()) {
            var17.add((PotionEffect)var16);
         }

         var17.sort(Comparator.comparingDouble(HudOverlay::lambda$render$6));
         float[] var18 = new float[]{MinecraftHolder.mc.currentScreen instanceof GuiChat ? -26.0F : -11.0F};
         RenderBatch.processConsumer((java.lang.Object p0) -> HudOverlay.lambda$render$7((java.util.List)null, (net.minecraft.client.gui.ScaledResolution)null, (float[])null, ((client.util.FontRenderCallback) p0)));
      }

   }

   public static void lambda$render$7(List var0, ScaledResolution var1, float[] var2, FontRenderCallback var3) {
      for(PotionEffect var6 : client.util.DecompilerRuntime.<PotionEffect>asIterable(var0)) {
         Potion var7 = Potion.potionTypes[var6.getPotionID()];
         String var8 = I18n.format(var7.getName(), new Object[0]);
         String var9 = "";
         if (var6.getAmplifier() == 1) {
            var8 = var8 + " II";
         } else if (var6.getAmplifier() == 2) {
            var8 = var8 + " III";
         } else if (var6.getAmplifier() == 3) {
            var8 = var8 + " IV";
         }

         if (var6.getDuration() < 600 && var6.getDuration() > 300) {
            var9 = var9 + "§6 " + Potion.getDurationString(var6);
         } else if (var6.getDuration() < 300) {
            var9 = var9 + "§c " + Potion.getDurationString(var6);
         } else if (var6.getDuration() > 600) {
            var9 = var9 + "§7 " + Potion.getDurationString(var6);
         }

         Color var10 = new Color(var7.R());
         Fonts.ROBOTO.computeTTFFontRenderer(17).drawStringWithShadow(var8, (float)var1.getScaledWidth() - Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(var8 + var9) - 3.0F, (float)(var1.getScaledHeight() - 9) + var2[0], ColorUtil.toArgb(var10.getRed(), var10.getGreen(), var10.getBlue()));
         Fonts.ROBOTO.computeTTFFontRenderer(17).drawStringWithShadow(var9, (float)var1.getScaledWidth() - Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(var9) - 3.0F, (float)(var1.getScaledHeight() - 9) + var2[0], -1);
         var2[0] -= 9.0F;
      }

   }

   public static double lambda$render$6(PotionEffect var0) {
      return (double)(-Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(I18n.format(Potion.potionTypes[var0.getPotionID()].getName(), new Object[0])));
   }

   public static void lambda$render$5(String var0, float[] var1, ScaledResolution var2, boolean var3, String var4, String var5, FontRenderCallback var6) {
      var6.drawTextWithShadow(Fonts.ROBOTO.computeTTFFontRenderer(17), var0, var1[0], (float)(var2.getScaledHeight() - (var3 ? 25 : 10)), -1);
      var1[0] += Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(var0) + 5.0F;
      var6.drawTextWithShadow(Fonts.ROBOTO.computeTTFFontRenderer(17), var4, var1[0], (float)(var2.getScaledHeight() - (var3 ? 25 : 10)), -1);
      var1[0] += Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(var4) + 5.0F;
      var6.drawTextWithShadow(Fonts.ROBOTO.computeTTFFontRenderer(17), var5, var1[0], (float)(var2.getScaledHeight() - (var3 ? 25 : 10)), -1);
      var1[0] += Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(var5) + 5.0F;
   }

   public static void lambda$render$4(FontRenderCallback var0) {
      var0.drawPlainText(Fonts.ROBOTO.computeTTFFontRenderer(14), "Combat", 9.5F, 22.0F, -1);
      var0.drawPlainText(Fonts.ROBOTO.computeTTFFontRenderer(14), "Exploits", 9.5F, 32.0F, -1);
      var0.drawPlainText(Fonts.ROBOTO.computeTTFFontRenderer(14), "Move", 9.5F, 42.0F, -1);
      var0.drawPlainText(Fonts.ROBOTO.computeTTFFontRenderer(14), "Player", 9.5F, 52.0F, -1);
      var0.drawPlainText(Fonts.ROBOTO.computeTTFFontRenderer(14), "World", 9.5F, 62.0F, -1);
      var0.drawPlainText(Fonts.ROBOTO.computeTTFFontRenderer(14), "Render", 9.5F, 72.0F, -1);
   }

   public static void lambda$render$3(HUD var0, float[] var1, HudContext var2, int[] var3, ScaledResolution var4, FontRenderCallback var5) {
      List var7 = (List)Arrays.stream((Module[])Client.getModuleManager().getObjArray()).filter((java.lang.Object p0) -> HudOverlay.lambda$render$1((exhibition.module.impl.hud.HUD)null, ((client.module.Module) p0))).sorted(Comparator.comparingDouble(HudOverlay::lambda$render$2)).collect(Collectors.toList());
      int var8 = 0;

      for(Module var10 : client.util.DecompilerRuntime.<Module>asIterable(var7)) {
         if (var1[0] > 255.0F) {
            var1[0] -= 255.0F;
         }

         String var11 = var10.getMain().replaceAll("(?=[A-Z])", " ").trim();
         String var12 = var11 + (var10.getText() == null ? "" : " §7" + var10.getText());
         float var13 = Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(var12);
         int var14 = ThemeColors.getThemeColor(var2.colorMode, var1[0], var3[0], var2.colorSpeed, true, var8);
         var5.drawTextWithShadow(Fonts.ROBOTO.computeTTFFontRenderer(17), var12, (float)var4.getScaledWidth() - var13 - 3.0F, (float)var3[0], var14);
         var3[0] += 11;
         var1[0] += 9.0F;
         ++var8;
      }

   }

   public static double lambda$render$2(Module var0) {
      return (double)(-Fonts.ROBOTO.computeTTFFontRenderer(17).getStringWidth(var0.getText() != null ? var0.getMain().replaceAll("(?=[A-Z])", " ").trim() + " " + var0.getText() : var0.getMain().replaceAll("(?=[A-Z])", " ").trim()));
   }

   public static boolean lambda$render$1(HUD var0, Module var1) {
      return !var0.isModule(var1) && var1.isEnabled();
   }

   public static void lambda$render$0(HudContext var0, int var1, FontRenderCallback var2) {
      var2.drawTextWithShadow(Fonts.ROBOTO.computeTTFFontRenderer(16), "E§7xhibobo v1.6.9", 5.5F, 7.0F, var0.colorMode.equalsIgnoreCase("White") ? -14501777 : var1);
   }
}
