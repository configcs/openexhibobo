package client.minecraft;

import client.misc.ShaderUniformConstraints;
import client.misc.ShaderValueType;
import client.util.BooleanExpression;
import client.util.MathUtils;
import client.util.SmoothedValueCache;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;

public enum ShaderExpressionFunction {
   PLUS(10, ShaderValueType.FLOAT, "+", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   MINUS(10, ShaderValueType.FLOAT, "-", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   MUL(11, ShaderValueType.FLOAT, "*", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   DIV(11, ShaderValueType.FLOAT, "/", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   MOD(11, ShaderValueType.FLOAT, "%", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   NEG(12, ShaderValueType.FLOAT, "neg", new ShaderValueType[]{ShaderValueType.FLOAT}),
   INSTANCE(ShaderValueType.FLOAT, "pi", new ShaderValueType[0]),
   SIN(ShaderValueType.FLOAT, "sin", new ShaderValueType[]{ShaderValueType.FLOAT}),
   COS(ShaderValueType.FLOAT, "cos", new ShaderValueType[]{ShaderValueType.FLOAT}),
   ASIN(ShaderValueType.FLOAT, "asin", new ShaderValueType[]{ShaderValueType.FLOAT}),
   ACOS(ShaderValueType.FLOAT, "acos", new ShaderValueType[]{ShaderValueType.FLOAT}),
   TAN(ShaderValueType.FLOAT, "tan", new ShaderValueType[]{ShaderValueType.FLOAT}),
   ATAN(ShaderValueType.FLOAT, "atan", new ShaderValueType[]{ShaderValueType.FLOAT}),
   ATAN2(ShaderValueType.FLOAT, "atan2", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   TORAD(ShaderValueType.FLOAT, "torad", new ShaderValueType[]{ShaderValueType.FLOAT}),
   TODEG(ShaderValueType.FLOAT, "todeg", new ShaderValueType[]{ShaderValueType.FLOAT}),
   MIN(
      ShaderValueType.FLOAT,
      "min",
      new ShaderUniformConstraints()
         .computeShaderUniformConstraints_3(new ShaderValueType[]{ShaderValueType.FLOAT})
         .computeShaderUniformConstraints(new ShaderValueType[]{ShaderValueType.FLOAT})
   ),
   MAX(
      ShaderValueType.FLOAT,
      "max",
      new ShaderUniformConstraints()
         .computeShaderUniformConstraints_3(new ShaderValueType[]{ShaderValueType.FLOAT})
         .computeShaderUniformConstraints(new ShaderValueType[]{ShaderValueType.FLOAT})
   ),
   CLAMP(ShaderValueType.FLOAT, "clamp", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   ABS(ShaderValueType.FLOAT, "abs", new ShaderValueType[]{ShaderValueType.FLOAT}),
   FLOOR(ShaderValueType.FLOAT, "floor", new ShaderValueType[]{ShaderValueType.FLOAT}),
   CEIL(ShaderValueType.FLOAT, "ceil", new ShaderValueType[]{ShaderValueType.FLOAT}),
   EXP(ShaderValueType.FLOAT, "exp", new ShaderValueType[]{ShaderValueType.FLOAT}),
   FRAC(ShaderValueType.FLOAT, "frac", new ShaderValueType[]{ShaderValueType.FLOAT}),
   LOG(ShaderValueType.FLOAT, "log", new ShaderValueType[]{ShaderValueType.FLOAT}),
   POW(ShaderValueType.FLOAT, "pow", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   RANDOM(ShaderValueType.FLOAT, "random", new ShaderValueType[0]),
   ROUND(ShaderValueType.FLOAT, "round", new ShaderValueType[]{ShaderValueType.FLOAT}),
   SIGNUM(ShaderValueType.FLOAT, "signum", new ShaderValueType[]{ShaderValueType.FLOAT}),
   SQRT(ShaderValueType.FLOAT, "sqrt", new ShaderValueType[]{ShaderValueType.FLOAT}),
   FMOD(ShaderValueType.FLOAT, "fmod", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   TIME(ShaderValueType.FLOAT, "time", new ShaderValueType[0]),
   INSTANCE_2(
      ShaderValueType.FLOAT,
      "if",
      new ShaderUniformConstraints()
         .computeShaderUniformConstraints_3(new ShaderValueType[]{ShaderValueType.BOOL, ShaderValueType.FLOAT})
         .computeShaderUniformConstraints(new ShaderValueType[]{ShaderValueType.BOOL, ShaderValueType.FLOAT})
         .computeShaderUniformConstraints_2(new ShaderValueType[]{ShaderValueType.FLOAT})
   ),
   NOT(12, ShaderValueType.BOOL, "!", new ShaderValueType[]{ShaderValueType.BOOL}),
   AND(3, ShaderValueType.BOOL, "&&", new ShaderValueType[]{ShaderValueType.BOOL, ShaderValueType.BOOL}),
   INSTANCE_3(2, ShaderValueType.BOOL, "||", new ShaderValueType[]{ShaderValueType.BOOL, ShaderValueType.BOOL}),
   GREATER(8, ShaderValueType.BOOL, ">", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   GREATER_OR_EQUAL(8, ShaderValueType.BOOL, ">=", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   SMALLER(8, ShaderValueType.BOOL, "<", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   SMALLER_OR_EQUAL(8, ShaderValueType.BOOL, "<=", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   EQUAL(7, ShaderValueType.BOOL, "==", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   NOT_EQUAL(7, ShaderValueType.BOOL, "!=", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   BETWEEN(7, ShaderValueType.BOOL, "between", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   EQUALS(7, ShaderValueType.BOOL, "equals", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   INSTANCE_4(
      ShaderValueType.BOOL,
      "in",
      new ShaderUniformConstraints()
         .computeShaderUniformConstraints_3(new ShaderValueType[]{ShaderValueType.FLOAT})
         .computeShaderUniformConstraints(new ShaderValueType[]{ShaderValueType.FLOAT})
         .computeShaderUniformConstraints_2(new ShaderValueType[]{ShaderValueType.FLOAT})
   ),
   SMOOTH(
      ShaderValueType.FLOAT,
      "smooth",
      new ShaderUniformConstraints()
         .computeShaderUniformConstraints_3(new ShaderValueType[]{ShaderValueType.FLOAT})
         .computeShaderUniformConstraints(new ShaderValueType[]{ShaderValueType.FLOAT})
         .computeShaderUniformConstraints(4)
   ),
   TRUE(ShaderValueType.BOOL, "true", new ShaderValueType[0]),
   FALSE(ShaderValueType.BOOL, "false", new ShaderValueType[0]),
   VEC2(ShaderValueType.FLOAT_ARRAY, "vec2", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   VEC3(ShaderValueType.FLOAT_ARRAY, "vec3", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT, ShaderValueType.FLOAT}),
   VEC4(ShaderValueType.FLOAT_ARRAY, "vec4", new ShaderValueType[]{ShaderValueType.FLOAT, ShaderValueType.FLOAT, ShaderValueType.FLOAT, ShaderValueType.FLOAT});

   public final int precedence;
   public final ShaderValueType shaderValueType;
   public final String symbol;
   public final ShaderFunctionSignature shaderFunctionSignature;
   public static ShaderExpressionFunction[] VALUES = values();
   public static final Map FUNCTION_MAP = new HashMap();
   public static final ShaderExpressionFunction[] shaderExpressionFunctionArray = getShaderExpressionFunctionArray();
   public static final long TICKS_PER_DAY = 24000L;

   ShaderExpressionFunction(ShaderValueType arg2, String arg3, ShaderValueType[] arg4) {
      this(0, arg2, arg3, arg4);
   }

   ShaderExpressionFunction(int arg2, ShaderValueType arg3, String arg4, ShaderValueType[] arg5) {
      this(arg2, arg3, arg4, new ShaderFunctionTypes(arg5));
   }

   ShaderExpressionFunction(ShaderValueType arg2, String arg3, ShaderFunctionSignature arg4) {
      this(0, arg2, arg3, arg4);
   }

   ShaderExpressionFunction(int arg2, ShaderValueType arg3, String arg4, ShaderFunctionSignature arg5) {
      this.precedence = arg2;
      this.shaderValueType = arg3;
      this.symbol = arg4;
      this.shaderFunctionSignature = arg5;
   }

   public String getText() {
      return this.symbol;
   }

   public int getPrecedence() {
      return this.precedence;
   }

   public ShaderValueType getShaderValueType() {
      return this.shaderValueType;
   }

   public ShaderFunctionSignature getShaderFunctionSignature() {
      return this.shaderFunctionSignature;
   }

   public int computeParameterCount(ShaderExpressionValue[] var1) {
      return this.shaderFunctionSignature.computeShaderValueTypeArray(var1).length;
   }

   public ShaderValueType[] computeShaderValueTypeArray(ShaderExpressionValue[] var1) {
      return this.shaderFunctionSignature.computeShaderValueTypeArray(var1);
   }

   public float evaluateFloat(ShaderExpressionValue[] var1) {
      switch (this) {
         case PLUS:
            return computeFloatArg(var1, 0) + computeFloatArg(var1, 1);
         case MINUS:
            return computeFloatArg(var1, 0) - computeFloatArg(var1, 1);
         case MUL:
            return computeFloatArg(var1, 0) * computeFloatArg(var1, 1);
         case DIV:
            return computeFloatArg(var1, 0) / computeFloatArg(var1, 1);
         case MOD:
            float var3 = computeFloatArg(var1, 0);
            float var4 = computeFloatArg(var1, 1);
            return var3 - var4 * (int)(var3 / var4);
         case NEG:
            return -computeFloatArg(var1, 0);
         case INSTANCE:
            return MathHelper.PI;
         case SIN:
            return MathHelper.sin(computeFloatArg(var1, 0));
         case COS:
            return MathHelper.cos(computeFloatArg(var1, 0));
         case ASIN:
            return MathUtils.asin(computeFloatArg(var1, 0));
         case ACOS:
            return MathUtils.acos(computeFloatArg(var1, 0));
         case TAN:
            return (float)Math.tan(computeFloatArg(var1, 0));
         case ATAN:
            return (float)Math.atan(computeFloatArg(var1, 0));
         case ATAN2:
            return (float)MathHelper.atan2(computeFloatArg(var1, 0), computeFloatArg(var1, 1));
         case TORAD:
            return MathUtils.toRadians(computeFloatArg(var1, 0));
         case TODEG:
            return MathUtils.toDegrees(computeFloatArg(var1, 0));
         case MIN:
            return this.computeMin(var1);
         case MAX:
            return this.computeMax(var1);
         case CLAMP:
            return MathHelper.clamp_float(computeFloatArg(var1, 0), computeFloatArg(var1, 1), computeFloatArg(var1, 2));
         case ABS:
            return MathHelper.abs(computeFloatArg(var1, 0));
         case FLOOR:
            return MathHelper.floorFloat(computeFloatArg(var1, 0));
         case CEIL:
            return MathHelper.ceilFloat(computeFloatArg(var1, 0));
         case EXP:
            return (float)Math.exp(computeFloatArg(var1, 0));
         case FRAC:
            return (float)MathHelper.frac(computeFloatArg(var1, 0));
         case LOG:
            return (float)Math.log(computeFloatArg(var1, 0));
         case POW:
            return (float)Math.pow(computeFloatArg(var1, 0), computeFloatArg(var1, 1));
         case RANDOM:
            return (float)Math.random();
         case ROUND:
            return Math.round(computeFloatArg(var1, 0));
         case SIGNUM:
            return Math.signum(computeFloatArg(var1, 0));
         case SQRT:
            return MathHelper.sqrt_float(computeFloatArg(var1, 0));
         case FMOD:
            float var5 = computeFloatArg(var1, 0);
            float var6 = computeFloatArg(var1, 1);
            return var5 - var6 * MathHelper.floorFloat(var5 / var6);
         case TIME:
            Minecraft var7 = Minecraft.getMinecraft();
            WorldClient var8 = var7.theWorld;
            if (var8 == null) {
               return 0.0F;
            }

            return (float)(var8.j() % TICKS_PER_DAY) + Config.partialTicks;
         case INSTANCE_2:
            int var9 = (var1.length - 1) / 2;

            for (int var15 = 0; var15 < var9; var15++) {
               int var16 = var15 * 2;
               if (matches(var1, var16)) {
                  return computeFloatArg(var1, var16 + 1);
               }
            }

            return computeFloatArg(var1, var9 * 2);
         case NOT:
         case AND:
         case INSTANCE_3:
         case GREATER:
         case GREATER_OR_EQUAL:
         case SMALLER:
         case SMALLER_OR_EQUAL:
         case EQUAL:
         case NOT_EQUAL:
         case BETWEEN:
         case EQUALS:
         case INSTANCE_4:
         default:
            Config.warn("Unknown function type: " + this);
            return 0.0F;
         case SMOOTH:
            int var10 = (int)computeFloatArg(var1, 0);
            float var11 = computeFloatArg(var1, 1);
            float var12 = var1.length > 2 ? computeFloatArg(var1, 2) : 1.0F;
            float var13 = var1.length > 3 ? computeFloatArg(var1, 3) : var12;
            return SmoothedValueCache.getSmoothedValue(var10, var11, var12, var13);
      }
   }

   public float computeMin(ShaderExpressionValue[] var1) {
      if (var1.length == 2) {
         return Math.min(computeFloatArg(var1, 0), computeFloatArg(var1, 1));
      }

      float var3 = computeFloatArg(var1, 0);

      for (int var4 = 1; var4 < var1.length; var4++) {
         float var5 = computeFloatArg(var1, var4);
         if (var5 < var3) {
            var3 = var5;
         }
      }

      return var3;
   }

   public float computeMax(ShaderExpressionValue[] var1) {
      if (var1.length == 2) {
         return Math.max(computeFloatArg(var1, 0), computeFloatArg(var1, 1));
      }

      float var3 = computeFloatArg(var1, 0);

      for (int var4 = 1; var4 < var1.length; var4++) {
         float var5 = computeFloatArg(var1, var4);
         if (var5 > var3) {
            var3 = var5;
         }
      }

      return var3;
   }

   public static float computeFloatArg(ShaderExpressionValue[] var0, int var1) {
      FloatExpressionVariable var2 = (FloatExpressionVariable)var0[var1];
      return var2.getAmount();
   }

   public boolean matches(ShaderExpressionValue[] var1) {
      switch (this) {
         case NOT:
            return !matches(var1, 0);
         case AND:
            return matches(var1, 0) && matches(var1, 1);
         case INSTANCE_3:
            return matches(var1, 0) || matches(var1, 1);
         case GREATER:
            return computeFloatArg(var1, 0) > computeFloatArg(var1, 1);
         case GREATER_OR_EQUAL:
            return computeFloatArg(var1, 0) >= computeFloatArg(var1, 1);
         case SMALLER:
            return computeFloatArg(var1, 0) < computeFloatArg(var1, 1);
         case SMALLER_OR_EQUAL:
            return computeFloatArg(var1, 0) <= computeFloatArg(var1, 1);
         case EQUAL:
            return computeFloatArg(var1, 0) == computeFloatArg(var1, 1);
         case NOT_EQUAL:
            return computeFloatArg(var1, 0) != computeFloatArg(var1, 1);
         case BETWEEN:
            float var3 = computeFloatArg(var1, 0);
            return var3 >= computeFloatArg(var1, 1) && var3 <= computeFloatArg(var1, 2);
         case EQUALS:
            float var4 = computeFloatArg(var1, 0) - computeFloatArg(var1, 1);
            float var5 = computeFloatArg(var1, 2);
            return Math.abs(var4) <= var5;
         case INSTANCE_4:
            float var6 = computeFloatArg(var1, 0);

            for (int var7 = 1; var7 < var1.length; var7++) {
               float var8 = computeFloatArg(var1, var7);
               if (var6 == var8) {
                  return true;
               }
            }

            return false;
         case SMOOTH:
         default:
            Config.warn("Unknown function type: " + this);
            return false;
         case TRUE:
            return true;
         case FALSE:
            return false;
      }
   }

   public static boolean matches(ShaderExpressionValue[] var0, int var1) {
      BooleanExpression var2 = (BooleanExpression)var0[var1];
      return var2.evaluate();
   }

   public float[] computeAmountArray(ShaderExpressionValue[] var1) {
      switch (this) {
         case VEC2:
            return new float[]{computeFloatArg(var1, 0), computeFloatArg(var1, 1)};
         case VEC3:
            return new float[]{computeFloatArg(var1, 0), computeFloatArg(var1, 1), computeFloatArg(var1, 2)};
         case VEC4:
            return new float[]{computeFloatArg(var1, 0), computeFloatArg(var1, 1), computeFloatArg(var1, 2), computeFloatArg(var1, 3)};
         default:
            Config.warn("Unknown function type: " + this);
            return null;
      }
   }

   public static ShaderExpressionFunction computeShaderExpressionFunction(String var0) {
      for (int var2 = 0; var2 < VALUES.length; var2++) {
         ShaderExpressionFunction var3 = VALUES[var2];
         if (var3.getText().equals(var0)) {
            return var3;
         }
      }

      return null;
   }

   public static ShaderExpressionFunction[] getShaderExpressionFunctionArray() {
      return new ShaderExpressionFunction[]{
         PLUS,
         MINUS,
         MUL,
         DIV,
         MOD,
         NEG,
         INSTANCE,
         SIN,
         COS,
         ASIN,
         ACOS,
         TAN,
         ATAN,
         ATAN2,
         TORAD,
         TODEG,
         MIN,
         MAX,
         CLAMP,
         ABS,
         FLOOR,
         CEIL,
         EXP,
         FRAC,
         LOG,
         POW,
         RANDOM,
         ROUND,
         SIGNUM,
         SQRT,
         FMOD,
         TIME,
         INSTANCE_2,
         NOT,
         AND,
         INSTANCE_3,
         GREATER,
         GREATER_OR_EQUAL,
         SMALLER,
         SMALLER_OR_EQUAL,
         EQUAL,
         NOT_EQUAL,
         BETWEEN,
         EQUALS,
         INSTANCE_4,
         SMOOTH,
         TRUE,
         FALSE,
         VEC2,
         VEC3,
         VEC4
      };
   }
}
