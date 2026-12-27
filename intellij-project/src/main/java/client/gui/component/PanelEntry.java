package client.gui.component;

import client.gui.ClickGuiTheme;
import client.gui.click.component.ColorPresetButton;
import client.util.ColorRGBA;
import exhibition.Client;
import java.util.Iterator;

public class PanelEntry {
   public float x;
   public float y;
   public ColorPresetButton colorPresetButton;
   public ColorRGBA colorRGBA;
   public boolean isDraggingAlpha;
   public boolean isDraggingSaturation;
   public boolean isDraggingHue;
   public float hue;
   public float saturation;
   public float brightness;
   public float alpha;

   public PanelEntry(float var1, float var2, ColorPresetButton var3, ColorRGBA var4) {
      this.x = var1;
      this.y = var2;
      this.colorPresetButton = var3;
      this.colorRGBA = var4;
      var3.categoryButton.panel.clickGuiTheme.initPanelEntry(this, var1, var2);
   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         var5.renderPanelEntry(this, var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onPanelEntryMouseClicked(this, (float)var1, (float)var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         var6.onPanelEntryMouseReleased(this, (float)var1, (float)var2, var3);
      }

   }
}
