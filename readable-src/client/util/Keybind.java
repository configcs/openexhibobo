package client.util;

import client.misc.KeyModifierSwitchMap1;
import client.module.Toggleable;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class Keybind {
   public static final Keybind INSTANCE = new Keybind(null, 0, KeyModifier.None, false);
   public Toggleable toggleable;
   public boolean mouse;
   public String keyName;
   public KeyModifier keyModifier;
   public int keyCode;

   public Keybind(Toggleable var1, int var2, KeyModifier var3, boolean var4) {
      this.toggleable = var1;
      this.keyCode = var4 ? var2 - 100 : var2;
      this.mouse = var4;
      this.keyModifier = var3;
      this.keyName = var4 ? Mouse.getButtonName(var2) : Keyboard.getKeyName(var2);
   }

   public Keybind(Toggleable var1, int var2) {
      this.toggleable = var1;
      this.keyCode = var2;
      if (var2 < -90) {
         this.mouse = true;
      }

      this.keyModifier = KeyModifier.None;
      this.keyName = this.mouse ? Mouse.getButtonName(var2 + 100) : Keyboard.getKeyName(var2);
   }

   public boolean isModifierActive() {
      if (this.keyModifier != KeyModifier.None && this.keyModifier != null) {
         switch (KeyModifierSwitchMap1.valueArray[this.keyModifier.ordinal()]) {
            case 1:
               return Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54);
            case 2:
               return Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);
            case 3:
               return Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
            default:
               return false;
         }
      } else {
         return true;
      }
   }

   public void onKeyPressed() {
      if (this.isModifierActive()) {
         this.toggleable.onKeyPressed();
      }
   }

   public void processKeybind(Keybind var1) {
      this.keyName = var1.getText();
      this.keyModifier = var1.getKeyModifier();
      this.keyCode = var1.getKeyCode();
   }

   public void onKeyReleased() {
      this.toggleable.onKeyReleased();
   }

   public Toggleable getToggleable() {
      return this.toggleable;
   }

   public String getText() {
      return this.keyName;
   }

   public void setText(String var1) {
      this.keyName = var1;
   }

   public KeyModifier getKeyModifier() {
      return this.keyModifier;
   }

   public void setKeyModifier(KeyModifier var1) {
      this.keyModifier = var1;
   }

   public int getKeyCode() {
      return this.keyCode;
   }

   public void setKeyCode(int var1) {
      this.keyCode = var1;
   }

   public boolean isMouse() {
      return this.mouse;
   }

   public void setMouse(boolean var1) {
      this.mouse = var1;
   }
}
