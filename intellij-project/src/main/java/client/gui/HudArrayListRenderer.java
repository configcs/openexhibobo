package client.gui;

import client.event.RenderGuiEvent;
import client.gui.component.HudElement;
import client.module.Module;
import client.module.hud.HudContext;
import client.util.RenderUtil;
import client.util.ThemeColors;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public class HudArrayListRenderer implements HudElement {
   public static final long BACKGROUND_COLOR = -3106199300166647808L;

   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      Minecraft var5 = var3.mc;
      ScaledResolution var6 = var3.scaledResolution;
      Client.fontRenderer.drawStringWithShadow("§fVirtue §7(" + var3.currentTime + ")", (double)2.0F, (double)2.0F, var3.themeColor);
      if (var3.showArrayList) {
         int var7 = 2;

         for(Module var10 : client.util.DecompilerRuntime.<Module>asIterable((List)Arrays.stream((Module[])Client.getModuleManager().getObjArray()).filter(Module::isEnabled).filter((java.lang.Object p0) -> HudArrayListRenderer.lambda$render$0((exhibition.module.impl.hud.HUD)null, ((client.module.Module) p0))).sorted(Comparator.comparingDouble(HudArrayListRenderer::lambda$render$1)).collect(Collectors.toList()))) {
            if (var10.isEnabled()) {
               int var11 = ThemeColors.getIntForLegacyCategory(var10.getLegacyCategory());
               String var10000 = var10.getMain();
               String var12 = var10000 + (var10.getText() == null ? "" : " §7[" + var10.getText() + "]");
               float var13 = (float)Client.fontRenderer.getStringWidthCached(var12);
               Client.fontRenderer.drawStringWithShadow(var12, (double)((float)var6.getScaledWidth() - var13 - 2.0F), (double)var7, var11);
               var7 += 10;
            }
         }
      }

      byte var14 = 0;
      RenderUtil.drawRectImmediate((double)2.0F, (double)(var14 + 12), (double)55.0F, (double)(var14 + 15 + 56 + 12), (int)BACKGROUND_COLOR);
      RenderUtil.drawRectImmediate((double)3.0F, (double)(var14 + 13), (double)54.0F, (double)(var14 + 13 + 14), var3.themeColor);
      Client.fontRenderer.drawStringWithShadow("Combat", (double)(29.0F - (float)Client.fontRenderer.getStringWidthCached("Combat") / 2.0F), (double)(var14 + 16), -1);
      Client.fontRenderer.drawStringWithShadow("§7Render", 29.0F - (float)Client.fontRenderer.getStringWidthCached("Render") / 2.0F, (float)(var14 + 16 + 14), -1);
      Client.fontRenderer.drawStringWithShadow("§7Movement", 29.0F - (float)Client.fontRenderer.getStringWidthCached("Movement") / 2.0F, (float)(var14 + 16 + 28), -1);
      Client.fontRenderer.drawStringWithShadow("§7Player", 29.0F - (float)Client.fontRenderer.getStringWidthCached("Player") / 2.0F, (float)(var14 + 16 + 42), -1);
      Client.fontRenderer.drawStringWithShadow("§7World", 29.0F - (float)Client.fontRenderer.getStringWidthCached("World") / 2.0F, (float)(var14 + 16 + 56), -1);
      int var15 = 0;
      if (var3.showProtocol) {
         Client.fontRenderer.drawStringWithShadow("§7Ver: §f" + var3.protocolVersion, (double)3.0F, (double)(var14 + 85), -1);
         var15 += 10;
      }

      if (var3.showFps) {
         Client.fontRenderer.drawStringWithShadow("§7FPS: §f" + Minecraft.getDebugFPS(), (double)3.0F, (double)(var14 + 85 + var15), -1);
         var15 += 10;
      }

      if (var3.showPing) {
         Client.fontRenderer.drawStringWithShadow("§7Ping: §f" + var3.ping, (double)3.0F, (double)(var14 + 85 + var15), -1);
         var15 += 10;
      }

      if (var3.showTps) {
         Client.fontRenderer.drawStringWithShadow("§7TPS: §f" + Client.getTps(), (double)3.0F, (double)(var14 + 85 + var15), -1);
         var15 += 10;
      }

   }

   public static double lambda$render$1(Module var0) {
      return (double)(-Client.fontRenderer.getStringWidthCached(var0.getText() != null ? var0.getMain() + "[" + var0.getText() + "]" : var0.getMain()));
   }

   public static boolean lambda$render$0(HUD var0, Module var1) {
      return !var0.isModule(var1);
   }
}
