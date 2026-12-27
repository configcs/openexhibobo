package client.minecraft;

import client.misc.ShaderValueType;

public class ShaderFunctionCall implements ShaderExpressionFloatArray {
   public final ShaderExpressionFunction shaderExpressionFunction;
   public final ShaderExpressionValue[] shaderExpressionValueArray;
   public static final String SUFFIX = "()";

   public ShaderFunctionCall(ShaderExpressionFunction var1, ShaderExpressionValue[] var2) {
      this.shaderExpressionFunction = var1;
      this.shaderExpressionValueArray = var2;
   }

   public float[] getAmountArray() {
      return this.shaderExpressionFunction.computeAmountArray(this.shaderExpressionValueArray);
   }

   public ShaderValueType getShaderValueType() {
      return ShaderValueType.FLOAT_ARRAY;
   }

   public String toString() {
      String var10000 = String.valueOf(this.shaderExpressionFunction);
      return var10000 + "()";
   }
}
