package client.gui.component;

import client.gui.ClickGuiTheme;
import exhibition.Client;
import java.util.ArrayList;
import java.util.Iterator;

public class Panel {
   public boolean isOpen;
   public float x;
   public float y;
   public String title;
   public float offsetX;
   public float offsetY;
   public float dragOffsetX;
   public float dragOffsetY;
   public boolean isDragging;
   public ClickGuiTheme clickGuiTheme;
   public boolean isPinned;
   public ArrayList arrayList;
   public ArrayList arrayList_2;
   public ArrayList arrayList_3;

   public boolean isPinned() {
      return this.isPinned;
   }

   public void setPinned(boolean var1) {
      this.isPinned = var1;
   }

   public Panel(String var1, float var2, float var3, ClickGuiTheme var4) {
      this.title = var1;
      this.x = var2;
      this.y = var3;
      this.clickGuiTheme = var4;
      this.arrayList = new ArrayList();
      this.arrayList_2 = new ArrayList();
      this.arrayList_3 = new ArrayList();
      var4.initPanel(this, var2, var3);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onPanelMouseClicked(this, var1, var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onPanelMouseReleased(this, var1, var2, var3);
      }

   }

   public void render(int var1, int var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderPanel(this, var1, var2);
      }

   }

   public void keyTyped(int var1) {
      Iterator var3 = Client.getClickGui().getArrayList().iterator();
      if (var3.hasNext()) {
         ClickGuiTheme var4 = (ClickGuiTheme)var3.next();
         var4.onPanelKeyPressed(this, var1);
      }

   }

   public void handleMouseInput() {
      Iterator var2 = Client.getClickGui().getArrayList().iterator();
      if (var2.hasNext()) {
         ClickGuiTheme var3 = (ClickGuiTheme)var2.next();
         var3.processPanel(this);
      }

   }
}
