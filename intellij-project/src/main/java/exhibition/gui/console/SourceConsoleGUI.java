package exhibition.gui.console;

import client.gui.console.ConsoleLog;
import exhibition.gui.console.components.SourceConsolePanel;
import exhibition.util.Timer;
import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;

public class SourceConsoleGUI extends GuiScreen {
   public SourceConsolePanel sourceConsolePanel = new SourceConsolePanel();
   public ConsoleLog consoleLog = new ConsoleLog();
   public Timer timer = new Timer();

   public void initGui() {
      this.timer.reset();
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.sourceConsolePanel.render((float)var1, (float)var2);
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      this.sourceConsolePanel.mouseClicked((float)var1, (float)var2, var3);
   }

   public void mouseReleased(int var1, int var2, int var3) {
      this.sourceConsolePanel.mouseReleased((float)var1, (float)var2, var3);
   }

   public void keyTyped(char var1, int var2) throws IOException {
      super.keyTyped(var1, var2);
      this.sourceConsolePanel.keyTyped(var2);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
