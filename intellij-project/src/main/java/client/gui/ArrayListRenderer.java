package client.gui;

import client.event.RenderGuiEvent;
import client.gui.component.HudElement;
import client.minecraft.MinecraftHolder;
import client.module.Module;
import client.module.hud.HudContext;
import client.util.ColorUtil;
import client.util.RenderUtil;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ArrayListRenderer implements HudElement {
   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      ScaledResolution var5 = var3.scaledResolution;
      String var6 = var3.clientName;
      if (var6 != null && MinecraftHolder.mc.thePlayer != null) {
         float var7 = MathHelper.wrapAngleTo180_float(MinecraftHolder.mc.thePlayer.rotationYaw + 22.5F) % 360.0F;
         String var8 = "N";
         if (var7 >= 0.0F && var7 < 45.0F) {
            var8 = "S";
         }

         if (var7 > 45.0F && var7 < 90.0F) {
            var8 = "SW";
         }

         if (var7 >= 90.0F && var7 < 135.0F) {
            var8 = "W";
         }

         if (var7 > 135.0F && var7 < 180.0F) {
            var8 = "NW";
         }

         if (var7 >= -180.0F && var7 < -135.0F) {
            var8 = "N";
         }

         if (var7 > -135.0F && var7 < -90.0F) {
            var8 = "NE";
         }

         if (var7 >= -90.0F && var7 < -45.0F) {
            var8 = "E";
         }

         if (var7 > -45.0F && var7 < 0.0F) {
            var8 = "SE";
         }

         var6 = var6 + "[" + var8 + "]";
         MinecraftHolder.mc.getTextureManager().bindTexture(var3.resource);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9729);
         GlStateManager.pushMatrix();
         GlStateManager.enableAlpha();
         GlStateManager.enableBlend();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         RenderUtil.drawTextureRect((double)1.0F, (double)2.0F, 0.0F, 0.0F, (double)24.0F, (double)24.0F, 24.0F, 24.0F);
         GlStateManager.disableBlend();
         GlStateManager.disableAlpha();
         GlStateManager.popMatrix();
      }

      if (var6 != null) {
         MinecraftHolder.mc.fontRendererObj.drawStringWithShadow(var6, (double)23.0F, (double)17.0F, var3.themeColor);
      }

      if (var3.showArrayList) {
         float var15 = var3.colorOffset;
         int var17 = 1;

         for(Module var11 : client.util.DecompilerRuntime.<Module>asIterable((List)Arrays.stream((Module[])Client.getModuleManager().getObjArray()).filter((java.lang.Object p0) -> ArrayListRenderer.lambda$render$0((exhibition.module.impl.hud.HUD)null, ((client.module.Module) p0))).sorted(Comparator.comparingDouble(ArrayListRenderer::lambda$render$1)).collect(Collectors.toList()))) {
            if (var15 > 255.0F) {
               var15 -= 255.0F;
            }

            String var10000 = var11.getMain();
            String var12 = var10000 + (var11.getText() == null ? "" : " §7- " + var11.getText());
            float var13 = (float)MinecraftHolder.mc.fontRendererObj.getStringWidthCached(var12);
            int var14 = MathHelper.hsvToRGB(var15 / 255.0F % 1.0F, 0.55F, 0.9F);
            MinecraftHolder.mc.fontRendererObj.drawStringWithShadow(var12, (double)((float)var5.getScaledWidth() - var13 - 1.0F), (double)var17, var14);
            var17 += 10;
            var15 += 9.0F;
         }
      }

      byte var16 = 16;
      RenderUtil.drawBorderedRect((double)2.0F, (double)(var16 + 12), (double)62.0F, (double)(var16 + 74), (double)1.0F, ColorUtil.grayscale(0, 150), ColorUtil.grayscale(0, 200));
      RenderUtil.drawRectImmediate((double)3.0F, (double)(var16 + 13), (double)61.0F, (double)(var16 + 25), var3.themeColor);
      MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("Combat", (double)8.0F, (double)(var16 + 15), -1);
      MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("§7Render", 6.0F, (float)(var16 + 27), -1);
      MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("§7Movement", 6.0F, (float)(var16 + 39), -1);
      MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("§7Player", 6.0F, (float)(var16 + 51), -1);
      MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("§7World", 6.0F, (float)(var16 + 63), -1);
      int var18 = 0;
      if (var3.showProtocol) {
         MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("§7Ver: §f" + var3.protocolVersion, (double)3.0F, (double)(var16 + 77), -1);
         var18 += 10;
      }

      if (var3.showFps) {
         MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("§7FPS: §f" + Minecraft.getDebugFPS(), (double)2.0F, (double)(var16 + 77 + var18), -1);
         var18 += 10;
      }

      if (var3.showPing) {
         MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("§7Ping: §f" + var3.ping, (double)2.0F, (double)(var16 + 77 + var18), -1);
         var18 += 10;
      }

      if (var3.showTps) {
         MinecraftHolder.mc.fontRendererObj.drawStringWithShadow("§7TPS: §f" + Client.getTps(), (double)2.0F, (double)(var16 + 77 + var18), -1);
         var18 += 10;
      }

   }

   public static double lambda$render$1(Module var0) {
      return (double)(-MinecraftHolder.mc.fontRendererObj.getStringWidthCached(var0.getText() != null ? var0.getMain() + " - " + var0.getText() : var0.getMain()));
   }

   public static boolean lambda$render$0(HUD var0, Module var1) {
      return !var0.isModule(var1) && var1.isEnabled();
   }
}
