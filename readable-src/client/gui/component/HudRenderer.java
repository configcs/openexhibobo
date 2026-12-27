package client.gui.component;

import client.event.RenderGuiEvent;
import client.minecraft.MinecraftHolder;
import client.module.Module;
import client.module.hud.HudContext;
import client.util.FontRenderCallback;
import client.util.Fonts;
import client.util.MathUtil;
import client.util.RenderUtil;
import client.util.TTFFontRenderer;
import client.util.ThemeColors;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;

public class HudRenderer implements HudElement {
   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      ScaledResolution var5 = var3.scaledResolution;
      float[] var6 = new float[]{var3.colorOffset};
      boolean var7 = var3.arrayOnLeft;
      int[] var8 = new int[]{var3.arrayOnLeft ? 18 : 3};
      String var9 = "Exhibobo";
      RenderUtil.drawRectImmediate((double)0.0F, (double)0.0F, (double)44.0F, (double)12.5F, 1426063360);
      RenderUtil.drawRectImmediate((double)44.0F, (double)0.0F, (double)45.0F, (double)12.5F, ThemeColors.getThemeColor(var3.colorMode, var6[0], var8[0], var3.colorSpeed, true, 0));
      RenderBatch.processConsumer((java.lang.Object p0) -> HudRenderer.lambda$render$0((java.lang.String)null, ((client.util.FontRenderCallback) p0)));
      if (var3.showArrayList) {
         ArrayList var10 = new ArrayList();

         for(Module var14 : (Module[])Client.getModuleManager().getObjArray()) {
            if (var14.isEnabled() || var14.smoothValue.getPrimaryValue() != -100.0F) {
               var10.add(var14);
            }

            if (!var14.isEnabled() || var1.isModule(var14)) {
               var14.smoothValue.transitionTo(var7 ? (double)-100.0F : (double)(var5.getScaledWidth() + 5), (double)var14.smoothValue.getSecondaryValue(), 0.35F);
            }
         }

         var10.sort(Comparator.comparingDouble((java.lang.Object p0) -> HudRenderer.lambda$render$1((client.module.hud.HudContext)null, ((client.module.Module) p0))));
         RenderBatch.processConsumer((java.lang.Object p0) -> HudRenderer.lambda$render$2((java.util.List)null, (float[])null, (client.module.hud.HudContext)null, false, (net.minecraft.client.gui.ScaledResolution)null, (exhibition.module.impl.hud.HUD)null, (int[])null, ((client.util.FontRenderCallback) p0)));
      }

      if (var3.showCoords) {
         boolean var20 = MinecraftHolder.mc.currentScreen instanceof GuiChat;
         String var21 = String.format("%d %d %d", (int)MinecraftHolder.mc.thePlayer.posX, (int)MinecraftHolder.mc.thePlayer.posY, (int)MinecraftHolder.mc.thePlayer.posZ);
         double var22 = Math.sqrt(Math.pow(MinecraftHolder.mc.thePlayer.posX - MinecraftHolder.mc.thePlayer.lastTickPosX, (double)2.0F) + Math.pow(MinecraftHolder.mc.thePlayer.posZ - MinecraftHolder.mc.thePlayer.lastTickPosZ, (double)2.0F)) * (double)20.0F;
         if (MinecraftHolder.mc.timer.timerSpeed > 1.0F) {
            var22 *= (double)MinecraftHolder.mc.timer.timerSpeed;
         }

         String var23 = String.format("%.2f", var22);
         String var15 = "XYZ: ";
         String var16 = "b/s: ";
         String var17 = "FPS: ";
         float var18 = Fonts.CALIBRI.computeTTFFontRenderer(20).getStringWidth(var16);
         int var19 = ThemeColors.getThemeColor(var3.colorMode, var6[0], var8[0], var3.colorSpeed, true, 0);
         RenderBatch.processConsumer((java.lang.Object p0) -> HudRenderer.lambda$render$3((java.lang.String)null, (net.minecraft.client.gui.ScaledResolution)null, false, 0, (java.lang.String)null, 0, (java.lang.String)null, ((client.util.FontRenderCallback) p0)));
      }

   }

   public static void lambda$render$3(String var0, ScaledResolution var1, boolean var2, int var3, String var4, float var5, String var6, FontRenderCallback var7) {
      var7.drawTextWithShadow(Fonts.CALIBRI.computeTTFFontRenderer(20), var0, 3.0F, (float)(var1.getScaledHeight() - (var2 ? 25 : 8)), var3);
      var7.drawTextWithShadow(Fonts.CALIBRI.computeTTFFontRenderer(20), var4, 3.0F + var5, (float)(var1.getScaledHeight() - (var2 ? 25 : 8)), -5592406);
      var7.drawTextWithShadow(Fonts.CALIBRI.computeTTFFontRenderer(20), var6, 3.0F, (float)(var1.getScaledHeight() - (var2 ? 25 : 8) - 10), var3);
      var7.drawTextWithShadow(Fonts.CALIBRI.computeTTFFontRenderer(20), String.valueOf(Minecraft.getDebugFPS()), 3.0F + var5, (float)(var1.getScaledHeight() - (var2 ? 25 : 8) - 10), -5592406);
   }

   public static void lambda$render$2(List var0, float[] var1, HudContext var2, boolean var3, ScaledResolution var4, HUD var5, int[] var6, FontRenderCallback var7) {
      int var9 = 0;

      for(Module var11 : client.util.DecompilerRuntime.<Module>asIterable(var0)) {
         if (var1[0] > 255.0F) {
            var1[0] -= 255.0F;
         }

         String var12 = var2.showSuffix && var11.getText() != null ? " §7" + var11.getText() : "";
         float var10000;
         if (var3) {
            var10000 = 3.0F;
         } else {
            var10000 = (float)var4.getScaledWidth();
            TTFFontRenderer var10001 = Fonts.CALIBRI.computeTTFFontRenderer(20);
            String var10002 = var11.getMain();
            var10000 = var10000 - var10001.getStringWidth(var10002 + var12) - 2.5F;
         }

         float var13 = var10000;
         if (var11.isEnabled() && !var5.isModule(var11)) {
            if (var11.resetArrayListPosition) {
               var11.smoothValue.setVal_2((double)var6[0]);
               var11.resetArrayListPosition = false;
            }

            var11.smoothValue.transitionTo((double)var13, (double)var6[0], 0.35F);
         }

         int var14 = ThemeColors.getThemeColor(var2.colorMode, var1[0], var6[0], var2.colorSpeed, true, var9);
         double var15 = (double)Fonts.CALIBRI.computeTTFFontRenderer(20).getStringWidth(var2.showSuffix && var11.getText() != null ? var11.getMain() + " " + var11.getText() : var11.getMain());
         if (var3) {
            RenderUtil.drawRectImmediate((double)(var11.smoothValue.getPrimaryValue() - 3.0F), (double)var11.smoothValue.getSecondaryValue() - (double)2.5F, var15 + (double)var11.smoothValue.getPrimaryValue() + (double)1.5F, (double)var11.smoothValue.getSecondaryValue() + (double)8.5F, 1426063360);
            RenderUtil.drawRectImmediate(var15 + (double)var11.smoothValue.getPrimaryValue() + (double)1.5F, (double)var11.smoothValue.getSecondaryValue() - (double)2.5F, var15 + (double)var11.smoothValue.getPrimaryValue() + (double)2.5F, (double)var11.smoothValue.getSecondaryValue() + (double)8.5F, var14);
         } else {
            RenderUtil.drawRectImmediate((double)var11.smoothValue.getPrimaryValue() - (double)2.5F, (double)var11.smoothValue.getSecondaryValue() - (double)2.5F, (double)var11.smoothValue.getPrimaryValue() - (double)3.5F, (double)var11.smoothValue.getSecondaryValue() + (double)8.5F, var14);
            RenderUtil.drawRectImmediate((double)(var11.smoothValue.getPrimaryValue() - 3.0F), (double)var11.smoothValue.getSecondaryValue() - (double)2.5F, var15 + (double)var11.smoothValue.getPrimaryValue() + (double)1.5F, (double)var11.smoothValue.getSecondaryValue() + (double)8.5F, 1426063360);
         }

         var7.drawTextWithShadow(Fonts.CALIBRI.computeTTFFontRenderer(20).getTTFFontRenderer(), var11.getMain() + var12, var11.smoothValue.getPrimaryValue() - 1.0F, (float)((double)var11.smoothValue.getSecondaryValue() + (double)1.5F), var14);
         if (var11.isEnabled() && !var5.isModule(var11)) {
            var1[0] += 9.0F;
            var6[0] += 11;
            ++var9;
         }
      }

   }

   public static double lambda$render$1(HudContext var0, Module var1) {
      return -MathUtil.roundToMultiple((double)Fonts.CALIBRI.computeTTFFontRenderer(20).getStringWidth(var0.showSuffix && var1.getText() != null ? var1.getMain() + " " + var1.getText() : var1.getMain()), (double)0.5F);
   }

   public static void lambda$render$0(String var0, FontRenderCallback var1) {
      var1.drawTextWithShadow(Fonts.CALIBRI.computeTTFFontRenderer(20).getTTFFontRenderer(), var0, 2.0F, 5.0F, -1);
   }
}
