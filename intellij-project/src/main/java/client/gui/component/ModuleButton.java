package client.gui.component;

import client.gui.click.ModulePanel;
import client.gui.click.Widget;
import client.module.Module;
import client.util.ShapeUtil;
import exhibition.Client;
import exhibition.gui.click.virtue.VirtueClickGui;

public class ModuleButton extends Widget {
   public CategoryPanel categoryPanel;

   public ModuleButton(Module var1, double var2, double var4, double var6, double var8, CategoryPanel var10) {
      super(var1, var2, var4, var6, var8);
      this.categoryPanel = var10;
   }

   public void render(int var1, int var2) {
      boolean var4 = false;
      ShapeUtil.drawBorderedRect(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), (double)0.5F, ShapeUtil.interpolateColor(-13421773, -16777216, ((Module)this.getObj()).isEnabled() ? (this.matches(var1, var2) ? 0.6F : 0.7F) : (this.matches(var1, var2) ? 0.8F : 1.0F)), -15658735);
      ShapeUtil.drawRect(this.getVal() + (double)1.0F, this.getVal_2() + (double)0.5F, this.getVal() + this.getVal_3() - (double)1.0F, this.getVal_2() + (double)1.0F, ((Module)this.getObj()).isEnabled() ? 536870912 : 553648127);
      Client.fontRenderer.drawCenteredString(((Module)this.getObj()).getMain(), this.getVal() + this.getVal_3() / (double)2.0F, this.getVal_2() + (double)0.5F + this.getVal_4() / (double)2.0F - (double)(Client.fontRenderer.FONT_HEIGHT / 2), -1);
      if (this.getModulePanel() != null) {
         this.getModulePanel().render(var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      if (this.getModulePanel() != null) {
         this.getModulePanel().mouseClicked(var1, var2, var3);
      }

      if (this.categoryPanel.isExpanded() && this.matches(var1, var2)) {
         if (var3 == 0) {
            ((Module)this.getObj()).toggle();
         } else if (var3 == 1) {
            if (this.getModulePanel() == null) {
               for(client.gui.click.Panel var6 : client.util.DecompilerRuntime.<client.gui.click.Panel>asIterable(VirtueClickGui.getINSTANCE().getCopyOnWriteArrayList())) {
                  for(Object var8 : var6.getWidgets()) {
                     Widget var9 = (Widget)var8;
                     var9.setModulePanel((ModulePanel)null);
                  }
               }

               this.setModulePanel(new ModulePanel((Module)this.getObj(), this.getVal() + this.getVal_3() + (double)4.0F, this.categoryPanel.getVal_2(), this.getVal_3(), this.categoryPanel));
            } else {
               this.setModulePanel((ModulePanel)null);
            }
         }
      }

   }

   public void moveBy(double var1, double var3, double[] var5) {
      this.setVal(this.getVal() - var1);
      this.setVal_2(this.getVal_2() - var3);
      if (this.getModulePanel() != null) {
         this.getModulePanel().moveBy(var1, var3, var5);
      }

   }

   public void mouseClickMove(int var1, int var2, int var3) {
      if (this.getModulePanel() != null) {
         this.getModulePanel().mouseClickMove(var1, var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
   }

   public void keyTyped(int var1, char var2) {
      if (this.getModulePanel() != null) {
         this.getModulePanel().keyTyped(var1, var2);
      }

   }
}
