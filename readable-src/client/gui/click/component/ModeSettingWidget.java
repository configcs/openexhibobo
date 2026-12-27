package client.gui.click.component;

import client.gui.component.OptionGroup;
import client.util.ModeSetting;
import client.util.Setting;
import client.util.ShapeUtil;
import exhibition.Client;
import java.util.ArrayList;
import java.util.Collections;

public class ModeSettingWidget extends OptionGroup {
   public ModeSetting modeSetting;
   public String modeName;

   public ModeSettingWidget(Setting var1, String var2, double var3, double var5, double var7, double var9) {
      super(var1, var3, var5, var7, var9);
      this.modeSetting = (ModeSetting)var1.getValue();
      this.modeName = var2;
   }

   public void render(int var1, int var2) {
      ShapeUtil.drawBorderedRect(this.getVal(), this.getVal_2(), this.getVal() + this.getVal_3(), this.getVal_2() + this.getVal_4(), (double)0.5F, ShapeUtil.interpolateColor(-13421773, -16777216, this.modeSetting.value.equals(this.modeName) ? (this.matches(var1, var2) ? 0.6F : 0.7F) : (this.matches(var1, var2) ? 0.8F : 1.0F)), -15658735);
      ShapeUtil.drawRect(this.getVal() + (double)1.0F, this.getVal_2() + (double)0.5F, this.getVal() + this.getVal_3() - (double)1.0F, this.getVal_2() + (double)1.0F, this.modeSetting.value.equals(this.modeName) ? 536870912 : 553648127);
      Client.fontRenderer.drawCenteredString(this.modeSetting.getText(), this.getVal() + this.getVal_3() / (double)2.0F, this.getVal_2() + (double)0.5F + this.getVal_4() / (double)2.0F - (double)(Client.fontRenderer.FONT_HEIGHT / 2), -1);
      double var4 = (double)Client.fontRenderer.getStringWidthCached(this.modeSetting.getText_2()) + (double)16.0F;
      double var6 = this.getVal() + this.getVal_3() + (double)6.0F;
      double var8 = this.getVal() + this.getVal_3() + (double)6.0F + var4;
      int[] var10 = new int[]{-14540254, -14540254, ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F), ShapeUtil.interpolateColor(-14540254, -16777216, 0.95F)};
      int[] var11 = new int[]{ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), ShapeUtil.interpolateColor(-15658735, -16777216, 0.95F), -15658735, -15658735};
      ShapeUtil.drawGradientRectWithBorder(var6, this.getVal_2(), var8, this.getVal_2() + this.getVal_4(), var10, var11, (double)0.5F);
      ShapeUtil.drawRect(var6 + (double)1.0F, this.getVal_2() + (double)0.5F, var8 - (double)1.0F, this.getVal_2() + (double)1.0F, 553648127);
      Client.fontRenderer.drawCenteredScaledString(this.modeSetting.getText_2(), var6 + var4 / (double)2.0F, this.getVal_2() + this.getVal_4() / (double)2.0F + (double)1.5F, -1, 1.1);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      if (var3 == 0) {
         ArrayList var5 = new ArrayList();
         Collections.addAll(var5, this.modeSetting.getTextArray());

         for(int var6 = 0; var6 <= var5.size() - 1; ++var6) {
            if (((String)var5.get(var6)).equalsIgnoreCase(this.modeSetting.getText_2())) {
               if (var6 + 1 > var5.size() - 1) {
                  this.modeSetting.setValue((String)var5.get(0));
               } else {
                  this.modeSetting.setValue((String)var5.get(var6 + 1));
               }
               break;
            }
         }
      }

   }

   public void mouseClickMove(int var1, int var2, int var3) {
   }

   public void mouseReleased(int var1, int var2, int var3) {
   }

   public void keyTyped(int var1, char var2) {
   }
}
