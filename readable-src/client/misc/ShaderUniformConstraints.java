package client.misc;

import client.minecraft.ShaderExpressionValue;
import client.minecraft.ShaderFunctionSignature;
import java.util.ArrayList;
import java.util.Arrays;

public class ShaderUniformConstraints implements ShaderFunctionSignature {
   public final ShaderValueType[] shaderValueTypeArray;
   public final ShaderValueType[] shaderValueTypeArray_2;
   public final ShaderValueType[] shaderValueTypeArray_3;
   public int maxValueCount;
   public static final ShaderValueType[] shaderValueTypeArray_4 = new ShaderValueType[0];

   public ShaderUniformConstraints() {
      this((ShaderValueType[])null, (ShaderValueType[])null, (ShaderValueType[])null);
   }

   public ShaderUniformConstraints(ShaderValueType[] var1, ShaderValueType[] var2, ShaderValueType[] var3) {
      this(var1, var2, var3, Integer.MAX_VALUE);
   }

   public ShaderUniformConstraints(ShaderValueType[] var1, ShaderValueType[] var2, ShaderValueType[] var3, int var4) {
      this.maxValueCount = Integer.MAX_VALUE;
      this.shaderValueTypeArray = computeShaderValueTypeArray(var1);
      this.shaderValueTypeArray_2 = computeShaderValueTypeArray(var2);
      this.shaderValueTypeArray_3 = computeShaderValueTypeArray(var3);
      this.maxValueCount = var4;
   }

   public static ShaderValueType[] computeShaderValueTypeArray(ShaderValueType[] var0) {
      return var0 == null ? shaderValueTypeArray_4 : var0;
   }

   public ShaderValueType[] getShaderValueTypeArray() {
      return this.shaderValueTypeArray;
   }

   public ShaderValueType[] getShaderValueTypeArray_2() {
      return this.shaderValueTypeArray_2;
   }

   public ShaderValueType[] getShaderValueTypeArray_3() {
      return this.shaderValueTypeArray_3;
   }

   public int getLeadingValueTypeCount() {
      return this.shaderValueTypeArray == null ? 0 : this.shaderValueTypeArray.length;
   }

   public ShaderValueType[] computeShaderValueTypeArray(ShaderExpressionValue[] var1) {
      int var3 = this.shaderValueTypeArray.length + this.shaderValueTypeArray_3.length;
      int var4 = var1.length - var3;
      int var5 = 0;

      for(int var6 = 0; var6 + this.shaderValueTypeArray_2.length <= var4 && var3 + var6 + this.shaderValueTypeArray_2.length <= this.maxValueCount; var6 += this.shaderValueTypeArray_2.length) {
         ++var5;
      }

      ArrayList var8 = new ArrayList();
      var8.addAll(Arrays.asList(this.shaderValueTypeArray));

      for(int var7 = 0; var7 < var5; ++var7) {
         var8.addAll(Arrays.asList(this.shaderValueTypeArray_2));
      }

      var8.addAll(Arrays.asList(this.shaderValueTypeArray_3));
      ShaderValueType[] var9 = (ShaderValueType[])var8.toArray(new ShaderValueType[var8.size()]);
      return var9;
   }

   public ShaderUniformConstraints computeShaderUniformConstraints_3(ShaderValueType[] var1) {
      return new ShaderUniformConstraints(var1, this.shaderValueTypeArray_2, this.shaderValueTypeArray_3);
   }

   public ShaderUniformConstraints computeShaderUniformConstraints(ShaderValueType[] var1) {
      return new ShaderUniformConstraints(this.shaderValueTypeArray, var1, this.shaderValueTypeArray_3);
   }

   public ShaderUniformConstraints computeShaderUniformConstraints_2(ShaderValueType[] var1) {
      return new ShaderUniformConstraints(this.shaderValueTypeArray, this.shaderValueTypeArray_2, var1);
   }

   public ShaderUniformConstraints computeShaderUniformConstraints(int var1) {
      return new ShaderUniformConstraints(this.shaderValueTypeArray, this.shaderValueTypeArray_2, this.shaderValueTypeArray_3, var1);
   }
}
