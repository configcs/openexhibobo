package client.minecraft;

import client.misc.ShaderFloatValue;
import client.util.EntityStatePredicate;
import client.util.ModelResourceProvider;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.biome.BiomeGenBase;

public class ExpressionResolver implements ModelResourceProvider {
   public Map expressions = new HashMap();

   public ExpressionResolver(Map var1) {
      this.initBuiltInExpressions();

      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(var1.keySet())) {
         ShaderExpressionValue var5 = (ShaderExpressionValue)var1.get(var4);
         this.registerExpression(var4, var5);
      }

   }

   public void initBuiltInExpressions() {
      StandardShaderUniform[] var2 = StandardShaderUniform.values();

      for(int var3 = 0; var3 < var2.length; ++var3) {
         StandardShaderUniform var4 = var2[var3];
         this.addUniformExpressions(this.expressions, var4);
      }

      EntityStatePredicate[] var9 = EntityStatePredicate.values();

      for(int var10 = 0; var10 < var9.length; ++var10) {
         EntityStatePredicate var5 = var9[var10];
         this.expressions.put(var5.getText(), var5);
      }

      for(BiomeGenBase var12 : client.util.DecompilerRuntime.<BiomeGenBase>asIterable(BiomeGenBase.BIOME_ID_MAP.values())) {
         String var6 = var12.biomeName.trim();
         var6 = "BIOME_" + var6.toUpperCase().replace(' ', '_');
         int var7 = var12.biomeID;
         ShaderFloatValue var8 = new ShaderFloatValue((float)var7);
         this.registerExpression(var6, var8);
      }

   }

   public void addUniformExpressions(Map var1, StandardShaderUniform var2) {
      String[] var4 = var2.getTextArray();
      if (var4 == null) {
         var1.put(var2.getText(), new ShaderOptionFloatExpression(var2));
      } else {
         for(int var5 = 0; var5 < var4.length; ++var5) {
            String var6 = var4[var5];
            String[] var7 = var2.getTextArray_2();
            if (var7 == null) {
               var1.put(var2.getText() + "." + var6, new ShaderOptionFloatExpression(var2, var5));
            } else {
               for(int var8 = 0; var8 < var7.length; ++var8) {
                  String var9 = var7[var8];
                  var1.put(var2.getText() + "." + var6 + "." + var9, new ShaderOptionFloatExpression(var2, var5, var8));
               }
            }
         }
      }

   }

   public boolean registerExpression(String var1, ShaderExpressionValue var2) {
      if (this.expressions.containsKey(var1)) {
         ShadersLogger.warn("Expression already defined: " + var1);
         return false;
      } else {
         this.expressions.put(var1, var2);
         return true;
      }
   }

   public ShaderExpressionValue computeShaderExpressionValue(String var1) {
      return (ShaderExpressionValue)this.expressions.get(var1);
   }

   public boolean containsExpression(String var1) {
      return this.expressions.containsKey(var1);
   }
}
