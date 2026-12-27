package client.gui;

import client.gui.component.Panel;
import exhibition.Client;
import java.util.Iterator;

public class PanelItem {
   public float x;
   public float y;
   public String label;
   public Panel panel;
   public boolean active;

   public PanelItem(Panel var1, String var2, float var3, float var4, boolean var5) {
      this.panel = var1;
      this.label = var2;
      this.x = var3;
      this.y = var4;
      this.active = var5;
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderPanelItem(this, var1, var2, this.panel);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onPanelItemMouseClicked(this, (float)var1, (float)var2, var3, this.panel);
      }

   }
}
