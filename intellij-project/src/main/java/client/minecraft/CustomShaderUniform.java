package client.minecraft;

import client.misc.ShaderUniformType;

public class CustomShaderUniform {
   public String name;
   public ShaderUniformType shaderUniformType;
   public ShaderExpressionValue shaderExpressionValue;
   public ShaderUniform shaderUniform;

   public CustomShaderUniform(String var1, ShaderUniformType var2, ShaderExpressionValue var3) {
      this.name = var1;
      this.shaderUniformType = var2;
      this.shaderExpressionValue = var3;
      this.shaderUniform = var2.computeShaderUniform(var1);
   }

   public void setShaderProgram(int var1) {
      this.shaderUniform.setProgram(var1);
   }

   public void updateValue() {
      if (this.shaderUniform.isValid()) {
         try {
            this.shaderUniformType.updateUniform(this.shaderExpressionValue, this.shaderUniform);
         } catch (RuntimeException var2) {
            ShadersLogger.error("Error updating custom uniform: " + this.shaderUniform.getText());
            String var10000 = var2.getClass().getName();
            ShadersLogger.error(var10000 + ": " + var2.getMessage());
            this.shaderUniform.invalidateLocation();
            ShadersLogger.error("Custom uniform disabled: " + this.shaderUniform.getText());
         }
      }

   }

   public void resetUniform() {
      this.shaderUniform.resetState();
   }

   public String getText() {
      return this.name;
   }

   public ShaderUniformType getShaderUniformType() {
      return this.shaderUniformType;
   }

   public ShaderExpressionValue getShaderExpressionValue() {
      return this.shaderExpressionValue;
   }

   public ShaderUniform getShaderUniform() {
      return this.shaderUniform;
   }

   public String toString() {
      String var10000 = this.shaderUniformType.name().toLowerCase();
      return var10000 + " " + this.name;
   }
}
