package client.gui;

import imgui.ImGuiViewport;
import imgui.callback.ImPlatformFuncViewport;
import org.lwjgl.opengl.GL11;

public class ImGuiViewportCallback extends ImPlatformFuncViewport {
   final ImGuiRenderer imGuiRenderer;

   ImGuiViewportCallback(ImGuiRenderer var1) {
      this.imGuiRenderer = var1;
   }

   public void accept(ImGuiViewport var1) {
      if (!var1.hasFlags(256)) {
         GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GL11.glClear(16384);
      }

      this.imGuiRenderer.renderDrawData(var1.getDrawData());
   }
}
