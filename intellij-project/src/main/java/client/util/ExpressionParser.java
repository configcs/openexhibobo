package client.util;

import client.minecraft.ExpressionToken;
import client.minecraft.FloatExpressionVariable;
import client.minecraft.ShaderExpressionException;
import client.minecraft.ShaderExpressionFunction;
import client.minecraft.ShaderExpressionValue;
import client.minecraft.ShaderFunctionBool;
import client.minecraft.ShaderFunctionCall;
import client.minecraft.ShaderFunctionFloat;
import client.minecraft.ShaderLexer;
import client.misc.ShaderFloatValue;
import client.misc.ShaderValueType;
import client.misc.TokenTypeSwitchMap;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.src.Config;

public class ExpressionParser {
   public final ModelResourceProvider modelResourceProvider;

   public ExpressionParser(ModelResourceProvider var1) {
      this.modelResourceProvider = var1;
   }

   public FloatExpressionVariable computeFloatExpressionVariable(String var1) throws ShaderExpressionException {
      ShaderExpressionValue var2 = this.computeShaderExpressionValue(var1);
      if (!(var2 instanceof FloatExpressionVariable)) {
         throw new ShaderExpressionException("Not a float expression: " + var2.getShaderValueType());
      } else {
         return (FloatExpressionVariable)var2;
      }
   }

   public BooleanExpression computeBooleanExpression(String var1) throws ShaderExpressionException {
      ShaderExpressionValue var2 = this.computeShaderExpressionValue(var1);
      if (!(var2 instanceof BooleanExpression)) {
         throw new ShaderExpressionException("Not a boolean expression: " + var2.getShaderValueType());
      } else {
         return (BooleanExpression)var2;
      }
   }

   public ShaderExpressionValue computeShaderExpressionValue(String var1) throws ShaderExpressionException {
      try {
         ExpressionToken[] var2 = ShaderLexer.computeExpressionTokenArray(var1);
         if (var2 == null) {
            return null;
         }

         ArrayDeque var3 = new ArrayDeque<>(Arrays.asList(var2));
         return this.getShaderExpressionValueForDeque(var3);
      } catch (IOException var4) {
         throw new ShaderExpressionException(var4.getMessage(), var4);
      }
   }

   public ShaderExpressionValue getShaderExpressionValueForDeque(Deque var1) throws ShaderExpressionException {
      if (var1.isEmpty()) {
         return null;
      }

      LinkedList var2 = new LinkedList();
      LinkedList var3 = new LinkedList();
      ShaderExpressionValue var4 = this.getShaderExpressionValueForDeque_2(var1);
      checkNotNull(var4, "Missing expression");
      var2.add(var4);

      while (true) {
         ExpressionToken var5 = (ExpressionToken)var1.poll();
         if (var5 == null) {
            return this.computeShaderExpressionValue(var2, var3);
         }

         if (var5.getExpressionTokenType() != ExpressionTokenType.OPERATOR) {
            throw new ShaderExpressionException("Invalid operator: " + var5);
         }

         ShaderExpressionValue var6 = this.getShaderExpressionValueForDeque_2(var1);
         checkNotNull(var6, "Missing expression");
         var3.add(var5);
         var2.add(var6);
      }
   }

   public ShaderExpressionValue computeShaderExpressionValue(List var1, List var2) throws ShaderExpressionException {
      LinkedList var4 = new LinkedList();

      for (ExpressionToken var6 : client.util.DecompilerRuntime.<ExpressionToken>asIterable(var2)) {
         ShaderExpressionFunction var7 = ShaderExpressionFunction.computeShaderExpressionFunction(var6.getText());
         checkNotNull(var7, "Invalid operator: " + var6);
         var4.add(var7);
      }

      return this.computeShaderExpressionValue_2(var1, var4);
   }

   public ShaderExpressionValue computeShaderExpressionValue_2(List var1, List var2) throws ShaderExpressionException {
      if (var1.size() != var2.size() + 1) {
         throw new ShaderExpressionException("Invalid infix expression, expressions: " + var1.size() + ", operators: " + var2.size());
      }

      if (var1.size() == 1) {
         return (ShaderExpressionValue)var1.get(0);
      }

      int var4 = Integer.MAX_VALUE;
      int var5 = Integer.MIN_VALUE;

      for (ShaderExpressionFunction var7 : client.util.DecompilerRuntime.<ShaderExpressionFunction>asIterable(var2)) {
         var4 = Math.min(var7.getPrecedence(), var4);
         var5 = Math.max(var7.getPrecedence(), var5);
      }

      if (var5 >= var4 && var5 - var4 <= 10) {
         for (int var8 = var5; var8 >= var4; var8--) {
            this.reduceOperators(var1, var2, var8);
         }

         if (var1.size() == 1 && var2.size() == 0) {
            return (ShaderExpressionValue)var1.get(0);
         } else {
            throw new ShaderExpressionException("Error merging operators, expressions: " + var1.size() + ", operators: " + var2.size());
         }
      } else {
         throw new ShaderExpressionException("Invalid infix precedence, min: " + var4 + ", max: " + var5);
      }
   }

   public void reduceOperators(List var1, List var2, int var3) throws ShaderExpressionException {
      for (int var5 = 0; var5 < var2.size(); var5++) {
         ShaderExpressionFunction var6 = (ShaderExpressionFunction)var2.get(var5);
         if (var6.getPrecedence() == var3) {
            var2.remove(var5);
            ShaderExpressionValue var7 = (ShaderExpressionValue)var1.remove(var5);
            ShaderExpressionValue var8 = (ShaderExpressionValue)var1.remove(var5);
            ShaderExpressionValue var9 = computeShaderExpressionValue(var6, new ShaderExpressionValue[]{var7, var8});
            var1.add(var5, var9);
            var5--;
         }
      }
   }

   public ShaderExpressionValue getShaderExpressionValueForDeque_2(Deque var1) throws ShaderExpressionException {
      ExpressionToken var2 = (ExpressionToken)var1.poll();
      checkNotNull(var2, "Missing expression");
      switch (TokenTypeSwitchMap.valueArray[var2.getExpressionTokenType().ordinal()]) {
         case 1:
            return getShaderExpressionValueForExpressionToken(var2);
         case 2:
            ShaderExpressionFunction var3 = this.computeShaderExpressionFunction(var2, var1);
            if (var3 != null) {
               return this.computeShaderExpressionValue(var3, var1);
            }

            return this.getShaderExpressionValueForExpressionToken_2(var2);
         case 3:
            return this.computeShaderExpressionValue(var2, var1);
         case 4:
            ShaderExpressionFunction var4 = ShaderExpressionFunction.computeShaderExpressionFunction(var2.getText());
            checkNotNull(var4, "Invalid operator: " + var2);
            if (var4 == ShaderExpressionFunction.PLUS) {
               return this.getShaderExpressionValueForDeque_2(var1);
            } else if (var4 == ShaderExpressionFunction.MINUS) {
               ShaderExpressionValue var6 = this.getShaderExpressionValueForDeque_2(var1);
               return computeShaderExpressionValue(ShaderExpressionFunction.NEG, new ShaderExpressionValue[]{var6});
            } else if (var4 == ShaderExpressionFunction.NOT) {
               ShaderExpressionValue var5 = this.getShaderExpressionValueForDeque_2(var1);
               return computeShaderExpressionValue(ShaderExpressionFunction.NOT, new ShaderExpressionValue[]{var5});
            }
         default:
            throw new ShaderExpressionException("Invalid expression: " + var2);
      }
   }

   public static ShaderExpressionValue getShaderExpressionValueForExpressionToken(ExpressionToken var0) throws ShaderExpressionException {
      float var1 = Config.parseFloat(var0.getText(), Float.NaN);
      if (var1 == Float.NaN) {
         throw new ShaderExpressionException("Invalid float value: " + var0);
      } else {
         return new ShaderFloatValue(var1);
      }
   }

   public ShaderExpressionFunction computeShaderExpressionFunction(ExpressionToken var1, Deque var2) throws ShaderExpressionException {
      ExpressionToken var3 = (ExpressionToken)var2.peek();
      if (var3 != null && var3.getExpressionTokenType() == ExpressionTokenType.BRACKET_OPEN) {
         ShaderExpressionFunction var5 = ShaderExpressionFunction.computeShaderExpressionFunction(var3.getText());
         checkNotNull(var5, "Unknown function: " + var3);
         return var5;
      } else {
         ShaderExpressionFunction var4 = ShaderExpressionFunction.computeShaderExpressionFunction(var1.getText());
         if (var4 == null) {
            return null;
         } else if (var4.computeParameterCount(new ShaderExpressionValue[0]) > 0) {
            throw new ShaderExpressionException("Missing arguments: " + var4);
         } else {
            return var4;
         }
      }
   }

   public ShaderExpressionValue computeShaderExpressionValue(ShaderExpressionFunction var1, Deque var2) throws ShaderExpressionException {
      if (var1.computeParameterCount(new ShaderExpressionValue[0]) == 0) {
         ExpressionToken var3 = (ExpressionToken)var2.peek();
         if (var3 == null || var3.getExpressionTokenType() != ExpressionTokenType.BRACKET_OPEN) {
            return computeShaderExpressionValue(var1, new ShaderExpressionValue[0]);
         }
      }

      ExpressionToken var6 = (ExpressionToken)var2.poll();
      Deque var4 = computeDeque(var2, ExpressionTokenType.BRACKET_CLOSE, true);
      ShaderExpressionValue[] var5 = this.getShaderExpressionValueArrayForDeque(var4);
      return computeShaderExpressionValue(var1, var5);
   }

   public ShaderExpressionValue[] getShaderExpressionValueArrayForDeque(Deque var1) throws ShaderExpressionException {
      ArrayList var2 = new ArrayList();

      while (true) {
         Deque var3 = computeDeque(var1, ExpressionTokenType.COMMA, false);
         ShaderExpressionValue var4 = this.getShaderExpressionValueForDeque(var3);
         if (var4 == null) {
            return (ShaderExpressionValue[]) var2.toArray(new ShaderExpressionValue[var2.size()]);
         }

         var2.add(var4);
      }
   }

   public static ShaderExpressionValue computeShaderExpressionValue(ShaderExpressionFunction var0, ShaderExpressionValue[] var1) throws ShaderExpressionException {
      ShaderValueType[] var3 = var0.computeShaderValueTypeArray(var1);
      if (var1.length != var3.length) {
         String var15 = var0.getText();
         int var10003 = var1.length;
         int var8 = var3.length;
         int var9 = var10003;
         String var10 = var15;
         throw new ShaderExpressionException("Invalid number of arguments, function: \"" + var10 + "\", count arguments: " + var9 + ", should be: " + var8);
      }

      for (int var4 = 0; var4 < var1.length; var4++) {
         ShaderExpressionValue var5 = var1[var4];
         ShaderValueType var6 = var5.getShaderValueType();
         ShaderValueType var7 = var3[var4];
         if (var6 != var7) {
            String var10002 = var0.getText();
            String var10004 = String.valueOf(var6);
            String var11 = String.valueOf(var7);
            String var12 = var10004;
            int var13 = var4;
            String var14 = var10002;
            throw new ShaderExpressionException(
               "Invalid argument type, function: \"" + var14 + "\", index: " + var13 + ", type: " + var12 + ", should be: " + var11
            );
         }
      }

      if (var0.getShaderValueType() == ShaderValueType.FLOAT) {
         return new ShaderFunctionFloat(var0, var1);
      } else if (var0.getShaderValueType() == ShaderValueType.BOOL) {
         return new ShaderFunctionBool(var0, var1);
      } else if (var0.getShaderValueType() == ShaderValueType.FLOAT_ARRAY) {
         return new ShaderFunctionCall(var0, var1);
      } else {
         throw new ShaderExpressionException("Unknown function type: " + var0.getShaderValueType() + ", function: " + var0.getText());
      }
   }

   public ShaderExpressionValue getShaderExpressionValueForExpressionToken_2(ExpressionToken var1) throws ShaderExpressionException {
      if (this.modelResourceProvider == null) {
         throw new ShaderExpressionException("Model variable not found: " + var1);
      } else {
         ShaderExpressionValue var2 = this.modelResourceProvider.computeShaderExpressionValue(var1.getText());
         if (var2 == null) {
            throw new ShaderExpressionException("Model variable not found: " + var1);
         } else {
            return var2;
         }
      }
   }

   public ShaderExpressionValue computeShaderExpressionValue(ExpressionToken var1, Deque var2) throws ShaderExpressionException {
      Deque var3 = computeDeque(var2, ExpressionTokenType.BRACKET_CLOSE, true);
      return this.getShaderExpressionValueForDeque(var3);
   }

   public static Deque computeDeque(Deque var0, ExpressionTokenType var1, boolean var2) throws ShaderExpressionException {
      ArrayDeque var4 = new ArrayDeque();
      int var5 = 0;
      Iterator var6 = var0.iterator();

      while (var6.hasNext()) {
         ExpressionToken var7 = (ExpressionToken)var6.next();
         var6.remove();
         if (var5 == 0 && var7.getExpressionTokenType() == var1) {
            return var4;
         }

         var4.add(var7);
         if (var7.getExpressionTokenType() == ExpressionTokenType.BRACKET_OPEN) {
            var5++;
         }

         if (var7.getExpressionTokenType() == ExpressionTokenType.BRACKET_CLOSE) {
            var5--;
         }
      }

      if (var2) {
         throw new ShaderExpressionException("Missing end token: " + var1);
      } else {
         return var4;
      }
   }

   public static void checkNotNull(Object var0, String var1) throws ShaderExpressionException {
      if (var0 == null) {
         throw new ShaderExpressionException(var1);
      }
   }
}
