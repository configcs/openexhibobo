package client.gui.component;

import client.util.ShapeUtil;
import exhibition.Client;
import exhibition.gui.click.virtue.VirtueClickGui;
import java.util.Iterator;

public class Handle extends Component {
   public static final float HANDLE_PADDING = 1.5F;
   public static final double BORDER_RADIUS = (double)2.0F;
   public static final double TEXT_SCALE = 1.1;
   public static final int GRADIENT_START_COLOR = -13290187;
   public static final int GRADIENT_END_COLOR = -14803426;
   public String title;

   public Handle(String var1, double var2, double var4, double var6, double var8) {
      super((Object)null, var2, var4, var6, var8);
      this.title = var1;
   }

   public void renderHandle(int var1, int var2, boolean var3) {
      int[] var5 = new int[]{-14540254, -14540254, ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F), ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F)};
      int[] var6 = new int[]{ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), -15658735, -15658735};
      ShapeUtil.drawGradientRectWithBorder(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), var5, var6, (double)0.5F);
      ShapeUtil.drawRect(this.getVal() + (double)1.0F, this.getVal_2() + (double)0.5F, this.getVal() + this.getVal_3() - (double)1.0F, this.getVal_2() + (double)1.0F, 553648127);
      Client.fontRenderer.drawCenteredString(this.title, (double)((float)(this.getVal() + this.getVal_3() / (double)2.0F)), (double)((float)(this.getVal_2() + this.getVal_4() / (double)2.0F)) - (double)3.5F, -1);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var5 = VirtueClickGui.getINSTANCE().getCopyOnWriteArrayList().iterator();
      if (var5.hasNext()) {
         client.gui.click.Panel var6 = (client.gui.click.Panel)var5.next();
         var6.setDragging(false);
      }

      if (var3 == 0) {
         ((client.gui.click.Panel)this.getObj()).setValArray(new double[]{(double)var1 - ((client.gui.click.Panel)this.getObj()).getVal(), (double)var2 - ((client.gui.click.Panel)this.getObj()).getVal_2()});
         ((client.gui.click.Panel)this.getObj()).setDragging(true);
      }

      if (var3 == 1) {
         ((client.gui.click.Panel)this.getObj()).setExpanded(!((client.gui.click.Panel)this.getObj()).isExpanded());
      }

   }

   public void mouseClickMove(int var1, int var2, int var3) {
      if (var3 == 0) {
         ((client.gui.click.Panel)this.getObj()).mouseClickMove(var1, var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      if (var3 == 0) {
         for(client.gui.click.Panel var6 : client.util.DecompilerRuntime.<client.gui.click.Panel>asIterable(VirtueClickGui.getINSTANCE().getCopyOnWriteArrayList())) {
            var6.setDragging(false);
         }
      }

   }

   public void render(int var1, int var2) {
   }

   public void keyTyped(int var1, char var2) {
   }
}
