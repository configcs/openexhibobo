package client.gui.click.component;

import client.gui.ClickGuiTheme;
import client.gui.component.CategoryButton;
import client.gui.component.ConfigTextBox;
import client.gui.component.WindowActionMenu;
import client.util.FloatAnimation;
import exhibition.Client;
import java.util.ArrayList;
import java.util.Iterator;

public class CategoryPanel {
   public float x;
   public float y;
   public boolean open;
   public CategoryButton categoryButton;
   public String categoryName;
   public ArrayList arrayList = new ArrayList();
   public ArrayList arrayList_2 = new ArrayList();
   public ArrayList arrayList_3 = new ArrayList();
   public ArrayList arrayList_4 = new ArrayList();
   public ArrayList arrayList_5 = new ArrayList();
   public ArrayList arrayList_6 = new ArrayList();
   public ArrayList arrayList_7 = new ArrayList();
   public ArrayList arrayList_8 = new ArrayList();
   public ConfigTextBox configTextBox;
   public WindowActionMenu windowActionMenu;
   public ArrayList arrayList_9 = new ArrayList();
   public float scrollOffset = 0.0F;
   public FloatAnimation floatAnimation = new FloatAnimation(0.0F, 200.0F);
   public float contentHeight = 0.0F;
   public boolean scrollbarDragging = false;
   public float scrollbarDragOffset = 0.0F;

   public CategoryPanel(String var1, CategoryButton var2, float var3, float var4) {
      this.categoryName = var1;
      this.x = var3;
      this.y = var4;
      this.categoryButton = var2;
      this.open = false;
      var2.panel.clickGuiTheme.initCategoryPanel(this, var2, var3, var4);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderCategoryPanel(this, var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onCategoryPanelMouseClicked(this, var1, var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onCategoryPanelMouseReleased(this, var1, var2, var3);
      }

   }
}
