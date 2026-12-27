package client.misc;

import client.minecraft.FloatExpressionVariable;

public class ShaderFloatValue implements FloatExpressionVariable {
   public final float floatValue;

   public ShaderFloatValue(float var1) {
      this.floatValue = var1;
   }

   public float getAmount() {
      return this.floatValue;
   }

   public ShaderValueType getShaderValueType() {
      return ShaderValueType.FLOAT;
   }

   public String toString() {
      return "" + this.floatValue;
   }
}
