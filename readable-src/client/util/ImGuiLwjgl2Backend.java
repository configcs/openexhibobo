package client.util;

import client.gui.ImGuiClipboardSupplier;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.ImGuiPlatformIO;
import imgui.ImGuiViewport;
import imgui.ImVec2;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class ImGuiLwjgl2Backend {
   public final long[] timeArray = new long[512];
   public final ImVec2 imVec2 = new ImVec2();
   public boolean monitorsDirty = true;
   public boolean lastFocused = false;
   public final int[] valueArray = new int[22];

   public void addMouseWheel(float var1) {
      ImGuiIO var2 = ImGui.getIO();
      var2.setMouseWheel(var2.getMouseWheel() + var1);
   }

   public void addInputCharacter(int var1) {
      ImGuiIO var2 = ImGui.getIO();
      var2.addInputCharacter(var1);
   }

   public void updateFocus() {
      if (this.lastFocused != Display.isActive()) {
         this.lastFocused = Display.isActive();
         ImGui.getIO().addFocusEvent(this.lastFocused);
      }

   }

   public boolean init() {
      ImGuiIO var2 = ImGui.getIO();
      var2.addBackendFlags(4);
      var2.setBackendPlatformName("imgui_java_impl_lwjgl2_exhibition");
      this.valueArray[0] = 15;
      this.valueArray[1] = 203;
      this.valueArray[2] = 205;
      this.valueArray[3] = 200;
      this.valueArray[4] = 208;
      this.valueArray[5] = 201;
      this.valueArray[6] = 209;
      this.valueArray[7] = 199;
      this.valueArray[8] = 207;
      this.valueArray[9] = 210;
      this.valueArray[10] = 211;
      this.valueArray[11] = 14;
      this.valueArray[12] = 57;
      this.valueArray[13] = 28;
      this.valueArray[14] = 1;
      this.valueArray[15] = 156;
      this.valueArray[16] = 30;
      this.valueArray[17] = 46;
      this.valueArray[18] = 47;
      this.valueArray[19] = 45;
      this.valueArray[20] = 21;
      this.valueArray[21] = 44;
      var2.setKeyMap(this.valueArray);
      var2.setGetClipboardTextFn(new ImGuiClipboardSupplier(this));
      var2.setSetClipboardTextFn(new ClipboardConsumer(this));
      this.updateMonitors();
      if (var2.hasConfigFlags(1024)) {
         throw new UnsupportedOperationException("ViewportsEnable is not supported on LWJGL2 backend here.");
      } else {
         return true;
      }
   }

   public void newFrame(float var1, float var2, float var3) {
      ImGuiIO var4 = ImGui.getIO();
      float var5 = (float)Display.getHeight();
      float var6 = (float)Display.getWidth();
      var4.setDisplaySize(var6, var5);
      if (var6 > 0.0F && var5 > 0.0F) {
         float var7 = var1 / var6;
         float var8 = var2 / var5;
         var4.setDisplayFramebufferScale(var7, var8);
      }

      if (this.monitorsDirty) {
         this.updateMonitors();
      }

      var4.setDeltaTime(var3);
      this.updateMouse();
      this.updateFocus();
      this.updateKeys();
   }

   public void dispose() {
   }

   public void updateMouse() {
      ImGuiIO var2 = ImGui.getIO();

      for(int var3 = 0; var3 < 5; ++var3) {
         var2.setMouseDown(var3, Mouse.isButtonDown(var3));
      }

      var2.getMousePos(this.imVec2);
      var2.setMousePos(-Float.MAX_VALUE, -Float.MAX_VALUE);
      var2.setMouseHoveredViewport(0);
      ImGuiPlatformIO var8 = ImGui.getPlatformIO();

      for(int var4 = 0; var4 < var8.getViewportsSize(); ++var4) {
         ImGuiViewport var5 = var8.getViewports(var4);
         boolean var6 = Display.isActive() && Mouse.isInsideWindow();
         if (var6) {
            for(int var7 = 0; var7 < 5; ++var7) {
               var2.setMouseDown(var7, Mouse.isButtonDown(var7));
            }
         }

         if (var2.getWantSetMousePos() && var6) {
            Mouse.setCursorPosition((int)(this.imVec2.x - var5.getPosX()), (int)(this.imVec2.y - var5.getPosY()));
         }

         if (var6) {
            var2.setMousePos((float)Mouse.getX(), (float)Display.getHeight() - (float)Mouse.getY());
         }
      }

   }

   public void updateMonitors() {
      ImGuiPlatformIO var1 = ImGui.getPlatformIO();
      var1.resizeMonitors(0);
      var1.pushMonitors((float)Display.getX(), (float)Display.getY(), (float)Display.getWidth(), (float)Display.getHeight(), 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      this.monitorsDirty = false;
   }

   public void updateKeys() {
      ImGuiIO var2 = ImGui.getIO();

      for(int var6 : this.valueArray) {
         boolean var7 = Keyboard.isKeyDown(var6);
         if (var6 < this.timeArray.length && var7 != var2.getKeysDown(var6)) {
            var2.setKeysDown(var6, var7);
            switch (var6) {
               case 29:
               case 157:
                  var2.setKeyCtrl(var2.getKeysDown(29) || var2.getKeysDown(157));
                  break;
               case 42:
               case 54:
                  var2.setKeyShift(var2.getKeysDown(42) || var2.getKeysDown(54));
                  break;
               case 56:
               case 184:
                  var2.setKeyAlt(var2.getKeysDown(56) || var2.getKeysDown(184));
                  break;
               case 219:
               case 220:
                  var2.setKeySuper(var2.getKeysDown(219) || var2.getKeysDown(220));
            }
         }
      }

   }

   public static Clipboard getClipboard() {
      return Toolkit.getDefaultToolkit().getSystemClipboard();
   }
}
