package client.minecraft.optifine;

import client.gui.GuiShaders;
import client.minecraft.Shaders;
import client.util.ShaderOptionSwitchTable;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;

public class ShaderOptionButton extends GuiButton {
   public ShaderSetting shaderSetting = null;
   public static final String VALUE_SEPARATOR = ": ";

   public ShaderOptionButton(ShaderSetting var1, int var2, int var3, int var4, int var5) {
      super(var1.ordinal(), var2, var3, var4, var5, getStringForShaderSetting(var1));
      this.shaderSetting = var1;
   }

   public ShaderSetting getShaderSetting() {
      return this.shaderSetting;
   }

   public static String getStringForShaderSetting(ShaderSetting var0) {
      String var1 = I18n.format(var0.getText(), new Object[0]) + ": ";
      switch (ShaderOptionSwitchTable.valueArray[var0.ordinal()]) {
         case 1:
            return var1 + GuiShaders.getAntialiasingString(Shaders.configAntialiasingLevel);
         case 2:
            return var1 + GuiShaders.getOnOffString(Shaders.configNormalMap);
         case 3:
            return var1 + GuiShaders.getOnOffString(Shaders.configSpecularMap);
         case 4:
            return var1 + GuiShaders.getQualityString(Shaders.configRenderResMul);
         case 5:
            return var1 + GuiShaders.getQualityString(Shaders.configShadowResMul);
         case 6:
            return var1 + GuiShaders.getHandDepthString(Shaders.configHandDepthMul);
         case 7:
            return var1 + GuiShaders.getOnOffString(Shaders.configCloudShadow);
         case 8:
            return var1 + Shaders.booleanShaderOption_2.getValueText();
         case 9:
            return var1 + Shaders.booleanShaderOption.getValueText();
         case 10:
            return var1 + GuiShaders.getOnOffString(Shaders.configShadowClipFrustum);
         case 11:
            return var1 + GuiShaders.getOnOffString(Shaders.configTweakBlockDamage);
         default:
            return var1 + Shaders.getStringForShaderSetting(var0);
      }
   }

   public void updateDisplayString() {
      this.displayString = getStringForShaderSetting(this.shaderSetting);
   }
}
