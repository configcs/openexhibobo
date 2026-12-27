package client.gui;

import client.util.ImGuiLwjgl2Backend;
import imgui.ImDrawData;
import imgui.ImGui;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.input.Mouse;

public final class ImGuiLwjglHost {
   public final ImGuiRenderer imGuiRenderer = new ImGuiRenderer();
   public final ImGuiLwjgl2Backend imGuiLwjgl2Backend = new ImGuiLwjgl2Backend();
   public final List renderCallbacks = new ArrayList();

   void init() {
      ImGui.createContext();
      this.imGuiLwjgl2Backend.init();
      this.imGuiRenderer.init();
      ImGui.init();
   }

   void processRunnable(Runnable var1) {
      this.renderCallbacks.add(var1);
   }

   void addInputCharacter(int var1) {
      this.imGuiLwjgl2Backend.addInputCharacter(var1);
   }

   void handleMouseWheel() {
      if (Mouse.getEventDWheel() != 0) {
         this.imGuiLwjgl2Backend.addMouseWheel((float)Mouse.getEventDWheel());
      }

   }

   void renderFrame(Framebuffer var1, float var2) {
      if (var2 <= 0.0F) {
         var2 = 0.1F;
      }

      this.imGuiLwjgl2Backend.newFrame((float)var1.framebufferWidth, (float)var1.framebufferHeight, var2);
      ImGui.newFrame();

      for(Runnable var5 : client.util.DecompilerRuntime.<Runnable>asIterable(this.renderCallbacks)) {
         var5.run();
      }

      this.renderCallbacks.clear();
      ImGui.render();
      this.imGuiRenderer.renderDrawData((ImDrawData)Objects.requireNonNull(ImGui.getDrawData()));
   }
}
