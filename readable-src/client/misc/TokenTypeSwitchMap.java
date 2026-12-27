package client.misc;

import client.util.ExpressionTokenType;

// $FF: synthetic class
public class TokenTypeSwitchMap {
   public static final int[] valueArray = new int[ExpressionTokenType.values().length];

   static {
      try {
         valueArray[ExpressionTokenType.NUMBER.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         valueArray[ExpressionTokenType.IDENTIFIER.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         valueArray[ExpressionTokenType.BRACKET_OPEN.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         valueArray[ExpressionTokenType.OPERATOR.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }

   }
}
