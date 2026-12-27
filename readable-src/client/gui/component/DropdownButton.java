package client.gui.component;

import client.gui.ClickGuiTheme;
import exhibition.Client;
import java.util.Iterator;

public class DropdownButton {
   public String label;
   public float x;
   public float y;
   public DropdownBox dropdownBox;

   public DropdownButton(String var1, float var2, float var3, DropdownBox var4) {
      this.label = var1;
      this.x = var2;
      this.y = var3;
      this.dropdownBox = var4;
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderDropdownButton(this, this.dropdownBox, var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onDropdownButtonMouseClicked(this, this.dropdownBox, var1, var2, var3);
      }

   }
}
