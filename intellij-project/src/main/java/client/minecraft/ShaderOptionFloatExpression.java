package client.minecraft;

import client.misc.ShaderValueType;

public class ShaderOptionFloatExpression implements FloatExpressionVariable {
   public StandardShaderUniform standardShaderUniform;
   public int componentIndex;
   public int subIndex;

   public ShaderOptionFloatExpression(StandardShaderUniform var1) {
      this(var1, 0, 0);
   }

   public ShaderOptionFloatExpression(StandardShaderUniform var1, int var2) {
      this(var1, var2, 0);
   }

   public ShaderOptionFloatExpression(StandardShaderUniform var1, int var2, int var3) {
      this.standardShaderUniform = var1;
      this.componentIndex = var2;
      this.subIndex = var3;
   }

   public float getAmount() {
      return this.standardShaderUniform.getFloatValue(this.componentIndex, this.subIndex);
   }

   public ShaderValueType getShaderValueType() {
      return ShaderValueType.FLOAT;
   }

   public String toString() {
      return this.standardShaderUniform.getTextArray() == null ? "" + String.valueOf(this.standardShaderUniform) : (this.standardShaderUniform.getTextArray_2() == null ? String.valueOf(this.standardShaderUniform) + "." + this.standardShaderUniform.getTextArray()[this.componentIndex] : String.valueOf(this.standardShaderUniform) + "." + this.standardShaderUniform.getTextArray()[this.componentIndex] + "." + this.standardShaderUniform.getTextArray_2()[this.subIndex]);
   }
}
