package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderDragon;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.boss.EntityDragon;

public class ModelAdapterDragon extends CustomEntityModel {
   public ModelAdapterDragon() {
      super(EntityDragon.class, "dragon", 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelDragon(0.0F);
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelDragon var3)) {
         return null;
      } else {
         return var2.equals("head") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 0) : (var2.equals("spine") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 1) : (var2.equals("jaw") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 2) : (var2.equals("body") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 3) : (var2.equals("rear_leg") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 4) : (var2.equals("front_leg") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 5) : (var2.equals("rear_leg_tip") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 6) : (var2.equals("front_leg_tip") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 7) : (var2.equals("rear_foot") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 8) : (var2.equals("front_foot") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 9) : (var2.equals("wing") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 10) : (var2.equals("wing_tip") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_2, 11) : null)))))))))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "spine", "jaw", "body", "rear_leg", "front_leg", "rear_leg_tip", "front_leg_tip", "rear_foot", "front_foot", "wing", "wing_tip"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderDragon var4 = new RenderDragon(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
