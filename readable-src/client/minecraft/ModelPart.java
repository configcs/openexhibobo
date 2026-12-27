package client.minecraft;

import net.minecraft.client.model.ModelRenderer;

public class ModelPart {
   public String partName;
   public boolean isAttach;
   public ModelRenderer modelRenderer;
   public ModelConditionList modelConditionList;

   public ModelPart(String var1, boolean var2, ModelRenderer var3, ModelConditionList var4) {
      this.partName = var1;
      this.isAttach = var2;
      this.modelRenderer = var3;
      this.modelConditionList = var4;
   }

   public ModelRenderer getModelRenderer() {
      return this.modelRenderer;
   }

   public String getText() {
      return this.partName;
   }

   public boolean isAttach() {
      return this.isAttach;
   }

   public ModelConditionList getModelConditionList() {
      return this.modelConditionList;
   }
}
