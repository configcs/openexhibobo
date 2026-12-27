package client.gui.component;

import client.gui.ClickGuiTheme;
import client.module.Module;
import exhibition.Client;
import java.util.Iterator;

public class ClickGuiModuleButton {
   public float x;
   public float y;
   public String label;
   public client.gui.click.component.CategoryPanel categoryPanel;
   public boolean isEnabled;
   public Module module;
   public boolean isBinding;

   public ClickGuiModuleButton(client.gui.click.component.CategoryPanel var1, String var2, float var3, float var4, Module var5) {
      this.categoryPanel = var1;
      this.label = var2;
      this.x = var3;
      this.y = var4;
      this.module = var5;
      this.isEnabled = var5.isEnabled();
      var1.categoryButton.panel.clickGuiTheme.initModuleButton(this, this.categoryPanel);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         if (this.categoryPanel.open) {
            var5.renderModuleButton(this, var1, var2, this.categoryPanel);
         }
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onModuleButtonMouseClicked(this, var1, var2, var3, this.categoryPanel);
      }

   }

   public void keyTyped(int var1) {
      Iterator var3 = Client.getClickGui().getArrayList().iterator();
      if (var3.hasNext()) {
         ClickGuiTheme var4 = (ClickGuiTheme)var3.next();
         var4.onModuleButtonKeyPressed(this, var1);
      }

   }
}
