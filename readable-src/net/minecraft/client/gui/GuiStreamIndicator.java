package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class GuiStreamIndicator {
   public static final ResourceLocation locationStreamIndicator;
   public final Minecraft mc;
   public float streamAlpha = 1.0F;
   public int streamAlphaDelta = 1;
   public static final long a;

   public GuiStreamIndicator(Minecraft var1) {
      this.mc = var1;
   }

   public void render(int var1, int var2) {
      if (this.mc.getTwitchStream().isBroadcasting()) {
         GlStateManager.enableBlend();
         int var3 = this.mc.getTwitchStream().getViewerCount();
         if (var3 > 0) {
            String var4 = "" + var3;
            int var5 = this.mc.fontRendererObj.getStringWidthCached(var4);
            boolean var6 = true;
            int var7 = var1 - var5 - 1;
            int var8 = var2 + 20 - 1;
            int var9 = var2 + 20 + this.mc.fontRendererObj.FONT_HEIGHT - 1;
            GlStateManager.disableTexture2D();
            Tessellator var10 = Tessellator.getInstance();
            WorldRenderer var11 = var10.getWorldRenderer();
            GlStateManager.color(0.0F, 0.0F, 0.0F, (0.65F + 0.35000002F * this.streamAlpha) / 2.0F);
            var11.begin(7, DefaultVertexFormats.POSITION);
            var11.pos((double)var7, (double)var9, (double)0.0F).w();
            var11.pos((double)var1, (double)var9, (double)0.0F).w();
            var11.pos((double)var1, (double)var8, (double)0.0F).w();
            var11.pos((double)var7, (double)var8, (double)0.0F).w();
            var10.draw();
            GlStateManager.enableTexture2D();
            this.mc.fontRendererObj.drawStringWithShadow(var4, (float)(var1 - var5), (float)(var2 + 20), (int)a);
         }

         this.render(var1, var2, this.D(), 0);
         this.render(var1, var2, this.R(), 17);
      }

   }

   public void render(int var1, int var2, int var3, int var4) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.65F + 0.35000002F * this.streamAlpha);
      this.mc.getTextureManager().bindTexture(locationStreamIndicator);
      float var5 = 150.0F;
      float var6 = 0.0F;
      float var7 = (float)var3 * 0.015625F;
      float var8 = 1.0F;
      float var9 = (float)(var3 + 16) * 0.015625F;
      Tessellator var10 = Tessellator.getInstance();
      WorldRenderer var11 = var10.getWorldRenderer();
      var11.begin(7, DefaultVertexFormats.POSITION_TEX);
      var11.pos((double)(var1 - 16 - var4), (double)(var2 + 16), (double)var5).tex((double)var6, (double)var9).w();
      var11.pos((double)(var1 - var4), (double)(var2 + 16), (double)var5).tex((double)var8, (double)var9).w();
      var11.pos((double)(var1 - var4), (double)(var2 + 0), (double)var5).tex((double)var8, (double)var7).w();
      var11.pos((double)(var1 - 16 - var4), (double)(var2 + 0), (double)var5).tex((double)var6, (double)var7).w();
      var10.draw();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public int D() {
      return this.mc.getTwitchStream().isPaused() ? 16 : 0;
   }

   public int R() {
      return this.mc.getTwitchStream().isMicrophoneMuted() ? 48 : 32;
   }

   public void updateStreamAlpha() {
      if (this.mc.getTwitchStream().isBroadcasting()) {
         this.streamAlpha += 0.025F * (float)this.streamAlphaDelta;
         if (this.streamAlpha < 0.0F) {
            this.streamAlphaDelta *= -1;
            this.streamAlpha = 0.0F;
         } else if (this.streamAlpha > 1.0F) {
            this.streamAlphaDelta *= -1;
            this.streamAlpha = 1.0F;
         }
      } else {
         this.streamAlpha = 1.0F;
         this.streamAlphaDelta = 1;
      }

   }

   static {
      String var2 = "textures/gui/stream_indicator.png";
      a = 7901623820354584575L;
      locationStreamIndicator = new ResourceLocation(var2);
   }
}
