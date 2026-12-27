package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderGuiEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.PlayerFramebufferRenderer;

public class TestRearCamera extends Module {
   public PlayerFramebufferRenderer playerFramebufferRenderer;
   public static final String ERROR_MESSAGE = "Frame buffer isn't updated";

   public TestRearCamera(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return Category.category_7;
   }

   public void onEnable() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         this.playerFramebufferRenderer = new PlayerFramebufferRenderer();
      } else {
         this.toggle();
      }
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class}
   )
   public void onEvent(Event var1) {
      if (this.playerFramebufferRenderer != null) {
         if (this.playerFramebufferRenderer.isReady()) {
            this.playerFramebufferRenderer.renderFramebuffer((double)100.0F, (double)100.0F, (double)300.0F, (double)200.0F);
         } else {
            mc.fontRendererObj.drawStringWithShadow("Frame buffer isn't updated", (double)100.0F, (double)100.0F, -1);
         }

      }
   }
}
