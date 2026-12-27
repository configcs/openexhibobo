package client.gui.component;

import client.gui.ClickGuiTheme;
import client.management.SettingGroup;
import client.util.Setting;
import exhibition.Client;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class OptionPanel {
   public String title;
   public SettingGroup settingGroup;
   public Setting setting;
   public float x;
   public float y;
   public List options = new ArrayList();
   public client.gui.click.component.CategoryPanel categoryPanel;
   public boolean isExpanded;

   public OptionPanel(SettingGroup var1, Setting var2, float var3, float var4, client.gui.click.component.CategoryPanel var5) {
      this.title = var1.getText();
      this.settingGroup = var1;
      this.setting = var2;
      this.categoryPanel = var5;
      this.x = var3;
      this.y = var4;
      var5.categoryButton.panel.clickGuiTheme.initOptionPanel(this, var3, var4, this.categoryPanel);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         if (this.categoryPanel.open) {
            var5.renderOptionPanel(this, var1, var2, this.categoryPanel);
         }
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onOptionPanelMouseClicked(this, var1, var2, var3, this.categoryPanel);
      }

   }
}
