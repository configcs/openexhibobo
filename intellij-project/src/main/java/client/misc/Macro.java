package client.misc;

import client.minecraft.MinecraftHolder;
import client.module.Toggleable;
import client.util.ChatUtil;
import client.util.KeyModifier;
import client.util.Keybind;
import exhibition.management.keybinding.KeyHandler;

public class Macro implements Toggleable, MinecraftHolder {
   public String command;
   public Keybind keybind;

   public Macro(String var1, int var2) {
      this.command = var1;
      this.processKeybind(new Keybind(this, var2, KeyModifier.None, false));
   }

   public String getText() {
      return this.command;
   }

   public void setText(String var1) {
      this.command = var1;
   }

   public Keybind getKeybind() {
      return this.keybind;
   }

   public void processKeybind(Keybind var1) {
      if (var1 != null) {
         if (this.keybind == null) {
            this.keybind = var1;
            KeyHandler.processKeybind(this.keybind);
         } else {
            boolean var3 = var1.getKeyCode() == this.keybind.getKeyCode();
            boolean var4 = var1.getKeyModifier() == this.keybind.getKeyModifier();
            if (var3 && !var4) {
               KeyHandler.replaceKeybind(this, this.keybind, var1);
            }

            if (!var3) {
               if (KeyHandler.matches(this.keybind.getKeyCode())) {
                  KeyHandler.removeKeybind(this, this.keybind);
               }

               KeyHandler.processKeybind(var1);
            }

            this.keybind.processKeybind(var1);
         }
      }
   }

   public void onKeyPressed() {
      if (this.command != null && !this.command.equals("") && mc.thePlayer != null && mc.theWorld != null) {
         ChatUtil.sendChatMessage(this.command);
      }

   }

   public void onKeyReleased() {
   }
}
