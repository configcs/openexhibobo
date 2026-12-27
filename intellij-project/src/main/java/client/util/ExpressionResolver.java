package client.util;

import client.minecraft.EntityShaderVariable;
import client.minecraft.EntityStateCondition;
import client.minecraft.IVariableProvider;
import client.minecraft.ShaderExpressionValue;

public class ExpressionResolver implements IVariableProvider {
   public ShaderExpressionValue computeShaderExpressionValue(String var1) {
      EntityStateCondition var2 = EntityStateCondition.computeEntityStateCondition(var1);
      if (var2 != null) {
         return var2;
      } else {
         EntityShaderVariable var3 = EntityShaderVariable.computeEntityShaderVariable(var1);
         return var3 != null ? var3 : null;
      }
   }
}
