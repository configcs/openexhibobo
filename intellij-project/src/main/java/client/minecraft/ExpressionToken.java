package client.minecraft;

import client.util.ExpressionTokenType;

public class ExpressionToken {
   public final ExpressionTokenType expressionTokenType;
   public final String tokenText;

   public ExpressionToken(ExpressionTokenType var1, String var2) {
      this.expressionTokenType = var1;
      this.tokenText = var2;
   }

   public ExpressionTokenType getExpressionTokenType() {
      return this.expressionTokenType;
   }

   public String getText() {
      return this.tokenText;
   }

   public String toString() {
      return this.tokenText;
   }
}
