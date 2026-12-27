package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBat;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderBat;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.passive.EntityBat;

public class CustomBatModel extends CustomEntityModel {
   public CustomBatModel() {
      super(EntityBat.class, "bat", 0.25F);
   }

   public ModelBase getModelBase() {
      return new ModelBat();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelBat var3)) {
         return null;
      } else {
         return var2.equals("head") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup, 0) : (var2.equals("body") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup, 1) : (var2.equals("right_wing") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup, 2) : (var2.equals("left_wing") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup, 3) : (var2.equals("outer_right_wing") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup, 4) : (var2.equals("outer_left_wing") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup, 5) : null)))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "body", "right_wing", "left_wing", "outer_right_wing", "outer_left_wing"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderBat var4 = new RenderBat(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
