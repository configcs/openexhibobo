package client.gui;

import exhibition.Client;
import java.util.Objects;
import net.minecraft.client.shader.Framebuffer;

public class ImGuiManager {
   public static ImGuiLwjglHost imGuiLwjglHost;
   public static boolean initialized;

   public static boolean isInitialized() {
      return initialized;
   }

   public static void init() {
      if (Client.isArmLinux()) {
         System.out.println("[Exhibition] ImGui disabled on Linux ARM64.");
         initialized = false;
      } else {
         try {
            imGuiLwjglHost = new ImGuiLwjglHost();
            imGuiLwjglHost.init();
            initialized = true;
         } catch (UnsatisfiedLinkError | ExceptionInInitializerError | NoClassDefFoundError var1) {
            imGuiLwjglHost = null;
            initialized = false;
            System.err.println("[Exhibition] ImGui unavailable: " + ((LinkageError)var1).getMessage());
         } catch (Exception var2) {
            imGuiLwjglHost = null;
            initialized = false;
            System.err.println("[Exhibition] ImGui init failed: " + var2.getMessage());
            var2.printStackTrace();
         }

      }
   }

   public static void processImGuiRenderCallback(ImGuiRenderCallback var0) {
      if (initialized && imGuiLwjglHost != null) {
         ImGuiLwjglHost var10000 = imGuiLwjglHost;
         Objects.requireNonNull(var0);
         var10000.processRunnable(var0::render);
      }
   }

   public static void addInputCharacter(int var0) {
      if (initialized && imGuiLwjglHost != null) {
         imGuiLwjglHost.addInputCharacter(var0);
      }
   }

   public static void handleMouseWheel() {
      if (initialized && imGuiLwjglHost != null) {
         imGuiLwjglHost.handleMouseWheel();
      }
   }

   public static void renderFrame(Framebuffer var0, float var1) {
      if (initialized && imGuiLwjglHost != null) {
         imGuiLwjglHost.renderFrame(var0, var1);
      }
   }
}
