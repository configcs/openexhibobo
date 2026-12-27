package client.gui.click.component;

import client.gui.ClickGuiTheme;
import client.util.Setting;
import client.util.SmoothTransition;
import exhibition.Client;
import java.util.Iterator;

public class StringSettingField {
   public String inputText;
   public float x;
   public float y;
   public Setting setting;
   public CategoryPanel categoryPanel;
   public boolean isFocused;
   public boolean isTyping;
   public SmoothTransition smoothTransition = new SmoothTransition(255.0F);
   public boolean pulseDecreasing;
   public int cursorPosition;
   public float scrollOffset;

   public StringSettingField(Setting var1, float var2, float var3, CategoryPanel var4) {
      this.x = var2;
      this.y = var3;
      this.categoryPanel = var4;
      this.setting = var1;
      this.inputText = var1.getValue().toString();
      this.cursorPosition = this.inputText.length();
      float var5 = Client.tTFFontRenderer_4.getStringWidth(this.inputText.substring(0, this.cursorPosition));
      float var6 = var5 - this.scrollOffset;
      if (var6 < 0.0F) {
         this.scrollOffset += var6;
      }

      if (var6 > 82.0F) {
         this.scrollOffset += var6 - 82.0F;
      }

   }

   public void render(float var1, float var2) {
      Iterator var4 = Client.getClickGui().getArrayList().iterator();
      if (var4.hasNext()) {
         ClickGuiTheme var5 = (ClickGuiTheme)var4.next();
         if (this.categoryPanel.open) {
            var5.renderStringSettingField(this, var1, var2);
         }
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = Client.getClickGui().getArrayList().iterator();
      if (var5.hasNext()) {
         ClickGuiTheme var6 = (ClickGuiTheme)var5.next();
         if (this.categoryPanel.open) {
            var6.onStringSettingFieldMouseClicked(this, var1, var2, var3);
         }
      }

   }

   public void keyTyped(int var1) {
      Iterator var3 = Client.getClickGui().getArrayList().iterator();
      if (var3.hasNext()) {
         ClickGuiTheme var4 = (ClickGuiTheme)var3.next();
         if (this.categoryPanel.open) {
            var4.onStringSettingFieldKeyPressed(this, var1);
         }
      }

   }
}
