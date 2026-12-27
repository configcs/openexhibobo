package client.gui.component;

import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.RenderUtil;
import client.util.SmoothValue;
import exhibition.Client;
import net.minecraft.client.Minecraft;

public class ProgressBar {
   public double x;
   public double y;
   public double width;
   public double height;
   public SmoothValue smoothValue;
   public double progress;

   public ProgressBar(double var1, double var3, double var5, double var7) {
      this.x = var1;
      this.y = var3;
      this.width = var5;
      this.height = var7;
      this.progress = (double)0.0F;
      this.smoothValue = new SmoothValue(var1, (double)0.0F);
   }

   public void render() {
      this.smoothValue.updateWithSpeed((this.width - (double)2.0F) * this.getVal_5(), (double)0.0F, (double)3.0F);
      RenderUtil.drawBorderedRect(this.x, this.y, this.x + this.width, this.y + this.height, (double)1.0F, ColorUtil.grayscale(22, 100), ColorUtil.grayscale(0, 125));
      RenderUtil.drawRectImmediate(this.x + (double)1.0F, this.y + (double)1.0F, this.x + (double)1.0F + (double)this.smoothValue.getPrimaryValue(), this.y + this.height - (double)1.0F, ColorUtil.toArgb(60, 255, 60, 200));
      double var10000 = MathUtil.round(this.getVal_5(), 2);
      String var2 = (int)(var10000 * (double)100.0F) + "%";
      Client.ensureFontsInitialized();
      if (Client.fontManager_2 != null) {
         Client.fontManager_2.drawStringWithShadow(var2, (double)((float)(this.x + this.width) + 2.0F), (double)((float)this.y - 0.5F), ColorUtil.grayscale(255));
      } else {
         double var10002 = (double)((float)(this.x + this.width) + 2.0F);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var2, var10002, (double)((float)this.y - 0.5F), ColorUtil.grayscale(255));
      }

   }

   public void setVal_5(double var1) {
      this.progress = var1;
   }

   public double getVal_5() {
      return this.progress;
   }

   public void setPosition(double var1, double var3) {
      this.smoothValue.setVal((this.width - (double)2.0F) * this.getVal_5());
      this.x = var1;
      this.y = var3;
   }
}
