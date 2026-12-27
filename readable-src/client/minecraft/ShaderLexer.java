package client.minecraft;

import client.util.ExpressionTokenType;
import java.io.IOException;
import java.io.PushbackReader;
import java.io.StringReader;
import java.util.ArrayList;

public class ShaderLexer {
   public static ExpressionToken[] computeExpressionTokenArray(String var0) throws IOException, ShaderExpressionException {
      StringReader var2 = new StringReader(var0);
      PushbackReader var3 = new PushbackReader(var2);
      ArrayList var4 = new ArrayList();

      while(true) {
         int var5 = var3.read();
         if (var5 < 0) {
            ExpressionToken[] var9 = (ExpressionToken[])var4.toArray(new ExpressionToken[var4.size()]);
            return var9;
         }

         char var6 = (char)var5;
         if (!Character.isWhitespace(var6)) {
            ExpressionTokenType var7 = ExpressionTokenType.computeExpressionTokenType(var6);
            if (var7 == null) {
               throw new ShaderExpressionException("Invalid character: '" + var6 + "', in: " + var0);
            }

            ExpressionToken var8 = computeExpressionToken(var6, var7, var3);
            var4.add(var8);
         }
      }
   }

   public static ExpressionToken computeExpressionToken(char var0, ExpressionTokenType var1, PushbackReader var2) throws IOException {
      StringBuffer var4 = new StringBuffer();
      var4.append(var0);

      while(true) {
         int var5 = var2.read();
         if (var5 < 0) {
            break;
         }

         char var6 = (char)var5;
         if (!var1.matches(var6)) {
            var2.unread(var6);
            break;
         }

         var4.append(var6);
      }

      return new ExpressionToken(var1, var4.toString());
   }
}
