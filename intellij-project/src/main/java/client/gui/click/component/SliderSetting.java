package client.gui.click.component;

import client.gui.ClickGuiTheme;
import client.util.Setting;
import exhibition.Client;
import java.util.Iterator;

public class SliderSetting {
   public float x;
   public float y;
   public String label;
   public Setting setting;
   public CategoryPanel categoryPanel;
   public boolean isDragging;
   public double sliderOffset;
   public double dragMouseX;

   public SliderSetting(CategoryPanel var1, float var2, float var3, Setting var4) {
      this.categoryPanel = var1;
      this.x = var2;
      this.y = var3;
      this.setting = var4;
      var1.categoryButton.panel.clickGuiTheme.initSliderSetting(this, var1);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderSliderSetting(this, var1, var2, this.categoryPanel);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onSliderSettingMouseClicked(this, var1, var2, var3, this.categoryPanel);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onSliderSettingMouseReleased(this, var1, var2, var3, this.categoryPanel);
      }

   }
}
