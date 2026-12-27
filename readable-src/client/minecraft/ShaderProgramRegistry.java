package client.minecraft;

import client.util.ShaderProgramType;
import java.util.ArrayList;
import java.util.List;

public class ShaderProgramRegistry {
   public final List programs = new ArrayList();
   public final ShaderProgram shaderProgram;

   public ShaderProgramRegistry() {
      this.shaderProgram = this.computeShaderProgram("", ShaderProgramType.NONE, true);
   }

   public ShaderProgram computeShaderProgram(String var1, ShaderProgramType var2, ShaderProgram var3) {
      int var4 = this.programs.size();
      ShaderProgram var5 = new ShaderProgram(var4, var1, var2, var3);
      this.programs.add(var5);
      return var5;
   }

   public ShaderProgram computeShaderProgram(String var1, ShaderProgramType var2, boolean var3) {
      int var4 = this.programs.size();
      ShaderProgram var5 = new ShaderProgram(var4, var1, var2, var3);
      this.programs.add(var5);
      return var5;
   }

   public ShaderProgram computeShaderProgram(String var1, ShaderProgram var2) {
      return this.computeShaderProgram(var1, ShaderProgramType.GBUFFERS, var2);
   }

   public ShaderProgram computeShaderProgram_4(String var1) {
      return this.computeShaderProgram(var1, ShaderProgramType.COMPOSITE, this.shaderProgram);
   }

   public ShaderProgram computeShaderProgram(String var1) {
      return this.computeShaderProgram(var1, ShaderProgramType.DEFERRED, this.shaderProgram);
   }

   public ShaderProgram computeShaderProgram_2(String var1, ShaderProgram var2) {
      return this.computeShaderProgram(var1, ShaderProgramType.SHADOW, var2);
   }

   public ShaderProgram computeShaderProgram_3(String var1) {
      return this.computeShaderProgram(var1, ShaderProgramType.NONE, true);
   }

   public ShaderProgram[] computeShaderProgramArray_2(String var1, int var2) {
      ShaderProgram[] var3 = new ShaderProgram[var2];

      for(int var4 = 0; var4 < var2; ++var4) {
         String var5 = var4 == 0 ? var1 : var1 + var4;
         var3[var4] = this.computeShaderProgram_4(var5);
      }

      return var3;
   }

   public ShaderProgram[] computeShaderProgramArray(String var1, int var2) {
      ShaderProgram[] var3 = new ShaderProgram[var2];

      for(int var4 = 0; var4 < var2; ++var4) {
         String var5 = var4 == 0 ? var1 : var1 + var4;
         var3[var4] = this.computeShaderProgram(var5);
      }

      return var3;
   }

   public ShaderProgram getShaderProgram() {
      return this.shaderProgram;
   }

   public int getProgramCount() {
      return this.programs.size();
   }

   public ShaderProgram computeShaderProgram_2(String var1) {
      if (var1 == null) {
         return null;
      } else {
         for(int var3 = 0; var3 < this.programs.size(); ++var3) {
            ShaderProgram var4 = (ShaderProgram)this.programs.get(var3);
            String var5 = var4.getText();
            if (var5.equals(var1)) {
               return var4;
            }
         }

         return null;
      }
   }

   public String[] getTextArray() {
      String[] var2 = new String[this.programs.size()];

      for(int var3 = 0; var3 < var2.length; ++var3) {
         var2[var3] = ((ShaderProgram)this.programs.get(var3)).getText();
      }

      return var2;
   }

   public ShaderProgram[] getShaderProgramArray() {
      ShaderProgram[] var1 = (ShaderProgram[])this.programs.toArray(new ShaderProgram[this.programs.size()]);
      return var1;
   }

   public ShaderProgram[] computeShaderProgramArray(ShaderProgram var1, ShaderProgram var2) {
      int var4 = var1.getIndex();
      int var5 = var2.getIndex();
      if (var4 > var5) {
         int var6 = var4;
         var4 = var5;
         var5 = var6;
      }

      ShaderProgram[] var8 = new ShaderProgram[var5 - var4 + 1];

      for(int var7 = 0; var7 < var8.length; ++var7) {
         var8[var7] = (ShaderProgram)this.programs.get(var4 + var7);
      }

      return var8;
   }

   public String toString() {
      return this.programs.toString();
   }
}
