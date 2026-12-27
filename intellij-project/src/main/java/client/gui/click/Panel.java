package client.gui.click;

import client.gui.component.Component;
import client.gui.component.Handle;
import java.util.ArrayList;
import java.util.List;

public abstract class Panel extends Component {
   public static final int COLOR_LIGHT;
   public static final int COLOR_DARK;
   public static final int COLOR_DARKEST;
   public static final int HANDLE_HEIGHT;
   public List widgets = new ArrayList();
   public Handle handle;
   public double[] valArray;
   public boolean expanded;
   public boolean dragging;

   public Panel(Object var1, double var2, double var4, double var6, double var8, Handle var10) {
      super(var1, var2, var4, var6, var8);
      this.handle = var10;
   }

   public abstract void render(int var1, int var2);

   public List getWidgets() {
      return this.widgets;
   }

   public Object getObj() {
      return super.getObj();
   }

   public Handle getHandle() {
      return this.handle;
   }

   public double[] getValArray() {
      return this.valArray;
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   public boolean isDragging() {
      return this.dragging;
   }

   public void setValArray(double[] var1) {
      this.valArray = var1;
   }

   public void setExpanded(boolean var1) {
      this.expanded = var1;
   }

   public void setDragging(boolean var1) {
      this.dragging = var1;
   }

   static {
      long[] var0 = new long[]{2942701283834925329L, -5465909517013221358L, -6731244209990131166L, 1629669557418669365L};
      COLOR_LIGHT = (int)var0[3];
      HANDLE_HEIGHT = (int)var0[1];
      COLOR_DARKEST = (int)var0[0];
      COLOR_DARK = (int)var0[2];
   }
}
