package client.minecraft;

import client.util.ModelResourceProvider;
import java.util.HashMap;
import java.util.Map;

public class ShaderVariableMap implements ModelResourceProvider {
   public Map variables = new HashMap();

   public ShaderVariableMap(ShaderOption[] var1) {
      for(int var3 = 0; var3 < var1.length; ++var3) {
         ShaderOption var4 = var1[var3];
         if (var4 instanceof ShaderOptionSwitch var5) {
            ShaderOptionBoolExpression var6 = new ShaderOptionBoolExpression(var5);
            this.variables.put(var4.getText(), var6);
         }
      }

   }

   public ShaderExpressionValue computeShaderExpressionValue(String var1) {
      ShaderOptionBoolExpression var2 = (ShaderOptionBoolExpression)this.variables.get(var1);
      return var2;
   }
}
