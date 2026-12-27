package net.minecraft.client;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.stats.IStatStringFormat;

public class Minecraft$1 implements IStatStringFormat {
   final Minecraft this$0;
   public static final String a = "Error: ";

   Minecraft$1(Minecraft var1) {
      this.this$0 = var1;
   }

   public String formatString(String var1) {
      try {
         return String.format(var1, GameSettings.getKeyDisplayString(this.this$0.gameSettings.keyBindInventory.getKeyCode()));
      } catch (Exception var3) {
         return "Error: " + var3.getLocalizedMessage();
      }
   }
}
