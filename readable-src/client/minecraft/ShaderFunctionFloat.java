package client.minecraft;

import client.misc.ShaderExpressionSwitchMap;
import client.misc.ShaderFloatValue;
import client.misc.ShaderValueType;
import client.util.SmoothedValueCache;

public class ShaderFunctionFloat implements FloatExpressionVariable {
   public final ShaderExpressionFunction shaderExpressionFunction;
   public final ShaderExpressionValue[] shaderExpressionValueArray;
   public int cacheId = -1;
   public static final String SUFFIX = "()";

   public ShaderFunctionFloat(ShaderExpressionFunction var1, ShaderExpressionValue[] var2) {
      this.shaderExpressionFunction = var1;
      this.shaderExpressionValueArray = var2;
   }

   @Override
   public float getAmount() {
      ShaderExpressionValue[] var1 = this.shaderExpressionValueArray;
      switch (ShaderExpressionSwitchMap.valueArray[this.shaderExpressionFunction.ordinal()]) {
         case 1:
            ShaderExpressionValue var2 = var1[0];
            if (!(var2 instanceof ShaderFloatValue)) {
               float var3 = computeFloatArg(var1, 0);
               float var4 = var1.length > 1 ? computeFloatArg(var1, 1) : 1.0F;
               float var5 = var1.length > 2 ? computeFloatArg(var1, 2) : var4;
               if (this.cacheId < 0) {
                  this.cacheId = SmoothedValueCache.getVersion();
               }

               return SmoothedValueCache.getSmoothedValue(this.cacheId, var3, var4, var5);
            }
         default:
            return this.shaderExpressionFunction.evaluateFloat(this.shaderExpressionValueArray);
      }
   }

   public static float computeFloatArg(ShaderExpressionValue[] var0, int var1) {
      FloatExpressionVariable var2 = (FloatExpressionVariable)var0[var1];
      return var2.getAmount();
   }

   @Override
   public ShaderValueType getShaderValueType() {
      return ShaderValueType.FLOAT;
   }

   @Override
   public String toString() {
      return this.shaderExpressionFunction + "()";
   }
}
