package client.gui.component;

import client.gui.ClickGuiTheme;
import client.util.Setting;
import exhibition.Client;
import java.util.Iterator;

public class SettingItem {
   public client.gui.click.component.CategoryPanel categoryPanel;
   public boolean isEnabled;
   public float x;
   public float y;
   public String label;
   public Setting setting;

   public SettingItem(client.gui.click.component.CategoryPanel var1, float var2, float var3, Setting var4) {
      this.categoryPanel = var1;
      this.label = var4.getText();
      this.x = var2;
      this.y = var3;
      this.setting = var4;
      this.isEnabled = (Boolean)var4.getValue();
   }

   public SettingItem(client.gui.click.component.CategoryPanel var1, String var2, float var3, float var4, Setting var5) {
      this.categoryPanel = var1;
      this.label = var2;
      this.x = var3;
      this.y = var4;
      this.setting = var5;
      this.isEnabled = (Boolean)var5.getValue();
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         if (this.categoryPanel.open) {
            var5.renderSettingItem(this, var1, var2, this.categoryPanel);
         }
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onSettingItemMouseClicked(this, var1, var2, var3, this.categoryPanel);
      }

   }
}
