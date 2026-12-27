package client.minecraft;

import client.misc.ShaderFloatValue;
import client.util.ModelResourceProvider;
import java.util.Map;
import net.minecraft.src.Config;

public class ShaderMacroResolver implements ModelResourceProvider {
   public Map macros = null;

   public ShaderMacroResolver(Map var1) {
      this.macros = var1;
   }

   public ShaderExpressionValue computeShaderExpressionValue(String var1) {
      String var3 = "defined_";
      if (var1.startsWith(var3)) {
         String var6 = var1.substring(var3.length());
         return this.macros.containsKey(var6) ? new ShaderFunctionBool(ShaderExpressionFunction.TRUE, (ShaderExpressionValue[])null) : new ShaderFunctionBool(ShaderExpressionFunction.FALSE, (ShaderExpressionValue[])null);
      } else {
         while(this.macros.containsKey(var1)) {
            String var4 = (String)this.macros.get(var1);
            if (var4 == null || var4.equals(var1)) {
               break;
            }

            var1 = var4;
         }

         int var5 = Config.parseInt(var1, Integer.MIN_VALUE);
         if (var5 == Integer.MIN_VALUE) {
            Config.warn("Unknown macro value: " + var1);
            return new ShaderFloatValue(0.0F);
         } else {
            return new ShaderFloatValue((float)var5);
         }
      }
   }
}
