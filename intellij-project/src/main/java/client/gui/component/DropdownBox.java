package client.gui.component;

import client.gui.ClickGuiTheme;
import client.util.ModeSetting;
import client.util.Setting;
import exhibition.Client;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class DropdownBox {
   public ModeSetting modeSetting;
   public Setting setting;
   public float x;
   public float y;
   public List options = new ArrayList();
   public client.gui.click.component.CategoryPanel categoryPanel;
   public boolean isExpanded;

   public DropdownBox(Setting var1, float var2, float var3, client.gui.click.component.CategoryPanel var4) {
      this.setting = var1;
      this.modeSetting = (ModeSetting)var1.getValue();
      this.categoryPanel = var4;
      this.x = var2;
      this.y = var3;
      var4.categoryButton.panel.clickGuiTheme.initDropdownBox(this, var2, var3, this.categoryPanel);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         if (this.categoryPanel.open) {
            var5.renderDropdownBox(this, var1, var2, this.categoryPanel);
         }
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onDropdownBoxMouseClicked(this, var1, var2, var3, this.categoryPanel);
      }

   }
}
