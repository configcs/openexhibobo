package client.misc;

import client.minecraft.FloatExpressionVariable;
import client.minecraft.ShaderExpressionFloatArray;
import client.minecraft.ShaderExpressionValue;
import client.minecraft.ShaderUniform;
import client.minecraft.ShaderUniform1f;
import client.minecraft.ShaderUniform2f;
import client.minecraft.ShaderUniform4f;
import client.minecraft.optifine.UniformIntTracker;
import client.util.BooleanExpression;
import client.util.ShaderUniformVec3;

public enum ShaderUniformType {
   BOOL,
   INT,
   FLOAT,
   VEC2,
   VEC3,
   VEC4;

   public static final ShaderUniformType[] shaderUniformTypeArray = getShaderUniformTypeArray();

   public ShaderUniform computeShaderUniform(String var1) {
      switch (this) {
         case BOOL:
            return new UniformIntTracker(var1);
         case INT:
            return new UniformIntTracker(var1);
         case FLOAT:
            return new ShaderUniform1f(var1);
         case VEC2:
            return new ShaderUniform2f(var1);
         case VEC3:
            return new ShaderUniformVec3(var1);
         case VEC4:
            return new ShaderUniform4f(var1);
         default:
            throw new RuntimeException("Unknown uniform type: " + this);
      }
   }

   public void updateUniform(ShaderExpressionValue var1, ShaderUniform var2) {
      switch (this) {
         case BOOL:
            this.updateBooleanUniform((BooleanExpression)var1, (UniformIntTracker)var2);
            return;
         case INT:
            this.updateIntFromFloat((FloatExpressionVariable)var1, (UniformIntTracker)var2);
            return;
         case FLOAT:
            this.updateFloatUniform((FloatExpressionVariable)var1, (ShaderUniform1f)var2);
            return;
         case VEC2:
            this.updateVec2Uniform((ShaderExpressionFloatArray)var1, (ShaderUniform2f)var2);
            return;
         case VEC3:
            this.updateVec3Uniform((ShaderExpressionFloatArray)var1, (ShaderUniformVec3)var2);
            return;
         case VEC4:
            this.updateVec4Uniform((ShaderExpressionFloatArray)var1, (ShaderUniform4f)var2);
            return;
         default:
            throw new RuntimeException("Unknown uniform type: " + this);
      }
   }

   public void updateBooleanUniform(BooleanExpression var1, UniformIntTracker var2) {
      boolean var3 = var1.evaluate();
      int var4 = var3 ? 1 : 0;
      var2.setValue(var4);
   }

   public void updateIntFromFloat(FloatExpressionVariable var1, UniformIntTracker var2) {
      int var3 = (int)var1.getAmount();
      var2.setValue(var3);
   }

   public void updateFloatUniform(FloatExpressionVariable var1, ShaderUniform1f var2) {
      float var3 = var1.getAmount();
      var2.setAmount(var3);
   }

   public void updateVec2Uniform(ShaderExpressionFloatArray var1, ShaderUniform2f var2) {
      float[] var3 = var1.getAmountArray();
      if (var3.length != 2) {
         throw new RuntimeException("Value length is not 2, length: " + var3.length);
      }

      var2.setAmount(var3[0], var3[1]);
   }

   public void updateVec3Uniform(ShaderExpressionFloatArray var1, ShaderUniformVec3 var2) {
      float[] var3 = var1.getAmountArray();
      if (var3.length != 3) {
         throw new RuntimeException("Value length is not 3, length: " + var3.length);
      }

      var2.setValue(var3[0], var3[1], var3[2]);
   }

   public void updateVec4Uniform(ShaderExpressionFloatArray var1, ShaderUniform4f var2) {
      float[] var3 = var1.getAmountArray();
      if (var3.length != 4) {
         throw new RuntimeException("Value length is not 4, length: " + var3.length);
      }

      var2.setAmount(var3[0], var3[1], var3[2], var3[3]);
   }

   public boolean isShaderValueType(ShaderValueType var1) {
      switch (this) {
         case BOOL:
            return var1 == ShaderValueType.BOOL;
         case INT:
            return var1 == ShaderValueType.FLOAT;
         case FLOAT:
            return var1 == ShaderValueType.FLOAT;
         case VEC2:
         case VEC3:
         case VEC4:
            return var1 == ShaderValueType.FLOAT_ARRAY;
         default:
            throw new RuntimeException("Unknown uniform type: " + this);
      }
   }

   public static ShaderUniformType computeShaderUniformType(String var0) {
      ShaderUniformType[] var2 = values();

      for (int var3 = 0; var3 < var2.length; var3++) {
         ShaderUniformType var4 = var2[var3];
         if (var4.name().toLowerCase().equals(var0)) {
            return var4;
         }
      }

      return null;
   }

   public static ShaderUniformType[] getShaderUniformTypeArray() {
      return new ShaderUniformType[]{BOOL, INT, FLOAT, VEC2, VEC3, VEC4};
   }
}
