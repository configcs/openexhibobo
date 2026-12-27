package client.minecraft;

import client.minecraft.optifine.ModelFactory;
import client.util.ExpressionParser;
import net.minecraft.src.Config;

public class ModelExpressionVariable {
   public String variableName;
   public String expression;
   public ModelPartExpression modelPartExpression;
   public FloatExpressionVariable floatExpressionVariable;

   public boolean isModelFactory(ModelFactory var1) {
      this.modelPartExpression = var1.computeModelPartExpression(this.variableName);
      if (this.modelPartExpression == null) {
         Config.warn("Model variable not found: " + this.variableName);
         return false;
      } else {
         try {
            ExpressionParser var3 = new ExpressionParser(var1);
            this.floatExpressionVariable = var3.computeFloatExpressionVariable(this.expression);
            return true;
         } catch (ShaderExpressionException var4) {
            Config.warn("Error parsing expression: " + this.expression);
            String var10000 = var4.getClass().getName();
            Config.warn(var10000 + ": " + var4.getMessage());
            return false;
         }
      }
   }

   public ModelExpressionVariable(String var1, String var2) {
      this.variableName = var1;
      this.expression = var2;
   }

   public void evaluate() {
      float var1 = this.floatExpressionVariable.getAmount();
      this.modelPartExpression.setFieldValue(var1);
   }
}
