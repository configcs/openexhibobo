package exhibition.gui.click.virtue.component.slot.option.types;

import client.gui.component.BooleanOptionButton;
import client.module.Module;
import client.util.Setting;
import client.util.ShapeUtil;
import exhibition.Client;

public class VisibilityOptionSlot extends BooleanOptionButton {
   public Module module;
   public static final String HIDDEN = "Hidden";

   public VisibilityOptionSlot(Module var1, double var2, double var4, double var6, double var8) {
      super((Setting)null, var2, var4, var6, var8);
      this.module = var1;
   }

   public void render(int var1, int var2) {
      ShapeUtil.drawBorderedRect(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), (double)0.5F, ShapeUtil.interpolateColor(-13421773, -16777216, this.module.isHidden() ? (this.matches(var1, var2) ? 0.6F : 0.7F) : (this.matches(var1, var2) ? 0.8F : 1.0F)), -15658735);
      ShapeUtil.drawRect(this.getVal() + (double)1.0F, this.getVal_2() + (double)0.5F, this.getVal() + this.getVal_3() - (double)1.0F, this.getVal_2() + (double)1.0F, this.module.isHidden() ? 536870912 : 553648127);
      Client.fontRenderer.drawCenteredString("Hidden", this.getVal() + this.getVal_3() / (double)2.0F, this.getVal_2() + (double)0.5F + this.getVal_4() / (double)2.0F - (double)(Client.fontRenderer.FONT_HEIGHT / 2), -1);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      if (var3 == 0) {
         this.module.setHidden(!this.module.isHidden());
      }

   }

   public void mouseClickMove(int var1, int var2, int var3) {
   }

   public void mouseReleased(int var1, int var2, int var3) {
   }

   public void keyTyped(int var1, char var2) {
   }
}
