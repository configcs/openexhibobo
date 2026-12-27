package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.gui.component.RenderBatch;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.FontRenderCallback;
import client.util.Fonts;
import client.util.PostProcessHelper;
import client.util.RenderUtil;

public class RenderTest extends Module {
   public static final long TEXT_COLOR = 1206965550536777952L;

   public RenderTest(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return super.getCategory();
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      RenderBatch.processConsumer((java.lang.Object p0) -> RenderTest.lambda$onEvent$0(((client.util.FontRenderCallback) p0)));
      PostProcessHelper.withGlow(RenderTest::lambda$onEvent$1, 5, 1);
   }

   public static void lambda$onEvent$1() {
      RenderUtil.drawRectImmediate((double)100.0F, (double)100.0F, (double)200.0F, (double)200.0F, -1);
   }

   public static void lambda$onEvent$0(FontRenderCallback var0) {
      var0.drawTextWithShadow(Fonts.TENACITY.computeTTFFontRenderer(18), "§aHello", 4.0F, 4.0F, -1);
      var0.drawPlainText(Fonts.RUBIK.computeTTFFontRenderer(13), "line2", 4.0F, 24.0F, (int)TEXT_COLOR);
   }
}
