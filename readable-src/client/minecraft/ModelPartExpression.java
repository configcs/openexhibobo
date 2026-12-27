package client.minecraft;

import client.misc.ShaderValueType;
import net.minecraft.client.model.ModelRenderer;

public class ModelPartExpression implements FloatExpressionVariable {
   public String expression;
   public ModelRenderer modelRenderer;
   public ModelPartField modelPartField;

   public ModelPartExpression(String var1, ModelRenderer var2, ModelPartField var3) {
      this.expression = var1;
      this.modelRenderer = var2;
      this.modelPartField = var3;
   }

   public ShaderValueType getShaderValueType() {
      return ShaderValueType.FLOAT;
   }

   public float getAmount() {
      return this.getFieldValue();
   }

   public float getFieldValue() {
      return this.modelPartField.getFloatForModelRenderer(this.modelRenderer);
   }

   public void setFieldValue(float var1) {
      this.modelPartField.setFloatForModelRenderer(this.modelRenderer, var1);
   }

   public String toString() {
      return this.expression;
   }
}
