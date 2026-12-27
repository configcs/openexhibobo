package client.gui.component;

import client.gui.ClickGuiTheme;
import client.gui.click.component.ColorModeButton;
import exhibition.Client;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WindowActionMenu {
   public float x;
   public float y;
   public String[] textArray;
   public boolean isHovered;
   public float scrollOffset;
   public int hoveredIndex = -1;
   public client.gui.click.component.CategoryPanel categoryPanel;
   public ConfigTextBox configTextBox;
   public List buttons = new ArrayList();

   public WindowActionMenu(float var1, float var2, client.gui.click.component.CategoryPanel var3) {
      this.x = var1;
      this.y = var2;
      this.categoryPanel = var3;
      this.textArray = (String[])Client.configManager.getConfigNames().toArray(new String[0]);
      this.buttons.add(new ColorModeButton(this, var1 + 88.0F, var2 + 0.0F, ContextMenuAction.contextMenuAction));
      this.buttons.add(new ColorModeButton(this, var1 + 88.0F, var2 + 10.0F, ContextMenuAction.contextMenuAction_2));
      this.buttons.add(new ColorModeButton(this, var1 + 88.0F, var2 + 20.0F, ContextMenuAction.contextMenuAction_3));
      this.buttons.add(new ColorModeButton(this, var1 + 88.0F, var2 + 30.0F, ContextMenuAction.contextMenuAction_4));
      this.buttons.add(new ColorModeButton(this, var1 + 88.0F, var2 + 40.0F, ContextMenuAction.contextMenuAction_5));
      this.configTextBox = var3.configTextBox;
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         this.buttons.forEach((java.lang.Object p0) -> WindowActionMenu.lambda$draw$0(0, 0, ((client.gui.click.component.ColorModeButton) p0)));
         var5.renderWindowActionMenu(this, var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onWindowActionMenuMouseClicked(this, (float)var1, (float)var2, var3);
         this.buttons.forEach((java.lang.Object p0) -> WindowActionMenu.lambda$mouseClicked$1(0, 0, 0, ((client.gui.click.component.ColorModeButton) p0)));
      }

   }

   public void handleMouseScroll() {
      Iterator var2 = Client.getClickGui().getArrayList().iterator();
      if (var2.hasNext()) {
         ClickGuiTheme var3 = (ClickGuiTheme)var2.next();
         var3.processWindowActionMenu(this);
      }

   }

   public static void lambda$mouseClicked$1(int var0, int var1, int var2, ColorModeButton var3) {
      var3.mouseClicked(var0, var1, var2);
   }

   public static void lambda$draw$0(float var0, float var1, ColorModeButton var2) {
      var2.render(var0, var1);
   }
}
