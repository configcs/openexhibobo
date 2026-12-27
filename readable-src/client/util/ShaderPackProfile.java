package client.util;

import client.minecraft.ShaderOption;

public class ShaderPackProfile {
   public String name;
   public ShaderOption[] shaderOptionArray;
   public int columns;

   public ShaderPackProfile(String var1, ShaderOption[] var2, int var3) {
      this.name = var1;
      this.shaderOptionArray = var2;
      this.columns = var3;
   }

   public String getText() {
      return this.name;
   }

   public ShaderOption[] getShaderOptionArray() {
      return this.shaderOptionArray;
   }

   public int getColumns() {
      return this.columns;
   }
}
