package exhibition.gui.click.virtue.component.slot.option.types;

import client.gui.component.OptionGroup;
import client.module.Module;
import client.util.Setting;
import client.util.ShapeUtil;
import exhibition.Client;
import exhibition.gui.click.virtue.VirtueClickGui;
import org.lwjgl.input.Keyboard;

public class KeybindOptionSlot extends OptionGroup {
   public static final double LABEL_GAP = (double)6.0F;
   public static final double VALUE_PADDING = (double)4.0F;
   public Module module;

   public KeybindOptionSlot(Module var1, double var2, double var4, double var6, double var8) {
      super((Setting)null, var2, var4, var6, var8);
      this.module = var1;
   }

   public void render(int var1, int var2) {
      ShapeUtil.drawBorderedRect(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), (double)0.5F, ShapeUtil.interpolateColor(-13421773, -16777216, VirtueClickGui.getINSTANCE().isAwaitingKeybind() ? (this.matches(var1, var2) ? 0.6F : 0.7F) : (this.matches(var1, var2) ? 0.8F : 1.0F)), -15658735);
      ShapeUtil.drawRect(this.getVal() + (double)1.0F, this.getVal_2() + (double)0.5F, this.getVal() + this.getVal_3() - (double)1.0F, this.getVal_2() + (double)1.0F, VirtueClickGui.getINSTANCE().isAwaitingKeybind() ? 536870912 : 553648127);
      Client.fontRenderer.drawCenteredString("Bind", this.getVal() + this.getVal_3() / (double)2.0F, this.getVal_2() + (double)0.5F + this.getVal_4() / (double)2.0F - (double)(Client.fontRenderer.FONT_HEIGHT / 2), -1);
      double var5 = (double)Client.fontRenderer.getStringWidthCached(this.module.getKeybind().getKeyCode() < 0 ? "None" : Keyboard.getKeyName(this.module.getKeybind().getKeyCode())) + (double)16.0F;
      double var7 = this.getVal() + this.getVal_3() + (double)6.0F;
      double var9 = this.getVal() + this.getVal_3() + (double)6.0F + var5;
      int[] var11 = new int[]{-14540254, -14540254, ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F), ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F)};
      int[] var12 = new int[]{ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), -15658735, -15658735};
      ShapeUtil.drawGradientRectWithBorder(var7, this.getVal_2(), var9, this.getVal_2() + this.getVal_4(), var11, var12, (double)0.5F);
      ShapeUtil.drawRect(var7 + (double)1.0F, this.getVal_2() + (double)0.5F, var9 - (double)1.0F, this.getVal_2() + (double)1.0F, 553648127);
      Client.fontRenderer.drawCenteredScaledString(this.module.getKeybind().getKeyCode() < 0 ? "None" : Keyboard.getKeyName(this.module.getKeybind().getKeyCode()), var7 + var5 / (double)2.0F, this.getVal_2() + this.getVal_4() / (double)2.0F + (double)1.5F, -1, 1.1);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      if (this.matches(var1, var2) && var3 == 0) {
         VirtueClickGui.getINSTANCE().setAwaitingKeybind(!VirtueClickGui.getINSTANCE().isAwaitingKeybind());
      }

   }

   public void mouseClickMove(int var1, int var2, int var3) {
   }

   public void mouseReleased(int var1, int var2, int var3) {
   }

   public void keyTyped(int var1, char var2) {
      if (VirtueClickGui.getINSTANCE().isAwaitingKeybind() && var1 == 1) {
         this.module.getKeybind().setKeyCode(-1);
         VirtueClickGui.getINSTANCE().setAwaitingKeybind(false);
      } else if (VirtueClickGui.getINSTANCE().isAwaitingKeybind()) {
         this.module.getKeybind().setKeyCode(var1);
         VirtueClickGui.getINSTANCE().setAwaitingKeybind(false);
      }

   }
}
