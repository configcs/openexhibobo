package client.minecraft;

import client.misc.ShaderValueType;
import client.misc.SimpleCallback;

public class CachedFloatArrayExpression implements ShaderExpressionFloatArray, SimpleCallback {
   public final ShaderExpressionFloatArray shaderExpressionFloatArray;
   public boolean isCached;
   public float[] amountArray;
   public static final String CACHED_PREFIX = "cached(";

   public CachedFloatArrayExpression(ShaderExpressionFloatArray var1) {
      this.shaderExpressionFloatArray = var1;
   }

   public float[] getAmountArray() {
      if (!this.isCached) {
         this.amountArray = this.shaderExpressionFloatArray.getAmountArray();
         this.isCached = true;
      }

      return this.amountArray;
   }

   public void invalidateCache() {
      this.isCached = false;
   }

   public ShaderValueType getShaderValueType() {
      return ShaderValueType.FLOAT;
   }

   public String toString() {
      return "cached(" + String.valueOf(this.shaderExpressionFloatArray) + ")";
   }
}
