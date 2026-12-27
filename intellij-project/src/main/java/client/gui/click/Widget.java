package client.gui.click;

import client.gui.component.Component;

public abstract class Widget extends Component {
   public static final int COLOR_DARK;
   public static final int COLOR_DARKEST;
   public static final int COLOR_MEDIUM;
   public ModulePanel modulePanel;

   public Widget(Object var1, double var2, double var4, double var6, double var8) {
      super(var1, var2, var4, var6, var8);
   }

   public ModulePanel getModulePanel() {
      return this.modulePanel;
   }

   public void setModulePanel(ModulePanel var1) {
      this.modulePanel = var1;
   }

   static {
      long[] var0 = new long[]{323385525267403025L, -4236282954529950925L, 5718847326540407330L};
      COLOR_MEDIUM = (int)var0[1];
      COLOR_DARKEST = (int)var0[0];
      COLOR_DARK = (int)var0[2];
   }
}
