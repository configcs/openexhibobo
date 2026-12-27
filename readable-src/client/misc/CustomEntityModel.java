package client.misc;

import client.minecraft.ModelTextureBinding;
import java.util.ArrayList;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public abstract class CustomEntityModel {
   public Class clazz;
   public String modelName;
   public float shadowSize;
   public String[] textArray;

   public CustomEntityModel(Class var1, String var2, float var3) {
      this.clazz = var1;
      this.modelName = var2;
      this.shadowSize = var3;
   }

   public CustomEntityModel(Class var1, String var2, float var3, String[] var4) {
      this.clazz = var1;
      this.modelName = var2;
      this.shadowSize = var3;
      this.textArray = var4;
   }

   public Class getClazz() {
      return this.clazz;
   }

   public String getText() {
      return this.modelName;
   }

   public String[] getTextArray_2() {
      return this.textArray;
   }

   public float getAmount() {
      return this.shadowSize;
   }

   public abstract ModelBase getModelBase();

   public abstract ModelRenderer computeModelRenderer(ModelBase var1, String var2);

   public abstract String[] getTextArray();

   public abstract ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2);

   public ModelRenderer[] getModelRendererArrayForModelBase(ModelBase var1) {
      String[] var3 = this.getTextArray();
      ArrayList var4 = new ArrayList();
      int var5 = 0;
      if (var5 < var3.length) {
         String var6 = var3[var5];
         ModelRenderer var7 = this.computeModelRenderer(var1, var6);
         if (var7 != null) {
            var4.add(var7);
         }

         ++var5;
      }

      ModelRenderer[] var9 = (ModelRenderer[])var4.toArray(new ModelRenderer[var4.size()]);
      return var9;
   }
}
