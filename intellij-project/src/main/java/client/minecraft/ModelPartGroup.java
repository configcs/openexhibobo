package client.minecraft;

import net.minecraft.util.ResourceLocation;

public class ModelPartGroup {
   public String entityName = null;
   public String basePath = null;
   public ResourceLocation resource = null;
   public ModelPart[] modelPartArray = null;
   public float shadowSize = 0.0F;

   public ModelPartGroup(String var1, String var2, ResourceLocation var3, ModelPart[] var4, float var5) {
      this.entityName = var1;
      this.basePath = var2;
      this.resource = var3;
      this.modelPartArray = var4;
      this.shadowSize = var5;
   }

   public String getText() {
      return this.entityName;
   }

   public String getText_2() {
      return this.basePath;
   }

   public ResourceLocation getResource() {
      return this.resource;
   }

   public ModelPart[] getModelPartArray() {
      return this.modelPartArray;
   }

   public float getAmount() {
      return this.shadowSize;
   }
}
