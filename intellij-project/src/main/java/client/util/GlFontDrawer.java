package client.util;

import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public final class GlFontDrawer implements Render2DBackend {
   final TTFFontRenderer tTFFontRenderer;

   public GlFontDrawer(TTFFontRenderer var1) {
      this.tTFFontRenderer = var1;
   }

   public void bindTexture(int var1, boolean var2) {
      GlStateManager.bindTexture(var1);
      TTFFontRenderer.setTextureFilter(var2);
   }

   public void setColor(float var1, float var2, float var3, float var4) {
      GlStateManager.color(var1, var2, var3, var4);
   }

   public void drawTexturedRect(double var1, double var3, float var5, float var6, float var7, float var8, float var9, float var10) {
      GL11.glBegin(4);
      this.tTFFontRenderer.drawTexturedQuad((float)var1, (float)var3, var5, var6, var7, var8, var9, var10);
      GL11.glEnd();
   }

   public void drawLine(double var1, double var3, double var5, double var7) {
      this.tTFFontRenderer.drawLine(var1, var3, var5, var7);
   }

   public void flush() {
   }
}
