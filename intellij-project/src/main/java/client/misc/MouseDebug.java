package client.misc;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class MouseDebug {
   public static boolean enabled = false;

   public static void setEnabled(boolean var0) {
      enabled = var0;
   }

   public static void logMouseState(String var0) {
      if (enabled) {
         System.out.println("=== Mouse Debug [" + var0 + "] ===");
         System.out.println("Mouse.getEventButton(): " + Mouse.getEventButton());
         System.out.println("Mouse.getEventButtonState(): " + Mouse.getEventButtonState());
         int var2 = 0;
         if (var2 < 5) {
            System.out.println("Mouse.isButtonDown(" + var2 + "): " + Mouse.isButtonDown(var2));
            ++var2;
         }

         System.out.println("Left Shift: " + Keyboard.isKeyDown(42));
         System.out.println("Right Shift: " + Keyboard.isKeyDown(54));
         System.out.println("Left Ctrl: " + Keyboard.isKeyDown(29));
         System.out.println("Right Ctrl: " + Keyboard.isKeyDown(157));
         var2 = Mouse.getEventButton();
         if (var2 == 3 || var2 == 4) {
            boolean var3 = Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54) || Mouse.isButtonDown(0) || Mouse.isButtonDown(1);
            System.out.println("*** SIDE BUTTON DETECTED ***");
            System.out.println("Has Modifier: " + var3);
            if (var3) {
               System.out.println("*** APPLYING BUTTON CORRECTION ***");
               System.out.println("Original Button: " + var2 + " -> Corrected Button: " + (var2 == 3 ? 4 : 3));
            }
         }

         System.out.println("========================");
      }
   }

   public static void logKeybind(String var0, int var1, boolean var2) {
      if (enabled) {
         String var4 = var2 ? "PRESSED" : "RELEASED";
         System.out.println(">>> Keybind [" + var0 + "] " + var4 + " for mouse button " + var1);
      }
   }
}
