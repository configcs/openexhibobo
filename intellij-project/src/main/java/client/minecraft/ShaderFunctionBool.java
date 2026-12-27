package client.minecraft;

import client.misc.ShaderValueType;
import client.util.BooleanExpression;

public class ShaderFunctionBool implements BooleanExpression {
   public final ShaderExpressionFunction shaderExpressionFunction;
   public final ShaderExpressionValue[] shaderExpressionValueArray;
   public static final String SUFFIX = "()";

   public ShaderFunctionBool(ShaderExpressionFunction var1, ShaderExpressionValue[] var2) {
      this.shaderExpressionFunction = var1;
      this.shaderExpressionValueArray = var2;
   }

   public boolean evaluate() {
      return this.shaderExpressionFunction.matches(this.shaderExpressionValueArray);
   }

   public ShaderValueType getShaderValueType() {
      return ShaderValueType.BOOL;
   }

   public String toString() {
      String var10000 = String.valueOf(this.shaderExpressionFunction);
      return var10000 + "()";
   }
}
