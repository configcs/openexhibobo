package client.gui.click.component;

import client.gui.ClickGuiTheme;
import client.gui.component.ContextMenuAction;
import client.gui.component.WindowActionMenu;
import exhibition.Client;
import java.util.Iterator;

public class ColorModeButton {
   public float x;
   public float y;
   public WindowActionMenu windowActionMenu;
   public ContextMenuAction contextMenuAction;

   public ColorModeButton(WindowActionMenu var1, float var2, float var3, ContextMenuAction var4) {
      this.x = var2;
      this.y = var3;
      this.contextMenuAction = var4;
      this.windowActionMenu = var1;
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderColorModeButton(this, var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.processFile(this, (float)var1, (float)var2, var3);
      }

   }
}
