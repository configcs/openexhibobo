package client.minecraft;

import client.misc.ShaderValueType;

public class ShaderFunctionTypes implements ShaderFunctionSignature {
   public final ShaderValueType[] shaderValueTypeArray;

   public ShaderFunctionTypes(ShaderValueType[] var1) {
      this.shaderValueTypeArray = var1;
   }

   public ShaderValueType[] computeShaderValueTypeArray(ShaderExpressionValue[] var1) {
      return this.shaderValueTypeArray;
   }
}
