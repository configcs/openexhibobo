package client.gui.component;

import client.gui.ClickGuiTheme;
import exhibition.Client;
import java.util.Iterator;

public class GuiSlider {
   public float x;
   public float y;
   public float width;
   public float height;
   public String label;
   public boolean showLabel;
   public client.gui.click.component.CategoryPanel categoryPanel;

   public GuiSlider(String var1, client.gui.click.component.CategoryPanel var2, float var3, float var4, float var5) {
      this(var1, var2, var3, var4, 90.0F, var5, false);
   }

   public GuiSlider(String var1, client.gui.click.component.CategoryPanel var2, float var3, float var4, float var5, float var6, boolean var7) {
      this.x = var3;
      this.y = var4;
      this.label = var1;
      this.width = var5;
      this.height = var6;
      this.showLabel = var7;
      this.categoryPanel = var2;
      var2.categoryButton.panel.clickGuiTheme.initGuiSlider(this, var3, var4);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderGuiSlider(this, var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onGuiSliderMouseReleased(this, var1, var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onGuiSliderMouseClicked(this, var1, var2, var3);
      }

   }
}
