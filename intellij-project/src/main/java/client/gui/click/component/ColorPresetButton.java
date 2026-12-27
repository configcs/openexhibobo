package client.gui.click.component;

import client.gui.ClickGuiTheme;
import client.gui.component.CategoryButton;
import client.util.ColorRGBA;
import exhibition.Client;
import java.util.ArrayList;
import java.util.Iterator;

public class ColorPresetButton {
   public String label;
   public float x;
   public float y;
   public CategoryButton categoryButton;
   public ColorRGBA colorRGBA;
   public ArrayList arrayList = new ArrayList();

   public ColorPresetButton(ColorRGBA var1, String var2, float var3, float var4, CategoryButton var5) {
      this.colorRGBA = var1;
      this.categoryButton = var5;
      this.label = var2;
      this.x = var3;
      this.y = var4;
      var5.panel.clickGuiTheme.initColorPresetButton(this, var3, var4);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         if (this.categoryButton.isSelected) {
            var5.renderColorPresetButton(this, var1, var2);
         }
      }

   }
}
