package client.gui;

import client.gui.component.ImGuiModulePanel;
import java.io.IOException;
import java.util.Objects;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.shader.Framebuffer;

public class ImGuiScreen extends GuiScreen {
   public ImGuiModulePanel imGuiModulePanel;

   public void drawScreen(int var1, int var2, float var3) {
      if (ImGuiManager.isInitialized()) {
         if (this.imGuiModulePanel == null) {
            this.imGuiModulePanel = new ImGuiModulePanel();
         }

         ImGuiModulePanel var10000 = this.imGuiModulePanel;
         Objects.requireNonNull(var10000);
         ImGuiManager.processImGuiRenderCallback(() -> var10000.render());
         Framebuffer var4 = this.mc.getFramebuffer();
         float var5 = this.mc.timer.renderPartialTicks;
         ImGuiManager.renderFrame(var4, var5);
      }
   }

   public void handleMouseInput() throws IOException {
      ImGuiManager.handleMouseWheel();
      super.handleMouseInput();
   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (var2 == 1) {
         super.keyTyped(var1, var2);
      } else {
         ImGuiManager.addInputCharacter(var1);
      }
   }
}
