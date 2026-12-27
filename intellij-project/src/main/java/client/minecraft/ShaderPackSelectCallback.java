package client.minecraft;

import net.minecraft.client.gui.GuiYesNoCallback;

public class ShaderPackSelectCallback implements GuiYesNoCallback {
   final int packIndex;
   final ShaderPackList shaderPackList;

   ShaderPackSelectCallback(ShaderPackList var1, int var2) {
      this.shaderPackList = var1;
      this.packIndex = var2;
   }

   public void confirmClicked(boolean var1, int var2) {
      if (var1) {
         this.shaderPackList.selectShaderPack(this.packIndex);
      }

      ShaderPackList.getMinecraftForShaderPackList(this.shaderPackList).displayGuiScreen(this.shaderPackList.guiShaders);
   }
}
