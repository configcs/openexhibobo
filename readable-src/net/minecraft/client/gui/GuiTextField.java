package net.minecraft.client.gui;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.MathHelper;

public class GuiTextField extends Gui {
   public final int id;
   public final FontRenderer fontRendererInstance;
   public int xPosition;
   public int K;
   public int width;
   public int d;
   public String text = "";
   public int maxStringLength = 32;
   public int cursorCounter;
   public boolean enableBackgroundDrawing = true;
   public boolean canLoseFocus = true;
   public boolean isFocused;
   public boolean isEnabled = true;
   public int lineScrollOffset;
   public int cursorPosition;
   public int selectionEnd;
   public int B = 14737632;
   public int Q = 7368816;
   public boolean w = true;
   public GuiPageButtonList$GuiResponder U;
   public Predicate validator = Predicates.alwaysTrue();

   public GuiTextField(int var1, FontRenderer var2, int var3, int var4, int var5, int var6) {
      this.id = var1;
      this.fontRendererInstance = var2;
      this.xPosition = var3;
      this.K = var4;
      this.width = var5;
      this.d = var6;
   }

   public void e(GuiPageButtonList$GuiResponder var1) {
      this.U = var1;
   }

   public void updateCursorCounter() {
      ++this.cursorCounter;
   }

   public void setText(String var1) {
      if (this.validator.apply(var1)) {
         if (var1.length() > this.maxStringLength) {
            this.text = var1.substring(0, this.maxStringLength);
         } else {
            this.text = var1;
         }

         this.setCursorPositionEnd();
      }

   }

   public String getText() {
      return this.text;
   }

   public String getSelectedText() {
      int var1 = this.cursorPosition < this.selectionEnd ? this.cursorPosition : this.selectionEnd;
      int var2 = this.cursorPosition < this.selectionEnd ? this.selectionEnd : this.cursorPosition;
      return this.text.substring(var1, var2);
   }

   public void setValidator(Predicate var1) {
      this.validator = var1;
   }

   public void writeText(String var1) {
      String var3 = "";
      String var4 = ChatAllowedCharacters.filterAllowedCharacters(var1);
      int var5 = this.cursorPosition < this.selectionEnd ? this.cursorPosition : this.selectionEnd;
      int var6 = this.cursorPosition < this.selectionEnd ? this.selectionEnd : this.cursorPosition;
      int var7 = this.maxStringLength - this.text.length() - (var5 - var6);
      int var8 = 0;
      if (this.text.length() > 0) {
         var3 = var3 + this.text.substring(0, var5);
      }

      if (var7 < var4.length()) {
         var3 = var3 + var4.substring(0, var7);
         var8 = var7;
      } else {
         var3 = var3 + var4;
         var8 = var4.length();
      }

      if (this.text.length() > 0 && var6 < this.text.length()) {
         var3 = var3 + this.text.substring(var6);
      }

      if (this.validator.apply(var3)) {
         this.text = var3;
         this.moveCursorBy(var5 - this.selectionEnd + var8);
         if (this.U != null) {
            this.U.x(this.id, this.text);
         }
      }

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

            if (this.validator.apply(var6)) {
               this.text = var6;
               if (var3) {
                  this.moveCursorBy(var1);
               }

               if (this.U != null) {
                  this.U.x(this.id, this.text);
               }
            }
         }
      }

   }

   public int getId() {
      return this.id;
   }

   public int getNthWordFromCursor(int var1) {
      return this.getNthWordFromPos(var1, this.getCursorPosition());
   }

   public int getNthWordFromPos(int var1, int var2) {
      return this.S(var1, var2, true);
   }

   public int S(int var1, int var2, boolean var3) {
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
      this.cursorPosition = MathHelper.clamp_int(this.cursorPosition, 0, var2);
      this.setSelectionPos(this.cursorPosition);
   }

   public void setCursorPositionZero() {
      this.setCursorPosition(0);
   }

   public void setCursorPositionEnd() {
      this.setCursorPosition(this.text.length());
   }

   public boolean textboxKeyTyped(char var1, int var2) {
      if (!this.isFocused) {
         return false;
      } else if (GuiScreen.isKeyComboCtrlA(var2)) {
         this.setCursorPositionEnd();
         this.setSelectionPos(0);
         return true;
      } else if (GuiScreen.isKeyComboCtrlC(var2)) {
         GuiScreen.setClipboardString(this.getSelectedText());
         return true;
      } else if (GuiScreen.isKeyComboCtrlV(var2)) {
         if (this.isEnabled) {
            this.writeText(GuiScreen.getClipboardString());
         }

         return true;
      } else if (GuiScreen.isKeyComboCtrlX(var2)) {
         GuiScreen.setClipboardString(this.getSelectedText());
         if (this.isEnabled) {
            this.writeText("");
         }

         return true;
      } else {
         switch (var2) {
            case 14:
               if (GuiScreen.isCtrlKeyDown()) {
                  if (this.isEnabled) {
                     this.deleteWords(-1);
                  }
               } else if (this.isEnabled) {
                  this.deleteFromCursor(-1);
               }

               return true;
            case 199:
               if (GuiScreen.isShiftKeyDown()) {
                  this.setSelectionPos(0);
               } else {
                  this.setCursorPositionZero();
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
                  this.setCursorPositionEnd();
               }

               return true;
            case 211:
               if (GuiScreen.isCtrlKeyDown()) {
                  if (this.isEnabled) {
                     this.deleteWords(1);
                  }
               } else if (this.isEnabled) {
                  this.deleteFromCursor(1);
               }

               return true;
            default:
               if (ChatAllowedCharacters.isAllowedCharacter(var1)) {
                  if (this.isEnabled) {
                     this.writeText(Character.toString(var1));
                  }

                  return true;
               } else {
                  return false;
               }
         }
      }
   }

   public void mouseClicked(int var1, int var2, int var3) {
      boolean var4 = var1 >= this.xPosition && var1 < this.xPosition + this.width && var2 >= this.K && var2 < this.K + this.d;
      if (this.canLoseFocus) {
         this.setFocused(var4);
      }

      if (this.isFocused && var4 && var3 == 0) {
         int var5 = var1 - this.xPosition;
         if (this.enableBackgroundDrawing) {
            var5 -= 4;
         }

         String var6 = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
         this.setCursorPosition(this.fontRendererInstance.trimStringToWidth(var6, var5).length() + this.lineScrollOffset);
      }

   }

   public void drawTextBox() {
      if (this.l()) {
         if (this.getEnableBackgroundDrawing()) {
            H((float)(this.xPosition - 1), (float)(this.K - 1), (float)(this.xPosition + this.width + 1), (float)(this.K + this.d + 1), -6250336);
            H((float)this.xPosition, (float)this.K, (float)(this.xPosition + this.width), (float)(this.K + this.d), -16777216);
         }

         int var2 = this.isEnabled ? this.B : this.Q;
         int var3 = this.cursorPosition - this.lineScrollOffset;
         int var4 = this.selectionEnd - this.lineScrollOffset;
         String var5 = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
         boolean var6 = var3 >= 0 && var3 <= var5.length();
         boolean var7 = this.isFocused && this.cursorCounter / 6 % 2 == 0 && var6;
         int var8 = this.enableBackgroundDrawing ? this.xPosition + 4 : this.xPosition;
         int var9 = this.enableBackgroundDrawing ? this.K + (this.d - 8) / 2 : this.K;
         int var10 = var8;
         if (var4 > var5.length()) {
            var4 = var5.length();
         }

         if (var5.length() > 0) {
            String var11 = var6 ? var5.substring(0, var3) : var5;
            var10 = this.fontRendererInstance.drawStringWithShadow(var11, (double)((float)var8), (double)((float)var9), var2);
         }

         boolean var15 = this.cursorPosition < this.text.length() || this.text.length() >= this.getMaxStringLength();
         int var12 = var10;
         if (!var6) {
            var12 = var3 > 0 ? var8 + this.width : var8;
         } else if (var15) {
            var12 = var10 - 1;
            --var10;
         }

         if (var5.length() > 0 && var6 && var3 < var5.length()) {
            var10 = this.fontRendererInstance.drawStringWithShadow(var5.substring(var3), (double)((float)var10), (double)((float)var9), var2);
         }

         if (var7) {
            if (var15) {
               Gui.H((float)var12, (float)(var9 - 1), (float)(var12 + 1), (float)(var9 + 1 + this.fontRendererInstance.FONT_HEIGHT), -3092272);
            } else {
               this.fontRendererInstance.drawStringWithShadow("_", (double)((float)var12), (double)((float)var9), var2);
            }
         }

         if (var4 != var3) {
            int var13 = var8 + this.fontRendererInstance.getStringWidthCached(var5.substring(0, var4));
            this.drawCursorVertical(var12, var9 - 1, var13 - 1, var9 + 1 + this.fontRendererInstance.FONT_HEIGHT);
         }
      }

   }

   public void drawCursorVertical(int var1, int var2, int var3, int var4) {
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

      if (var3 > this.xPosition + this.width) {
         var3 = this.xPosition + this.width;
      }

      if (var1 > this.xPosition + this.width) {
         var1 = this.xPosition + this.width;
      }

      Tessellator var8 = Tessellator.getInstance();
      WorldRenderer var6 = var8.getWorldRenderer();
      GlStateManager.color(0.0F, 0.0F, 255.0F, 255.0F);
      GlStateManager.disableTexture2D();
      GlStateManager.enableColorLogic();
      GlStateManager.colorLogicOp(5387);
      var6.begin(7, DefaultVertexFormats.POSITION);
      var6.pos((double)var1, (double)var4, (double)0.0F).w();
      var6.pos((double)var3, (double)var4, (double)0.0F).w();
      var6.pos((double)var3, (double)var2, (double)0.0F).w();
      var6.pos((double)var1, (double)var2, (double)0.0F).w();
      var8.draw();
      GlStateManager.disableColorLogic();
      GlStateManager.enableTexture2D();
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

   public boolean getEnableBackgroundDrawing() {
      return this.enableBackgroundDrawing;
   }

   public void setEnableBackgroundDrawing(boolean var1) {
      this.enableBackgroundDrawing = var1;
   }

   public void d(int var1) {
      this.B = var1;
   }

   public void G(int var1) {
      this.Q = var1;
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

   public void setEnabled(boolean var1) {
      this.isEnabled = var1;
   }

   public int getSelectionEnd() {
      return this.selectionEnd;
   }

   public int getWidth() {
      return this.getEnableBackgroundDrawing() ? this.width - 8 : this.width;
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
      if (this.fontRendererInstance != null) {
         if (this.lineScrollOffset > var3) {
            this.lineScrollOffset = var3;
         }

         int var4 = this.getWidth();
         String var5 = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), var4);
         int var6 = var5.length() + this.lineScrollOffset;
         if (var1 == this.lineScrollOffset) {
            this.lineScrollOffset -= this.fontRendererInstance.trimStringToWidth(this.text, var4, true).length();
         }

         if (var1 > var6) {
            this.lineScrollOffset += var1 - var6;
         } else if (var1 <= this.lineScrollOffset) {
            this.lineScrollOffset -= this.lineScrollOffset - var1;
         }

         this.lineScrollOffset = MathHelper.clamp_int(this.lineScrollOffset, 0, var3);
      }

   }

   public void setCanLoseFocus(boolean var1) {
      this.canLoseFocus = var1;
   }

   public boolean l() {
      return this.w;
   }

   public void t(boolean var1) {
      this.w = var1;
   }
}
