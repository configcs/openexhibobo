package client.minecraft;

import client.minecraft.optifine.ModelFactory;

public class ModelConditionList {
   public ModelExpressionVariable[] modelExpressionVariableArray;

   public ModelConditionList(ModelExpressionVariable[] var1) {
      this.modelExpressionVariableArray = var1;
   }

   public void updateExpressions() {
      for(int var2 = 0; var2 < this.modelExpressionVariableArray.length; ++var2) {
         ModelExpressionVariable var3 = this.modelExpressionVariableArray[var2];
         var3.evaluate();
      }

   }

   public boolean isModelFactory(ModelFactory var1) {
      for(int var3 = 0; var3 < this.modelExpressionVariableArray.length; ++var3) {
         ModelExpressionVariable var4 = this.modelExpressionVariableArray[var3];
         if (!var4.isModelFactory(var1)) {
            return false;
         }
      }

      return true;
   }
}
