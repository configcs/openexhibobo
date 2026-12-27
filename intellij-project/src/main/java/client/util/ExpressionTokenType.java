package client.util;

public enum ExpressionTokenType {
   IDENTIFIER("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz", "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_:."),
   NUMBER("0123456789", "0123456789."),
   OPERATOR("+-*/%!&|<>=", "&|="),
   COMMA(","),
   BRACKET_OPEN("("),
   BRACKET_CLOSE(")");

   public final String startChars;
   public final String continueChars;
   public static final ExpressionTokenType[] VALUES = values();
   public static final ExpressionTokenType[] expressionTokenTypeArray = getExpressionTokenTypeArray();

   ExpressionTokenType(String arg2) {
      this(arg2, "");
   }

   ExpressionTokenType(String arg2, String arg3) {
      this.startChars = arg2;
      this.continueChars = arg3;
   }

   public String getText() {
      return this.startChars;
   }

   public String getText_2() {
      return this.continueChars;
   }

   public static ExpressionTokenType computeExpressionTokenType(char var0) {
      for (int var2 = 0; var2 < VALUES.length; var2++) {
         ExpressionTokenType var3 = VALUES[var2];
         if (var3.getText().indexOf(var0) >= 0) {
            return var3;
         }
      }

      return null;
   }

   public boolean matches(char var1) {
      return this.continueChars.indexOf(var1) >= 0;
   }

   public static ExpressionTokenType[] getExpressionTokenTypeArray() {
      return new ExpressionTokenType[]{IDENTIFIER, NUMBER, OPERATOR, COMMA, BRACKET_OPEN, BRACKET_CLOSE};
   }
}
