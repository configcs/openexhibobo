package client.misc;

import client.minecraft.ShaderExpressionFunction;

// $FF: synthetic class
public class ShaderExpressionSwitchMap {
   public static final int[] valueArray = new int[ShaderExpressionFunction.values().length];

   static {
      try {
         valueArray[ShaderExpressionFunction.SMOOTH.ordinal()] = 1;
      } catch (NoSuchFieldError var1) {
      }

   }
}
