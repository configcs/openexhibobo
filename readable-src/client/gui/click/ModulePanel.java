package client.gui.click;

import client.gui.click.component.ModeSettingWidget;
import client.gui.click.component.NumberSettingWidget;
import client.gui.component.BooleanOptionButton;
import client.gui.component.CategoryPanel;
import client.gui.component.Handle;
import client.management.SettingGroup;
import client.module.Module;
import client.util.ModeSetting;
import client.util.Setting;
import client.util.ShapeUtil;
import exhibition.Client;
import exhibition.gui.click.virtue.component.slot.option.types.ActivationOptionSlot;
import exhibition.gui.click.virtue.component.slot.option.types.KeybindOptionSlot;
import exhibition.gui.click.virtue.component.slot.option.types.VisibilityOptionSlot;
import java.util.Iterator;

public class ModulePanel extends Panel {
   public static final float PADDING = 1.5F;
   public static final double ITEM_SPACING = (double)4.0F;
   public static final double HANDLE_WIDTH_OFFSET = (double)16.0F;
   public CategoryPanel categoryPanel;

   public ModulePanel(Module var1, double var2, double var4, double var6, CategoryPanel var8) {
      super(var1, var2, var4, (double)0.0F, (double)0.0F, new Handle(var1.getMain(), var2 + (double)1.5F - (double)1.5F, var4 - (double)18.0F + (double)1.5F + (double)0.5F, var6 + (double)16.0F - (double)3.0F + (double)3.0F, (double)18.0F));
      this.categoryPanel = var8;
      double var10 = (double)1.5F;
      Iterator var12 = var1.getSettingMap().values().iterator();
      if (var12.hasNext()) {
         Setting var13 = (Setting)var12.next();
         var6 = Math.max(var6, (double)Client.fontRenderer.getStringWidthCached(var13.getText()));
      }

      var12 = var1.getSettingMap().values().iterator();
      if (var12.hasNext()) {
         Setting var24 = (Setting)var12.next();
         Object var14 = null;
         if (var24.getValue() instanceof Boolean) {
            var14 = new BooleanOptionButton(var24, var2 + (double)1.5F + (double)1.5F, var4 + var10 - (double)0.5F, var6 + (double)16.0F - (double)3.0F - (double)3.0F, (double)17.0F);
         } else if (var24.getValue() instanceof Number) {
            var14 = new NumberSettingWidget(var24, var2 + (double)1.5F + (double)1.5F, var4 + var10 - (double)0.5F, var6 + (double)16.0F - (double)3.0F - (double)3.0F, (double)17.0F);
         } else {
            if (var24.getValue() instanceof ModeSetting) {
               this.getWidgets().add(new ModeSettingWidget(var24, "", var2 + (double)1.5F + (double)1.5F, var4 + var10 - (double)0.5F, var6 + (double)16.0F - (double)3.0F - (double)3.0F, (double)17.0F));
               var10 += (double)18.0F;
            }

            if (var24.getValue() instanceof SettingGroup) {
               SettingGroup var15 = (SettingGroup)var24.getValue();

               for(Setting var17 : client.util.DecompilerRuntime.<Setting>asIterable(var15.getSettings())) {
                  this.getWidgets().add(new BooleanOptionButton(var17, var2 + (double)1.5F + (double)1.5F, var4 + var10 - (double)0.5F, var6 + (double)16.0F - (double)3.0F - (double)3.0F, (double)17.0F));
                  var10 += (double)18.0F;
               }
            }
         }

         if (var14 != null) {
            this.getWidgets().add(var14);
            var10 += (double)18.0F;
         }
      }

      this.getWidgets().add(new KeybindOptionSlot(var1, var2 + (double)1.5F + (double)1.5F, var4 + var10 - (double)0.5F, var6 + (double)16.0F - (double)3.0F - (double)3.0F, (double)17.0F));
      var10 += (double)18.0F;
      this.getWidgets().add(new VisibilityOptionSlot(var1, var2 + (double)1.5F + (double)1.5F, var4 + var10 - (double)0.5F, var6 + (double)16.0F - (double)3.0F - (double)3.0F, (double)17.0F));
      var10 += (double)18.0F;
      this.getWidgets().add(new ActivationOptionSlot(var1, var2 + (double)1.5F + (double)1.5F, var4 + var10 - (double)0.5F, var6 + (double)16.0F - (double)3.0F - (double)3.0F, (double)17.0F));
      var10 += (double)18.0F;
      var6 += (double)16.0F;
      ++var10;
      this.setVal_3(var6);
      this.setVal_4(var10);
      this.getHandle().setVal_3(var6);
      this.getHandle().setObj(this);
   }

   public void render(int var1, int var2) {
      this.getHandle().renderHandle(var1, var2, this.isExpanded());
      int[] var4 = new int[]{-14540254, -14540254, ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F), ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F)};
      int[] var5 = new int[]{ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), -15658735, -15658735};
      ShapeUtil.drawGradientRectWithBorder(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), var4, var5, (double)0.5F);
      Iterator var6 = this.getWidgets().iterator();
      if (var6.hasNext()) {
         Widget var7 = (Widget)var6.next();
         var7.render(var1, var2);
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      for(Widget var6 : client.util.DecompilerRuntime.<Widget>asIterable(this.getWidgets())) {
         if (var6.matches(var1, var2)) {
            var6.mouseClicked(var1, var2, var3);
         }
      }

   }

   public void moveBy(double var1, double var3, double[] var5) {
      Iterator var7 = this.getWidgets().iterator();
      if (var7.hasNext()) {
         Widget var8 = (Widget)var7.next();
         var8.setVal(var8.getVal() - var1);
         var8.setVal_2(var8.getVal_2() - var3);
         if (var8.getModulePanel() != null) {
            var8.getModulePanel().setVal(var8.getModulePanel().getVal() - var1);
            var8.getModulePanel().setVal_2(var8.getModulePanel().getVal_2() - var3);
         }
      }

      this.setVal(this.getVal() - var1);
      this.setVal_2(this.getVal_2() - var3);
      this.getHandle().setVal(this.getHandle().getVal() - var1);
      this.getHandle().setVal_2(this.getHandle().getVal_2() - var3);
   }

   public void mouseClickMove(int var1, int var2, int var3) {
      Iterator var5 = this.getWidgets().iterator();
      if (var5.hasNext()) {
         Widget var6 = (Widget)var5.next();
         var6.mouseClickMove(var1, var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
   }

   public void keyTyped(int var1, char var2) {
      for(Widget var5 : client.util.DecompilerRuntime.<Widget>asIterable(this.getWidgets())) {
         var5.keyTyped(var1, var2);
      }

   }
}
