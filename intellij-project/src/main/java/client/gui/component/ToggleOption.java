package client.gui.component;

import client.gui.ClickGuiTheme;
import client.util.Setting;
import exhibition.Client;
import java.util.Iterator;

public class ToggleOption {
   public String label;
   public float x;
   public float y;
   public Setting setting;
   public OptionPanel optionPanel;

   public ToggleOption(String var1, float var2, float var3, OptionPanel var4, Setting var5) {
      this.setting = var5;
      this.label = var1;
      this.x = var2;
      this.y = var3;
      this.optionPanel = var4;
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderToggleOption(this, this.optionPanel, var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onToggleOptionMouseClicked(this, this.optionPanel, var1, var2, var3);
      }

   }
}
