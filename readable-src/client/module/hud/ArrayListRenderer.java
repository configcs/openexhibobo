package client.module.hud;

import client.event.RenderGuiEvent;
import client.gui.component.HudElement;
import client.module.Module;
import client.util.RenderUtil;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import java.awt.Color;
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
   public static final String PREFIX = "§7 ";

   public void render(HUD var1, RenderGuiEvent var2, HudContext var3) {
      Minecraft var5 = var3.mc;
      ScaledResolution var6 = var3.scaledResolution;
      int var7 = MathHelper.hsvToRGB(var3.colorOffset / 255.0F % 1.0F, 0.55F, 0.9F);
      Color var8 = new Color(var7);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      var5.getTextureManager().bindTexture(var3.resource_2);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10241, 9729);
      GlStateManager.color((float)var8.getRed() / 255.0F, (float)var8.getGreen() / 255.0F, (float)var8.getBlue() / 255.0F, 1.0F);
      RenderUtil.drawTextureRect((double)(var6.getScaledWidth() - 59 - 24), (double)3.0F, 0.0F, 0.0F, (double)54.0F, (double)15.0F, 54.0F, 15.0F);
      GL11.glEnable(2881);
      GL11.glHint(3155, 4354);
      var5.getTextureManager().bindTexture(var3.resource_3);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 10241, 9729);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      RenderUtil.drawTextureRect((double)(var6.getScaledWidth() - 25 - 3), (double)2.0F, 0.0F, 0.0F, (double)25.0F, (double)17.0F, 25.0F, 17.0F);
      GL11.glDisable(2881);
      GlStateManager.disableBlend();
      GlStateManager.pushMatrix();
      GlStateManager.enableAlpha();
      GlStateManager.enableBlend();
      GlStateManager.disableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.popMatrix();
      if (var3.showArrayList) {
         float var9 = var3.colorOffset;
         int var10 = 20;

         for(Module var13 : client.util.DecompilerRuntime.<Module>asIterable((List)Arrays.stream((Module[])Client.getModuleManager().getObjArray()).filter((java.lang.Object p0) -> ArrayListRenderer.lambda$render$0((exhibition.module.impl.hud.HUD)null, ((client.module.Module) p0))).sorted(Comparator.comparing(Module::getMain)).collect(Collectors.toList()))) {
            if (var9 > 255.0F) {
               var9 -= 255.0F;
            }

            String var10000 = var13.getMain();
            String var14 = var10000 + (var13.getText() == null ? "" : "§7 " + var13.getText());
            float var15 = (float)var5.fontRendererObj.getStringWidthCached(var14);
            int var16 = MathHelper.hsvToRGB(var9 / 255.0F % 1.0F, 0.55F, 0.9F);
            var5.fontRendererObj.drawStringWithShadow(var14, (double)((float)var6.getScaledWidth() - var15 - 1.0F), (double)var10, var16);
            var10 += 10;
            var9 += 9.0F;
         }
      }

   }

   public static boolean lambda$render$0(HUD var0, Module var1) {
      return !var0.isModule(var1) && var1.isEnabled();
   }
}
