package client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Mouse;

public class MouseUtil {
   public static int getMouseX() {
      return Mouse.getX() * Minecraft.getMinecraft().currentScreen.width / Minecraft.getMinecraft().displayWidth;
   }

   public static int getMouseY() {
      return Minecraft.getMinecraft().currentScreen.height - Mouse.getY() * Minecraft.getMinecraft().currentScreen.height / Minecraft.getMinecraft().displayHeight - 1;
   }

   public static ScaledResolution getScaledResolution() {
      return new ScaledResolution(Minecraft.getMinecraft());
   }
}
