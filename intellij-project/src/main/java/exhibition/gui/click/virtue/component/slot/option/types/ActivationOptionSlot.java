package exhibition.gui.click.virtue.component.slot.option.types;

import client.gui.component.BooleanOptionButton;
import client.module.Module;
import client.util.Setting;
import client.util.ShapeUtil;
import exhibition.Client;

public class ActivationOptionSlot extends BooleanOptionButton {
   public Module module;

   public ActivationOptionSlot(Module var1, double var2, double var4, double var6, double var8) {
      super((Setting)null, var2, var4, var6, var8);
      this.module = var1;
   }

   public void render(int var1, int var2) {
      ShapeUtil.drawBorderedRect(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), (double)0.5F, ShapeUtil.interpolateColor(-13421773, -16777216, this.module.isHoldMode() ? (this.matches(var1, var2) ? 0.6F : 0.7F) : (this.matches(var1, var2) ? 0.8F : 1.0F)), -15658735);
      ShapeUtil.drawRect(this.getVal() + (double)1.0F, this.getVal_2() + (double)0.5F, this.getVal() + this.getVal_3() - (double)1.0F, this.getVal_2() + (double)1.0F, this.module.isHoldMode() ? 536870912 : 553648127);
      Client.fontRenderer.drawCenteredString("Activation", this.getVal() + this.getVal_3() / (double)2.0F, this.getVal_2() + (double)0.5F + this.getVal_4() / (double)2.0F - (double)(Client.fontRenderer.FONT_HEIGHT / 2), -1);
      double var4 = (double)Client.fontRenderer.getStringWidthCached(this.module.isHoldMode() ? "On Hold" : "On Press") + (double)16.0F;
      double var6 = this.getVal() + this.getVal_3() + (double)6.0F;
      double var8 = this.getVal() + this.getVal_3() + (double)6.0F + var4;
      int[] var10 = new int[]{-14540254, -14540254, ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F), ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F)};
      int[] var11 = new int[]{ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), -15658735, -15658735};
      ShapeUtil.drawGradientRectWithBorder(var6, this.getVal_2(), var8, this.getVal_2() + this.getVal_4(), var10, var11, (double)0.5F);
      ShapeUtil.drawRect(var6 + (double)1.0F, this.getVal_2() + (double)0.5F, var8 - (double)1.0F, this.getVal_2() + (double)1.0F, 553648127);
      Client.fontRenderer.drawCenteredScaledString(this.module.isHoldMode() ? "Hold" : "Press", var6 + var4 / (double)2.0F, this.getVal_2() + this.getVal_4() / (double)2.0F + (double)1.5F, -1, 1.1);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      if (var3 == 0) {
         this.module.setHoldMode(!this.module.isHoldMode());
      }

   }

   public void mouseClickMove(int var1, int var2, int var3) {
   }

   public void mouseReleased(int var1, int var2, int var3) {
   }

   public void keyTyped(int var1, char var2) {
   }
}
