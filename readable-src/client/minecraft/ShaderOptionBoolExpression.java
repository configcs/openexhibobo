package client.minecraft;

import client.misc.ShaderValueType;
import client.util.BooleanExpression;

public class ShaderOptionBoolExpression implements BooleanExpression {
   public ShaderOptionSwitch shaderOptionSwitch;

   public ShaderOptionBoolExpression(ShaderOptionSwitch var1) {
      this.shaderOptionSwitch = var1;
   }

   public boolean evaluate() {
      return ShaderOptionSwitch.parseBoolean(this.shaderOptionSwitch.getText_3());
   }

   public ShaderValueType getShaderValueType() {
      return ShaderValueType.BOOL;
   }

   public String toString() {
      return "" + String.valueOf(this.shaderOptionSwitch);
   }
}
