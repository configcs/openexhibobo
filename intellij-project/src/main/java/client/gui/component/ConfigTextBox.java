package client.gui.component;

import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.SmoothTransition;
import exhibition.Client;
import exhibition.gui.click.ui.SkeetMenu;
import exhibition.management.ModuleManager;
import exhibition.management.font.TTFFontRenderer;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.input.Keyboard;

public class ConfigTextBox {
   public String inputText;
   public float x;
   public float y;
   public client.gui.click.component.CategoryPanel categoryPanel;
   public boolean isFocused;
   public boolean isTyping;
   public SmoothTransition smoothTransition = new SmoothTransition(255.0F);
   public boolean pulseDecreasing;
   public int cursorPosition;
   public float scrollOffset;
   public static final String PLACEHOLDER_TEXT = "New Config Name";

   public ConfigTextBox(float var1, float var2, client.gui.click.component.CategoryPanel var3) {
      this.x = var1;
      this.y = var2;
      this.categoryPanel = var3;
      this.inputText = "";
      this.cursorPosition = this.inputText.length();
   }

   public void render(float var1, float var2) {
      float var4 = this.categoryPanel.categoryButton.panel.offsetX;
      float var5 = this.categoryPanel.categoryButton.panel.offsetY;
      if (this.cursorPosition > this.inputText.length()) {
         this.cursorPosition = this.inputText.length();
      }

      if (this.cursorPosition < 0) {
         this.cursorPosition = 0;
      }

      int var6 = this.cursorPosition;
      boolean var7 = var1 >= var4 + this.x && var2 >= var5 + this.y && var1 <= var4 + this.x + 84.0F && var2 <= var5 + this.y + 9.0F;
      RenderUtil.drawRectImmediate((double)(this.x + var4) - 0.3, (double)(this.y + var5) - 0.3, (double)(this.x + var4 + 84.0F + 1.5F), (double)(this.y + var5 + 7.5F) + 0.3, ColorUtil.grayscale(10, (int)SkeetMenu.smoothTransition.getIntValue()));
      RenderUtil.drawVerticalGradient((double)(this.x + var4), (double)(this.y + var5), (double)(this.x + var4 + 85.0F), (double)(this.y + var5 + 7.5F), ColorUtil.grayscale(31, (int)SkeetMenu.smoothTransition.getIntValue()), ColorUtil.grayscale(36, (int)SkeetMenu.smoothTransition.getIntValue()));
      if (var7 || this.isFocused) {
         RenderUtil.drawBorderedRect((double)(this.x + var4), (double)(this.y + var5), (double)(this.x + var4 + 85.0F), (double)(this.y + var5 + 7.5F), 0.3, ColorUtil.grayscale(0, 0), this.isFocused ? ColorUtil.grayscale(130, (int)SkeetMenu.smoothTransition.getIntValue()) : ColorUtil.grayscale(90, (int)SkeetMenu.smoothTransition.getIntValue()));
      }

      String var8 = "New Config Name";
      Client.tTFFontRenderer_4.drawStringWithShadow(var8, (double)(this.x + var4 + 1.0F), (double)(this.y - 6.0F + var5), ColorUtil.grayscale(220, (int)SkeetMenu.smoothTransition.getIntValue()));
      ScissorUtil.clearDepthIfEmpty();
      ScissorUtil.beginScissor();
      RenderUtil.drawRectImmediate((double)(this.x + var4 + 2.0F), (double)(this.y + var5), (double)(this.x + var4 + 82.0F), (double)(this.y + var5 + 7.5F), ColorUtil.grayscale(90, (int)SkeetMenu.smoothTransition.getIntValue()));
      ScissorUtil.applyEqualDepth();
      Client.tTFFontRenderer_4.drawString(this.inputText, (double)(this.x + 1.5F + var4 - this.scrollOffset), (double)(this.y + 2.0F + var5), ColorUtil.grayscale(151, (int)SkeetMenu.smoothTransition.getIntValue()));
      ScissorUtil.endScissor();
      if (this.smoothTransition.getIntValue() >= 255.0F) {
         this.pulseDecreasing = true;
      }

      if (this.smoothTransition.getIntValue() <= 40.0F) {
         this.pulseDecreasing = false;
      }

      this.smoothTransition.update(this.pulseDecreasing ? 40.0F : 255.0F, 7);
      if (this.isFocused) {
         float var9 = Client.tTFFontRenderer_4.getStringWidth(this.inputText.substring(0, var6));
         float var10 = this.x + var4 + var9 - this.scrollOffset;
         RenderUtil.drawRectImmediate((double)var10 - (double)0.5F, (double)(this.y + var5) + (double)1.5F, (double)var10, (double)(this.y + var5 + 6.0F), ColorUtil.grayscale(220, (int)this.smoothTransition.getIntValue()));
      }

      this.smoothTransition.setAmount(255.0F);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      float var5 = this.categoryPanel.categoryButton.panel.offsetX;
      float var6 = this.categoryPanel.categoryButton.panel.offsetY;
      boolean var7 = (float)var1 >= var5 + this.x && (float)var2 >= var6 + this.y && (float)var1 <= var5 + this.x + 84.0F && (float)var2 <= var6 + this.y + 9.0F;
      if (var7 && var3 == 0 && !this.isFocused) {
         this.isFocused = true;
         Keyboard.enableRepeatEvents(true);
      }

      if (!var7) {
         this.isFocused = false;
         this.isTyping = false;
         ModuleManager.saveSettings();
      }

   }

   public void keyTyped(int var1) {
      if (this.categoryPanel.open) {
         char var3 = Keyboard.getEventCharacter();
         if (var3 == '\r') {
            this.isFocused = false;
            this.isTyping = false;
            ModuleManager.saveSettings();
            Keyboard.enableRepeatEvents(false);
            return;
         }

         if (this.isFocused) {
            switch (var1) {
               case 203:
                  if (this.cursorPosition > 0) {
                     --this.cursorPosition;
                  }

                  float var4 = Client.tTFFontRenderer_4.getStringWidth(this.inputText.substring(0, this.cursorPosition));
                  float var5 = var4 - this.scrollOffset;
                  var5 -= 2.0F;
                  if (!(var5 < 0.0F)) {
                     break;
                  }

                  this.scrollOffset += var5;
               case 205:
                  if (this.cursorPosition < this.inputText.length()) {
                     ++this.cursorPosition;
                  }

                  float var11 = Client.tTFFontRenderer_4.getStringWidth(this.inputText.substring(0, this.cursorPosition));
                  float var16 = var11 - this.scrollOffset;
                  TTFFontRenderer var6 = Client.tTFFontRenderer_4;
                  if (!(var16 > 82.0F)) {
                     break;
                  }

                  this.scrollOffset += var16 - 82.0F;
               case 208:
                  this.cursorPosition = this.inputText.length();
                  float var12 = Client.tTFFontRenderer_4.getStringWidth(this.inputText.substring(0, this.cursorPosition));
                  float var17 = var12 - this.scrollOffset;
                  if (!(var17 > 82.0F)) {
                     break;
                  }

                  this.scrollOffset += var17 - 82.0F;
               case 200:
                  this.cursorPosition = 0;
                  this.scrollOffset = 0.0F;
               case 14:
                  try {
                     if (this.inputText.length() == 0) {
                     }

                     String var13 = this.inputText;
                     StringBuilder var18 = new StringBuilder(var13);
                     var18.charAt(this.cursorPosition - 1);
                     var18.deleteCharAt(this.cursorPosition - 1);
                     this.inputText = ChatAllowedCharacters.filterAllowedCharacters(var18.toString());
                     --this.cursorPosition;
                     if (Client.tTFFontRenderer_4.getStringWidth(var13) > 82.0F && this.scrollOffset > 0.0F) {
                        float var7 = Client.tTFFontRenderer_4.getStringWidth(this.inputText);
                        float var8 = Client.tTFFontRenderer_4.getStringWidth(var13);
                        float var9 = var7 - var8;
                        if (var7 <= 82.0F && var8 - 82.0F > var9) {
                           var9 = 82.0F - var8;
                        }

                        this.scrollOffset += var9;
                     }

                     if (this.cursorPosition > this.inputText.length()) {
                        this.cursorPosition = this.inputText.length();
                     }
                  } catch (Exception var10) {
                     var10.printStackTrace();
                  }
            }
         }

         if (this.isFocused && ChatAllowedCharacters.isAllowedCharacter(var3)) {
            Keyboard.enableRepeatEvents(true);
            if (!this.isTyping) {
               this.isTyping = true;
            }

            String var14 = this.inputText;
            StringBuilder var19 = new StringBuilder(var14);
            var19.insert(this.cursorPosition, var3);
            this.inputText = ChatAllowedCharacters.filterAllowedCharacters(var19.toString());
            if (this.cursorPosition > this.inputText.length()) {
               this.cursorPosition = this.inputText.length();
            }

            if (this.cursorPosition == var14.length() && this.inputText.startsWith(var14)) {
               this.cursorPosition += this.inputText.length() - var14.length();
            }

            ++this.cursorPosition;
            float var20 = Client.tTFFontRenderer_4.getStringWidth(this.inputText.substring(0, this.cursorPosition));
            float var22 = var20 - this.scrollOffset;
            if (var22 > 82.0F) {
               this.scrollOffset += var22 - 82.0F;
            }

            TTFFontRenderer var21 = Client.tTFFontRenderer_4;
            var22 = var21.getStringWidth(this.inputText);
            float var24 = var21.getStringWidth(var14);
            if (var22 > 82.0F) {
               if (var24 < 82.0F) {
                  var24 = 82.0F;
               }

               float var25 = var22 - var24;
               if (this.cursorPosition == this.inputText.length()) {
                  this.scrollOffset += var25;
               }
            }
         }
      }

   }
}
