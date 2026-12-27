package client.gui.component;

import client.gui.ClickGuiTheme;
import client.util.SmoothTransition;
import exhibition.Client;
import java.util.Iterator;

public class CategoryButton {
   public float x;
   public float y;
   public String label;
   public Panel panel;
   public boolean isSelected;
   public client.gui.click.component.CategoryPanel categoryPanel;
   public SmoothTransition smoothTransition = new SmoothTransition(0.0F);

   public CategoryButton(Panel var1, String var2, float var3, float var4) {
      this.panel = var1;
      this.label = var2;
      this.x = var3;
      this.y = var4;
      var1.clickGuiTheme.initCategoryButton(this, this.panel);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderCategoryButton(this, var1, var2);
      }

   }

   public void selectCategory(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onCategoryButtonMouseClicked(this, this.panel, var1, var2, var3);
      }

   }

   public void handleMouseClick(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onCategoryButtonMouseReleased(this, var1, var2, var3);
      }

   }
}
