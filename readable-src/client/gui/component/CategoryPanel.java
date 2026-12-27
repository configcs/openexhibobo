package client.gui.component;

import client.gui.click.Widget;
import client.module.LegacyCategory;
import client.module.Module;
import client.util.ShapeUtil;
import exhibition.Client;
import exhibition.gui.click.virtue.VirtueClickGui;
import java.util.Iterator;

public class CategoryPanel extends client.gui.click.Panel {
   public static final float BUTTON_SPACING = 1.5F;
   public static final double PANEL_PADDING = (double)4.0F;
   public static final double HEADER_HEIGHT = (double)16.0F;

   public CategoryPanel(LegacyCategory var1, double var2, double var4, double var6) {
      super(var1, var2, var4, (double)0.0F, (double)0.0F, new Handle(var1.getText(), var2 + (double)1.5F - (double)1.5F, var4 - (double)18.0F + (double)1.5F + (double)0.5F, var6 + (double)16.0F - (double)3.0F + (double)3.0F, (double)18.0F));
      double var9 = (double)1.5F;
      Module[] var11 = (Module[])Client.getModuleManager().getObjArray();
      int var12 = var11.length;
      int var13 = 0;
      if (var13 < var12) {
         Module var14 = var11[var13];
         if (var14.getLegacyCategory().equals(var1)) {
            ModuleButton var15 = new ModuleButton(var14, var2 + (double)1.5F + (double)1.5F, var4 + var9 - (double)0.5F, var6 + (double)16.0F - (double)3.0F - (double)3.0F, (double)17.0F, this);
            this.getWidgets().add(var15);
            var9 += (double)18.0F;
         }

         ++var13;
      }

      var6 += (double)16.0F;
      ++var9;
      this.setVal_3(var6);
      this.setVal_4(var9);
      this.getHandle().setObj(this);
   }

   public void render(int var1, int var2) {
      this.getHandle().renderHandle(var1, var2, this.isExpanded());
      if (this.isExpanded()) {
         int[] var4 = new int[]{-14540254, -14540254, ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F), ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F)};
         int[] var5 = new int[]{ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), -15658735, -15658735};
         ShapeUtil.drawGradientRectWithBorder(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), var4, var5, (double)0.5F);
         Iterator var6 = this.getWidgets().iterator();
         if (var6.hasNext()) {
            Widget var7 = (Widget)var6.next();
            var7.render(var1, var2);
         }
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      client.gui.click.Panel var5 = VirtueClickGui.getINSTANCE().computePanel(var1, var2);
      if (var5 != null && var5.equals(this) && this.getHandle().matches(var1, var2)) {
         this.getHandle().mouseClicked(var1, var2, var3);
      }

      Iterator var6 = this.getWidgets().iterator();
      if (var6.hasNext()) {
         Widget var7 = (Widget)var6.next();
         var7.mouseClicked(var1, var2, var3);
      }

   }

   public void mouseClickMove(int var1, int var2, int var3) {
      if (this.isDragging()) {
         double var5 = this.getVal() - ((double)var1 - this.getValArray()[0]);
         double var7 = this.getVal_2() - ((double)var2 - this.getValArray()[1]);
         var5 = (double)(Math.round(var5 / (double)10.0F) * 10L);
         var7 = (double)(Math.round(var7 / (double)10.0F) * 10L);

         for(Widget var10 : client.util.DecompilerRuntime.<Widget>asIterable(this.getWidgets())) {
            ((ModuleButton)var10).moveBy(var5, var7, this.getValArray());
         }

         this.setVal(this.getVal() - var5);
         this.setVal_2(this.getVal_2() - var7);
         this.getHandle().setVal(this.getHandle().getVal() - var5);
         this.getHandle().setVal_2(this.getHandle().getVal_2() - var7);
      }

      for(Widget var6 : client.util.DecompilerRuntime.<Widget>asIterable(this.getWidgets())) {
         ((ModuleButton)var6).mouseClickMove(var1, var2, var3);
      }

   }

   public void mouseReleased(int var1, int var2, int var3) {
      this.getHandle().mouseReleased(var1, var2, var3);
   }

   public void keyTyped(int var1, char var2) {
      Iterator var4 = this.getWidgets().iterator();
      if (var4.hasNext()) {
         Widget var5 = (Widget)var4.next();
         var5.keyTyped(var1, var2);
      }

   }
}
