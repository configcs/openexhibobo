package client.util;

import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class KeyboardUtil {
   public static String getKeyName(int var0) {
      return var0 < 0 ? Mouse.getButtonName(var0 + 100) : Keyboard.getKeyName(var0);
   }

   public static boolean matches(int var0) {
      return var0 < 0 ? Mouse.isButtonDown(var0 + 100) : Keyboard.isKeyDown(var0);
   }

   public static void updateKeyState(int var0) {
      setKeyState(var0, var0 < 0 ? Mouse.isButtonDown(var0 + 100) : Keyboard.isKeyDown(var0));
   }

   public static void setKeyState(int var0, boolean var1) {
      KeyBinding.setKeyBindState(var0, var1);
   }

   public static void pressKey(int var0) {
      KeyBinding.onTick(var0);
   }
}
