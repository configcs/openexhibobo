package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ChatUtil;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class CSGOTrollOverlay extends Module {
   public ResourceLocation resource = new ResourceLocation("textures/fuckyouponei.png");

   public CSGOTrollOverlay(ModuleInfo var1) {
      super(var1);
   }

   public void onEnable() {
      if (mc.thePlayer != null) {
         ChatUtil.sendClientMessage("§c stupid hahahahahahahahahahahahahahahaha §dgay.");
      }

   }

   public void onDisable() {
      if (mc.thePlayer != null) {
         ChatUtil.sendClientMessage("§cquit asking for shit csgo features.");
      }

   }

   @EventSubscribe(
      x = {RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      RenderGuiEvent var2 = (RenderGuiEvent)var1.getEvent();
      mc.getTextureManager().bindTexture(this.resource);
      this.drawOverlayQuad((double)0.0F, (double)0.0F, 0.0F, 0.0F, (double)var2.getScaledResolution().getScaledWidth(), (double)var2.getScaledResolution().getScaledHeight(), 64.0F, 36.0F);
   }

   public void drawOverlayQuad(double var1, double var3, float var5, float var6, double var7, double var9, float var11, float var12) {
      float var13 = 1.0F / var11;
      float var14 = 1.0F / var12;
      Tessellator var15 = Tessellator.getInstance();
      WorldRenderer var16 = var15.getWorldRenderer();
      var16.begin(7, DefaultVertexFormats.POSITION_TEX);
      var16.pos(var1, var3 + var9, (double)0.0F).tex((double)(var5 * var13), (double)((var6 + (float)var9) * var14)).w();
      var16.pos(var1 + var7, var3 + var9, (double)0.0F).tex((double)((var5 + (float)var7) * var13), (double)((var6 + (float)var9) * var14)).w();
      var16.pos(var1 + var7, var3, (double)0.0F).tex((double)((var5 + (float)var7) * var13), (double)(var6 * var14)).w();
      var16.pos(var1, var3, (double)0.0F).tex((double)(var5 * var13), (double)(var6 * var14)).w();
      var15.draw();
   }
}
