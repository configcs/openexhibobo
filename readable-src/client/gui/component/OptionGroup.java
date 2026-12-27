package client.gui.component;

import client.gui.click.Widget;
import client.util.Setting;
import java.util.ArrayList;
import java.util.List;

public abstract class OptionGroup extends Widget {
   public List children = new ArrayList();

   public OptionGroup(Setting var1, double var2, double var4, double var6, double var8) {
      super(var1, var2, var4, var6, var8);
   }

   public List getChildren() {
      return this.children;
   }

   public void drag(int var1, int var2, double[] var3) {
      double var5 = this.getVal() - ((double)var1 - var3[0]);
      double var7 = this.getVal_2() - ((double)var2 - var3[1]);
      var5 = (double)(Math.round(var5 / (double)10.0F) * 10L);
      var7 = (double)(Math.round(var7 / (double)10.0F) * 10L);
      this.setVal(this.getVal() - var5);
      this.setVal_2(this.getVal_2() - var7);
      if (this.getModulePanel() != null) {
         this.getModulePanel().moveBy((double)var1, (double)var2, var3);
      }

   }

   public Setting getSetting() {
      return (Setting)super.getObj();
   }

   public Object getObj() {
      return this.getSetting();
   }
}
