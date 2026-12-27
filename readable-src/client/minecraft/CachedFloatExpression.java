package client.minecraft;

import client.misc.ShaderValueType;
import client.misc.SimpleCallback;

public class CachedFloatExpression implements FloatExpressionVariable, SimpleCallback {
   public final FloatExpressionVariable floatExpressionVariable;
   public boolean isCached;
   public float cachedAmount;
   public static final String CACHED_PREFIX = "cached(";

   public CachedFloatExpression(FloatExpressionVariable var1) {
      this.floatExpressionVariable = var1;
   }

   public float getAmount() {
      if (!this.isCached) {
         this.cachedAmount = this.floatExpressionVariable.getAmount();
         this.isCached = true;
      }

      return this.cachedAmount;
   }

   public void invalidateCache() {
      this.isCached = false;
   }

   public ShaderValueType getShaderValueType() {
      return ShaderValueType.FLOAT;
   }

   public String toString() {
      return "cached(" + String.valueOf(this.floatExpressionVariable) + ")";
   }
}
