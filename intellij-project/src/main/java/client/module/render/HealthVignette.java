package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render2DEvent;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public class HealthVignette extends Module {
   public HealthVignette(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {Render2DEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.gameSettings.thirdPersonView == 0) {
         GlStateManager.disableDepth();
         GlStateManager.depthMask(false);
         GlStateManager.tryBlendFuncSeparate(0, 769, 1, 0);
         int var3 = (int)(mc.thePlayer.getHealth() / mc.thePlayer.getMaxHealth() * 100.0F);
         if (var3 <= 10) {
            GL11.glColor4f(0.0F, 1.0F, 1.0F, 1.0F);
         } else if (var3 <= 20) {
            GL11.glColor4f(0.0F, 0.8F, 0.8F, 1.0F);
         } else if (var3 <= 50) {
            GL11.glColor4f(0.0F, 0.5F, 0.5F, 1.0F);
         } else {
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.0F);
         }

         ScaledResolution var4 = new ScaledResolution(mc);
         mc.getTextureManager().bindTexture(GuiIngame.vignetteTexPath);
         Tessellator var5 = Tessellator.getInstance();
         WorldRenderer var6 = var5.getWorldRenderer();
         var6.begin(7, DefaultVertexFormats.POSITION_TEX);
         var6.pos((double)0.0F, (double)var4.getScaledHeight(), (double)-90.0F).tex((double)0.0F, (double)1.0F).w();
         var6.pos((double)var4.getScaledWidth(), (double)var4.getScaledHeight(), (double)-90.0F).tex((double)1.0F, (double)1.0F).w();
         var6.pos((double)var4.getScaledWidth(), (double)0.0F, (double)-90.0F).tex((double)1.0F, (double)0.0F).w();
         var6.pos((double)0.0F, (double)0.0F, (double)-90.0F).tex((double)0.0F, (double)0.0F).w();
         var5.draw();
         GlStateManager.depthMask(true);
         GlStateManager.enableDepth();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      }
   }
}
