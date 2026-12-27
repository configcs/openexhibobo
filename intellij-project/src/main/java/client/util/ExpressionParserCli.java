package client.util;

import client.minecraft.FloatExpressionVariable;
import client.minecraft.ShaderExpressionValue;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ExpressionParserCli {
   public static void main(String[] var0) throws Exception {
      ExpressionParser var1 = new ExpressionParser((ModelResourceProvider)null);

      while(true) {
         try {
            InputStreamReader var2 = new InputStreamReader(System.in);
            BufferedReader var3 = new BufferedReader(var2);
            String var4 = var3.readLine();
            if (var4.length() <= 0) {
               return;
            }

            ShaderExpressionValue var5 = var1.computeShaderExpressionValue(var4);
            if (var5 instanceof FloatExpressionVariable var6) {
               float var7 = var6.getAmount();
               System.out.println("" + var7);
            }

            if (var5 instanceof BooleanExpression var9) {
               boolean var10 = var9.evaluate();
               System.out.println("" + var10);
            }
         } catch (Exception var8) {
            var8.printStackTrace();
         }
      }
   }
}
