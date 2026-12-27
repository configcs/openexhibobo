package client.gui.component;

import client.gui.GuiShaderOptions;
import client.minecraft.ShaderOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;

public class OptionSlider extends ModuleOptionButton {
   public float sliderRatio = 1.0F;
   public boolean isDragging;
   public ShaderOption shaderOption = null;

   public OptionSlider(int var1, int var2, int var3, int var4, int var5, ShaderOption var6, String var7) {
      super(var1, var2, var3, var4, var5, var6, var7);
      this.shaderOption = var6;
      this.sliderRatio = var6.getValueFraction();
      this.displayString = GuiShaderOptions.getOptionDisplayString(var6, this.width);
   }

   public int getHoverState(boolean var1) {
      return 0;
   }

   public void mouseDragged(Minecraft var1, int var2, int var3) {
      if (this.visible) {
         if (this.isDragging && !GuiScreen.isShiftKeyDown()) {
            this.sliderRatio = (float)(var2 - (this.xPosition + 4)) / (float)(this.width - 8);
            this.sliderRatio = MathHelper.clamp_float(this.sliderRatio, 0.0F, 1.0F);
            this.shaderOption.setValueFraction(this.sliderRatio);
            this.sliderRatio = this.shaderOption.getValueFraction();
            this.displayString = GuiShaderOptions.getOptionDisplayString(this.shaderOption, this.width);
         }

         var1.getTextureManager().bindTexture(buttonTextures);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect(this.xPosition + (int)(this.sliderRatio * (float)(this.width - 8)), this.yPosition, 0, 66, 4, 20);
         this.drawTexturedModalRect(this.xPosition + (int)(this.sliderRatio * (float)(this.width - 8)) + 4, this.yPosition, 196, 66, 4, 20);
      }

   }

   public boolean mousePressed(Minecraft var1, int var2, int var3) {
      if (super.mousePressed(var1, var2, var3)) {
         this.sliderRatio = (float)(var2 - (this.xPosition + 4)) / (float)(this.width - 8);
         this.sliderRatio = MathHelper.clamp_float(this.sliderRatio, 0.0F, 1.0F);
         this.shaderOption.setValueFraction(this.sliderRatio);
         this.displayString = GuiShaderOptions.getOptionDisplayString(this.shaderOption, this.width);
         this.isDragging = true;
         return true;
      } else {
         return false;
      }
   }

   public void mouseReleased(int var1, int var2) {
      this.isDragging = false;
   }

   public void refresh() {
      this.sliderRatio = this.shaderOption.getValueFraction();
   }

   public boolean isClickable() {
      return false;
   }
}
