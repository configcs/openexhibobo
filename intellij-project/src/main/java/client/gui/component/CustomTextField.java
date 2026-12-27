package client.gui.component;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.opengl.GL11;

public class CustomTextField extends Gui {
   public final FontRenderer fontRenderer;
   public final int xPosition;
   public final int yPosition;
   public final int width;
   public final int height;
   public String text = "";
   public int maxStringLength = 50;
   public int cursorCounter;
   public boolean backgroundEnabled = true;
   public boolean canLoseFocus = true;
   public boolean isFocused = false;
   public boolean isEnabled = true;
   public int lineScrollOffset = 0;
   public int cursorPosition = 0;
   public int selectionEnd = 0;
   public int enabledColor = 14737632;
   public int disabledColor = 7368816;
   public boolean visible = true;
   public static final String MASK_PATTERN = "(?s).";

   public CustomTextField(FontRenderer var1, int var2, int var3, int var4, int var5) {
      this.fontRenderer = var1;
      this.xPosition = var2;
      this.yPosition = var3;
      this.width = var4;
      this.height = var5;
   }

   public void updateCursorCounter() {
      ++this.cursorCounter;
   }

   public void setText(String var1) {
      if (var1.length() > this.maxStringLength) {
         this.text = var1.substring(0, this.maxStringLength);
      } else {
         this.text = var1;
      }

      this.moveCursorToEnd();
   }

   public String getTextWithoutSpaces() {
      String var1 = this.text.replace(" ", "");
      return var1;
   }

   public String getSelectedText() {
      int var1 = this.cursorPosition < this.selectionEnd ? this.cursorPosition : this.selectionEnd;
      int var2 = this.cursorPosition < this.selectionEnd ? this.selectionEnd : this.cursorPosition;
      return this.text.substring(var1, var2);
   }

   public void writeText(String var1) {
      String var3 = "";
      String var4 = ChatAllowedCharacters.filterAllowedCharacters(var1);
      int var5 = this.cursorPosition < this.selectionEnd ? this.cursorPosition : this.selectionEnd;
      int var6 = this.cursorPosition < this.selectionEnd ? this.selectionEnd : this.cursorPosition;
      int var7 = this.maxStringLength - this.text.length() - (var5 - this.selectionEnd);
      boolean var8 = false;
      if (this.text.length() > 0) {
         var3 = var3 + this.text.substring(0, var5);
      }

      int var9;
      if (var7 < var4.length()) {
         var3 = var3 + var4.substring(0, var7);
         var9 = var7;
      } else {
         var3 = var3 + var4;
         var9 = var4.length();
      }

      if (this.text.length() > 0 && var6 < this.text.length()) {
         var3 = var3 + this.text.substring(var6);
      }

      this.text = var3.replace(" ", "");
      this.moveCursorBy(var5 - this.selectionEnd + var9);
   }

   public void deleteWords(int var1) {
      if (this.text.length() != 0) {
         if (this.selectionEnd != this.cursorPosition) {
            this.writeText("");
         } else {
            this.deleteFromCursor(this.getNthWordFromCursor(var1) - this.cursorPosition);
         }
      }

   }

   public void deleteFromCursor(int var1) {
      if (this.text.length() != 0) {
         if (this.selectionEnd != this.cursorPosition) {
            this.writeText("");
         } else {
            boolean var3 = var1 < 0;
            int var4 = var3 ? this.cursorPosition + var1 : this.cursorPosition;
            int var5 = var3 ? this.cursorPosition : this.cursorPosition + var1;
            String var6 = "";
            if (var4 >= 0) {
               var6 = this.text.substring(0, var4);
            }

            if (var5 < this.text.length()) {
               var6 = var6 + this.text.substring(var5);
            }

            this.text = var6;
            if (var3) {
               this.moveCursorBy(var1);
            }
         }
      }

   }

   public int getNthWordFromCursor(int var1) {
      return this.getNthWordFromPos(var1, this.getCursorPosition());
   }

   public int getNthWordFromPos(int var1, int var2) {
      return this.getNthWordFromPos(var1, this.getCursorPosition(), true);
   }

   public int getNthWordFromPos(int var1, int var2, boolean var3) {
      int var5 = var2;
      boolean var6 = var1 < 0;
      int var7 = Math.abs(var1);

      for(int var8 = 0; var8 < var7; ++var8) {
         if (!var6) {
            int var9 = this.text.length();
            var5 = this.text.indexOf(32, var5);
            if (var5 == -1) {
               var5 = var9;
            } else {
               while(var3 && var5 < var9 && this.text.charAt(var5) == ' ') {
                  ++var5;
               }
            }
         } else {
            while(var3 && var5 > 0 && this.text.charAt(var5 - 1) == ' ') {
               --var5;
            }

            while(var5 > 0 && this.text.charAt(var5 - 1) != ' ') {
               --var5;
            }
         }
      }

      return var5;
   }

   public void moveCursorBy(int var1) {
      this.setCursorPosition(this.selectionEnd + var1);
   }

   public void setCursorPosition(int var1) {
      this.cursorPosition = var1;
      int var2 = this.text.length();
      if (this.cursorPosition < 0) {
         this.cursorPosition = 0;
      }

      if (this.cursorPosition > var2) {
         this.cursorPosition = var2;
      }

      this.setSelectionPos(this.cursorPosition);
   }

   public void moveCursorToStart() {
      this.setCursorPosition(0);
   }

   public void moveCursorToEnd() {
      this.setCursorPosition(this.text.length());
   }

   public boolean matches(char var1, int var2) {
      if (this.isEnabled && this.isFocused) {
         switch (var1) {
            case '\u0001':
               this.moveCursorToEnd();
               this.setSelectionPos(0);
               return true;
            case '\u0003':
               GuiScreen.setClipboardString(this.getSelectedText());
               return true;
            case '\u0016':
               this.writeText(GuiScreen.getClipboardString());
               return true;
            case '\u0018':
               GuiScreen.setClipboardString(this.getSelectedText());
               this.writeText("");
               return true;
            default:
               switch (var2) {
                  case 14:
                     if (GuiScreen.isCtrlKeyDown()) {
                        this.deleteWords(-1);
                     } else {
                        this.deleteFromCursor(-1);
                     }

                     return true;
                  case 199:
                     if (GuiScreen.isShiftKeyDown()) {
                        this.setSelectionPos(0);
                     } else {
                        this.moveCursorToStart();
                     }

                     return true;
                  case 203:
                     if (GuiScreen.isShiftKeyDown()) {
                        if (GuiScreen.isCtrlKeyDown()) {
                           this.setSelectionPos(this.getNthWordFromPos(-1, this.getSelectionEnd()));
                        } else {
                           this.setSelectionPos(this.getSelectionEnd() - 1);
                        }
                     } else if (GuiScreen.isCtrlKeyDown()) {
                        this.setCursorPosition(this.getNthWordFromCursor(-1));
                     } else {
                        this.moveCursorBy(-1);
                     }

                     return true;
                  case 205:
                     if (GuiScreen.isShiftKeyDown()) {
                        if (GuiScreen.isCtrlKeyDown()) {
                           this.setSelectionPos(this.getNthWordFromPos(1, this.getSelectionEnd()));
                        } else {
                           this.setSelectionPos(this.getSelectionEnd() + 1);
                        }
                     } else if (GuiScreen.isCtrlKeyDown()) {
                        this.setCursorPosition(this.getNthWordFromCursor(1));
                     } else {
                        this.moveCursorBy(1);
                     }

                     return true;
                  case 207:
                     if (GuiScreen.isShiftKeyDown()) {
                        this.setSelectionPos(this.text.length());
                     } else {
                        this.moveCursorToEnd();
                     }

                     return true;
                  case 211:
                     if (GuiScreen.isCtrlKeyDown()) {
                        this.deleteWords(1);
                     } else {
                        this.deleteFromCursor(1);
                     }

                     return true;
                  default:
                     if (ChatAllowedCharacters.isAllowedCharacter(var1)) {
                        this.writeText(Character.toString(var1));
                        return true;
                     } else {
                        return false;
                     }
               }
         }
      } else {
         return false;
      }
   }

   public void mouseClicked(int var1, int var2, int var3) {
      boolean var4 = var1 >= this.xPosition && var1 < this.xPosition + this.width && var2 >= this.yPosition && var2 < this.yPosition + this.height;
      if (this.canLoseFocus) {
         this.setFocused(this.isEnabled && var4);
      }

      if (this.isFocused && var3 == 0) {
         int var5 = var1 - this.xPosition;
         if (this.backgroundEnabled) {
            var5 -= 4;
         }

         String var6 = this.fontRenderer.trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getInnerWidth());
         this.setCursorPosition(this.fontRenderer.trimStringToWidth(var6, var5).length() + this.lineScrollOffset);
      }

   }

   public void drawTextBox() {
      if (this.isVisible()) {
         if (this.isBackgroundEnabled()) {
            Gui.H((float)(this.xPosition - 1), (float)(this.yPosition - 1), (float)(this.xPosition + this.width + 1), (float)(this.yPosition + this.height + 1), -6250336);
            Gui.H((float)this.xPosition, (float)this.yPosition, (float)(this.xPosition + this.width), (float)(this.yPosition + this.height), -16777216);
         }

         int var2 = this.isEnabled ? this.enabledColor : this.disabledColor;
         int var3 = this.cursorPosition - this.lineScrollOffset;
         int var4 = this.selectionEnd - this.lineScrollOffset;
         String var5 = this.fontRenderer.trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getInnerWidth());
         boolean var6 = var3 >= 0 && var3 <= var5.length();
         boolean var7 = this.isFocused && this.cursorCounter / 6 % 2 == 0 && var6;
         int var8 = this.backgroundEnabled ? this.xPosition + 4 : this.xPosition;
         int var9 = this.backgroundEnabled ? this.yPosition + (this.height - 8) / 2 : this.yPosition;
         int var10 = var8;
         if (var4 > var5.length()) {
            var4 = var5.length();
         }

         if (var5.length() > 0) {
            if (var6) {
               var5.substring(0, var3);
            }

            var10 = Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(this.text.replaceAll("(?s).", "*"), (double)var8, (double)var9, var2);
         }

         boolean var11 = this.cursorPosition < this.text.length() || this.text.length() >= this.getMaxStringLength();
         int var12 = var10;
         if (!var6) {
            var12 = var3 > 0 ? var8 + this.width : var8;
         } else if (var11) {
            var12 = var10 - 1;
            --var10;
         }

         if (var5.length() > 0 && var6 && var3 < var5.length()) {
            Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var5.substring(var3), (double)var10, (double)var9, var2);
         }

         if (var7) {
            if (var11) {
               Gui.H((float)var12, (float)(var9 - 1), (float)(var12 + 1), (float)(var9 + 1 + this.fontRenderer.FONT_HEIGHT), -3092272);
            } else {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("_", (double)var12, (double)var9, var2);
            }
         }

         if (var4 != var3) {
            int var13 = var8 + this.fontRenderer.getStringWidthCached(var5.substring(0, var4));
            this.drawSelectionBox(var12, var9 - 1, var13 - 1, var9 + 1 + this.fontRenderer.FONT_HEIGHT);
         }
      }

   }

   public void drawSelectionBox(int var1, int var2, int var3, int var4) {
      if (var1 < var3) {
         int var5 = var1;
         var1 = var3;
         var3 = var5;
      }

      if (var2 < var4) {
         int var7 = var2;
         var2 = var4;
         var4 = var7;
      }

      Tessellator var8 = Tessellator.getInstance();
      WorldRenderer var6 = var8.getWorldRenderer();
      GL11.glColor4f(0.0F, 0.0F, 255.0F, 255.0F);
      GL11.glDisable(3553);
      GL11.glEnable(3058);
      GL11.glLogicOp(5387);
      var6.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
      var6.pos((double)var1, (double)var4, (double)0.0F).w();
      var6.pos((double)var3, (double)var4, (double)0.0F).w();
      var6.pos((double)var3, (double)var2, (double)0.0F).w();
      var6.pos((double)var1, (double)var2, (double)0.0F).w();
      var8.draw();
      GL11.glDisable(3058);
      GL11.glEnable(3553);
   }

   public void setMaxStringLength(int var1) {
      this.maxStringLength = var1;
      if (this.text.length() > var1) {
         this.text = this.text.substring(0, var1);
      }

   }

   public int getMaxStringLength() {
      return this.maxStringLength;
   }

   public int getCursorPosition() {
      return this.cursorPosition;
   }

   public boolean isBackgroundEnabled() {
      return this.backgroundEnabled;
   }

   public void setBackgroundEnabled(boolean var1) {
      this.backgroundEnabled = var1;
   }

   public void setEnabledColor(int var1) {
      this.enabledColor = var1;
   }

   public void setFocused(boolean var1) {
      if (var1 && !this.isFocused) {
         this.cursorCounter = 0;
      }

      this.isFocused = var1;
   }

   public boolean isFocused() {
      return this.isFocused;
   }

   public int getSelectionEnd() {
      return this.selectionEnd;
   }

   public int getInnerWidth() {
      return this.isBackgroundEnabled() ? this.width - 8 : this.width;
   }

   public void setSelectionPos(int var1) {
      int var3 = this.text.length();
      if (var1 > var3) {
         var1 = var3;
      }

      if (var1 < 0) {
         var1 = 0;
      }

      this.selectionEnd = var1;
      if (this.fontRenderer != null) {
         if (this.lineScrollOffset > var3) {
            this.lineScrollOffset = var3;
         }

         int var4 = this.getInnerWidth();
         String var5 = this.fontRenderer.trimStringToWidth(this.text.substring(this.lineScrollOffset), var4);
         int var6 = var5.length() + this.lineScrollOffset;
         if (var1 == this.lineScrollOffset) {
            this.lineScrollOffset -= this.fontRenderer.trimStringToWidth(this.text, var4, true).length();
         }

         if (var1 > var6) {
            this.lineScrollOffset += var1 - var6;
         } else if (var1 <= this.lineScrollOffset) {
            this.lineScrollOffset -= this.lineScrollOffset - var1;
         }

         if (this.lineScrollOffset < 0) {
            this.lineScrollOffset = 0;
         }

         if (this.lineScrollOffset > var3) {
            this.lineScrollOffset = var3;
         }
      }

   }

   public void setCanLoseFocus(boolean var1) {
      this.canLoseFocus = var1;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean var1) {
      this.visible = var1;
   }
}
