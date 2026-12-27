package client.util;

import client.minecraft.IVariableProvider;
import client.minecraft.ModelPart;
import client.minecraft.ModelPartExpression;
import client.minecraft.ModelPartField;
import client.minecraft.NullVariableProvider;
import client.minecraft.ShaderExpressionValue;
import client.minecraft.optifine.ModelFactory;
import client.misc.CustomEntityModel;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;

public class ModelPartResolver implements ModelFactory {
   public CustomEntityModel customEntityModel;
   public ModelBase modelBase;
   public ModelPart[] modelPartArray;
   public ModelRenderer modelRenderer;
   public ModelRenderer modelRenderer_2;
   public IVariableProvider iVariableProvider;

   public ModelPartResolver(CustomEntityModel var1, ModelBase var2, ModelPart[] var3) {
      this.customEntityModel = var1;
      this.modelBase = var2;
      this.modelPartArray = var3;
      Class var5 = var1.getClazz();
      if (TileEntity.class.isAssignableFrom(var5)) {
         this.iVariableProvider = new NullVariableProvider();
      } else {
         this.iVariableProvider = new ExpressionResolver();
      }

   }

   public ShaderExpressionValue computeShaderExpressionValue(String var1) {
      ModelPartExpression var2 = this.computeModelPartExpression(var1);
      if (var2 != null) {
         return var2;
      } else {
         ShaderExpressionValue var3 = this.iVariableProvider.computeShaderExpressionValue(var1);
         return var3 != null ? var3 : null;
      }
   }

   public ModelRenderer computeModelRenderer(String var1) {
      if (var1 == null) {
         return null;
      } else if (var1.indexOf(":") >= 0) {
         String[] var8 = Config.tokenize(var1, ":");
         ModelRenderer var9 = this.computeModelRenderer(var8[0]);

         for(int var10 = 1; var10 < var8.length; ++var10) {
            String var11 = var8[var10];
            ModelRenderer var12 = var9.M(var11);
            if (var12 == null) {
               return null;
            }

            var9 = var12;
         }

         return var9;
      } else if (this.modelRenderer != null && var1.equals("this")) {
         return this.modelRenderer;
      } else if (this.modelRenderer_2 != null && var1.equals("part")) {
         return this.modelRenderer_2;
      } else {
         ModelRenderer var3 = this.customEntityModel.computeModelRenderer(this.modelBase, var1);
         if (var3 != null) {
            return var3;
         } else {
            for(int var4 = 0; var4 < this.modelPartArray.length; ++var4) {
               ModelPart var5 = this.modelPartArray[var4];
               ModelRenderer var6 = var5.getModelRenderer();
               if (var1.equals(var6.C2())) {
                  return var6;
               }

               ModelRenderer var7 = var6.M(var1);
               if (var7 != null) {
                  return var7;
               }
            }

            return null;
         }
      }
   }

   public ModelPartExpression computeModelPartExpression(String var1) {
      String[] var2 = Config.tokenize(var1, ".");
      if (var2.length != 2) {
         return null;
      } else {
         String var3 = var2[0];
         String var4 = var2[1];
         ModelRenderer var5 = this.computeModelRenderer(var3);
         if (var5 == null) {
            return null;
         } else {
            ModelPartField var6 = ModelPartField.computeModelPartField(var4);
            return var6 == null ? null : new ModelPartExpression(var1, var5, var6);
         }
      }
   }

   public void setModelRenderer_2(ModelRenderer var1) {
      this.modelRenderer_2 = var1;
   }

   public void setModelRenderer(ModelRenderer var1) {
      this.modelRenderer = var1;
   }
}
