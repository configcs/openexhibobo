package client.gui.component;

import client.util.FontRenderCollector;
import client.util.Render2D;
import client.util.TTFFontRenderer;
import client.util.TextDrawCommand;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.client.renderer.GlStateManager;

public final class RenderBatch {
   public RenderBatch() {
   }

   public static void processConsumer(Consumer var0) {
      ArrayList var2 = new ArrayList();
      FontRenderCollector var3 = new FontRenderCollector(var2);
      var0.accept(var3);
      if (!var2.isEmpty()) {
         GlStateManager.pushMatrix();
         GlStateManager.scale(0.5F, 0.5F, 0.5F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.enableTexture2D();
         TTFFontRenderer.resetColor();
         Render2D var4 = new Render2D();

         try {
            for(TextDrawCommand var6 : client.util.DecompilerRuntime.<TextDrawCommand>asIterable(var2)) {
               var6.tTFFontRenderer.renderString(var6.content, var6.x, var6.y, TTFFontRenderer.getGlyphPadding(), var6.color, var6.shadow, var6.smooth, var4);
            }
         } finally {
            var4.flush();
         }

         GlStateManager.bindTexture(0);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.popMatrix();
      }
   }
}
