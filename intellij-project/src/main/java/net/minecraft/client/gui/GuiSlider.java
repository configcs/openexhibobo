package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

public class GuiSlider extends GuiButton {
   public float sliderPosition = 1.0F;
   public boolean isMouseDown;
   public String name;
   public final float o;
   public final float w;
   public final GuiPageButtonList$GuiResponder responder;
   public GuiSlider$FormatHelper formatHelper;
   public static final String b = ": ";

   public GuiSlider(GuiPageButtonList$GuiResponder var1, int var2, int var3, int var4, String var5, float var6, float var7, float var8, GuiSlider$FormatHelper var9) {
      super(var2, var3, var4, 150, 20, "");
      this.name = var5;
      this.o = var6;
      this.w = var7;
      this.sliderPosition = (var8 - var6) / (var7 - var6);
      this.formatHelper = var9;
      this.responder = var1;
      this.displayString = this.getDisplayString();
   }

   public float s() {
      return this.o + (this.w - this.o) * this.sliderPosition;
   }

   public void W(float var1, boolean var2) {
      this.sliderPosition = (var1 - this.o) / (this.w - this.o);
      this.displayString = this.getDisplayString();
      if (var2) {
         this.responder.onTick(this.id, this.s());
      }

   }

   public float U() {
      return this.sliderPosition;
   }

   public String getDisplayString() {
      return this.formatHelper == null ? I18n.format(this.name, new Object[0]) + ": " + this.s() : this.formatHelper.getText(this.id, I18n.format(this.name, new Object[0]), this.s());
   }

   public int getHoverState(boolean var1) {
      return 0;
   }

   public void mouseDragged(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         if (this.isMouseDown) {
            this.sliderPosition = (float)(var2 - (this.xPosition + 4)) / (float)(this.width - 8);
            if (this.sliderPosition < 0.0F) {
               this.sliderPosition = 0.0F;
            }

            if (this.sliderPosition > 1.0F) {
               this.sliderPosition = 1.0F;
            }

            this.displayString = this.getDisplayString();
            this.responder.onTick(this.id, this.s());
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect(this.xPosition + (int)(this.sliderPosition * (float)(this.width - 8)), this.yPosition, 0, 66, 4, 20);
         this.drawTexturedModalRect(this.xPosition + (int)(this.sliderPosition * (float)(this.width - 8)) + 4, this.yPosition, 196, 66, 4, 20);
      }

   }

   public void R(float var1) {
      this.sliderPosition = var1;
      this.displayString = this.getDisplayString();
      this.responder.onTick(this.id, this.s());
   }

   public boolean mousePressed(Minecraft var1, int var2, int var3) {
      if (super.mousePressed(var1, var2, var3)) {
         this.sliderPosition = (float)(var2 - (this.xPosition + 4)) / (float)(this.width - 8);
         if (this.sliderPosition < 0.0F) {
            this.sliderPosition = 0.0F;
         }

         if (this.sliderPosition > 1.0F) {
            this.sliderPosition = 1.0F;
         }

         this.displayString = this.getDisplayString();
         this.responder.onTick(this.id, this.s());
         this.isMouseDown = true;
         return true;
      } else {
         return false;
      }
   }

   public void mouseReleased(int var1, int var2) {
      this.isMouseDown = false;
   }
}
