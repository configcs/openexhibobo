package client.gui.click.component;

import client.gui.component.OptionGroup;
import client.util.Setting;
import client.util.ShapeUtil;
import exhibition.Client;

public class NumberSettingWidget extends OptionGroup {
   public static final double TEXT_PADDING = (double)6.0F;
   public static final double TRACK_INSET = (double)4.0F;
   public boolean isDragging;

   public NumberSettingWidget(Setting var1, double var2, double var4, double var6, double var8) {
      super(var1, var2, var4, var6, var8);
   }

   public void render(int var1, int var2) {
      double var4 = (this.getVal_3() - (double)2.0F) * (((double)((Number)this.getSetting().getValue()).floatValue() - this.getSetting().getVal_2()) / (this.getSetting().getVal_3() - this.getSetting().getVal_2()));
      ShapeUtil.drawBorderedRect(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), (double)0.5F, ShapeUtil.interpolateColor(-13421773, -16777216, 0.6F), -15658735);
      ShapeUtil.drawRect(this.getVal() + (double)1.0F, this.getVal_2() + (double)0.5F, this.getVal() + this.getVal_3() - (double)1.0F, this.getVal_2() + (double)1.0F, 536870912);
      ShapeUtil.drawRect(this.getVal() + (double)0.5F, this.getVal_2() + (double)0.5F, this.getVal() + var4 + (double)1.5F, this.getVal_2() + this.getVal_4() - (double)0.5F, -1259146510);
      Client.fontRenderer.drawCenteredString(this.getSetting().getDisplayName(), this.getVal() + this.getVal_3() / (double)2.0F, this.getVal_2() + (double)0.5F + this.getVal_4() / (double)2.0F - (double)(Client.fontRenderer.FONT_HEIGHT / 2), -1);
      double var7 = (double)Client.fontRenderer.getStringWidthCached("" + ((Number)this.getSetting().getValue()).floatValue()) + (double)16.0F;
      double var9 = this.getVal() + this.getVal_3() + (double)6.0F;
      double var11 = this.getVal() + this.getVal_3() + (double)6.0F + var7;
      int[] var13 = new int[]{-14540254, -14540254, ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F), ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F)};
      int[] var14 = new int[]{ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), -15658735, -15658735};
      ShapeUtil.drawGradientRectWithBorder(var9, this.getVal_2(), var11, this.getVal_2() + this.getVal_4(), var13, var14, (double)0.5F);
      ShapeUtil.drawRect(var9 + (double)1.0F, this.getVal_2() + (double)0.5F, var11 - (double)1.0F, this.getVal_2() + (double)1.0F, 553648127);
      Client.fontRenderer.drawCenteredScaledString("" + ((Number)this.getSetting().getValue()).floatValue(), var9 + var7 / (double)2.0F, this.getVal_2() + this.getVal_4() / (double)2.0F + (double)1.5F, -1, 1.1);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      if (this.matches(var1, var2)) {
         double var4 = this.getSetting().getVal_2();
         double var6 = this.getSetting().getVal_3();
         double var8 = this.getSetting().getVal();
         double var10 = (double)var1 - (this.getVal() + (double)1.0F);
         double var12 = var10 / (this.getVal_3() - (double)2.0F);
         var12 = Math.min(Math.max((double)0.0F, var12), (double)1.0F);
         double var14 = (var6 - var4) * var12;
         double var16 = var4 + var14;
         var16 = (double)Math.round(var16 * ((double)1.0F / var8)) / ((double)1.0F / var8);
         this.getSetting().setValue(var16);
         this.isDragging = true;
      }

   }

   public void mouseClickMove(int var1, int var2, int var3) {
      if (this.isDragging && this.matches(var1, var2)) {
         double var4 = this.getSetting().getVal_2();
         double var6 = this.getSetting().getVal_3();
         double var8 = this.getSetting().getVal();
         double var10 = (double)var1 - (this.getVal() + (double)1.0F);
         double var12 = var10 / (this.getVal_3() - (double)2.0F);
         var12 = Math.min(Math.max((double)0.0F, var12), (double)1.0F);
         double var14 = (var6 - var4) * var12;
         double var16 = var4 + var14;
         var16 = (double)Math.round(var16 * ((double)1.0F / var8)) / ((double)1.0F / var8);
         this.getSetting().setValue(var16);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      this.isDragging = false;
   }

   public void keyTyped(int var1, char var2) {
   }
}
