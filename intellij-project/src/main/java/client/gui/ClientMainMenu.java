package client.gui;

import exhibition.Client;
import exhibition.gui.screen.PanoramaScreen;
import exhibition.gui.screen.impl.mainmenu.GuiModdedMainMenu;
import exhibition.gui.screen.impl.mainmenu.GuiVanillaMainMenu;
import java.io.IOException;
import net.minecraft.client.Minecraft;

public class ClientMainMenu extends PanoramaScreen {
   public static int ignoredKeyCode;
   public static final GuiVanillaMainMenu guiVanillaMainMenu;

   public void initGui() {
      if (this.getClass().equals(ClientMainMenu.class)) {
         this.displayMainMenu();
      }

   }

   public void keyTyped(char var1, int var2) throws IOException {
      if (var2 == ignoredKeyCode) {
      }

   }

   public void displayMainMenu() {
      if (Client.isVanillaMainMenu()) {
         Minecraft.getMinecraft().displayGuiScreen(guiVanillaMainMenu);
      } else {
         Minecraft.getMinecraft().displayGuiScreen(new GuiModdedMainMenu());
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
   }

   public void afterRender() {
      Client.refreshMainMenu(!Client.isVanillaMainMenu());
   }

   static {
      long var0 = 445009936724787241L;
      ignoredKeyCode = (int)var0;
      guiVanillaMainMenu = new GuiVanillaMainMenu();
   }
}
