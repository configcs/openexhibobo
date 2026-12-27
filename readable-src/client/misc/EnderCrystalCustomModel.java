package client.misc;

import client.minecraft.ModelTextureBinding;
import client.minecraft.Reflector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelEnderCrystal;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.RenderEnderCrystal;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.src.Config;

public class EnderCrystalCustomModel extends CustomEntityModel {
   public EnderCrystalCustomModel() {
      this("end_crystal");
   }

   public EnderCrystalCustomModel(String var1) {
      super(EntityEnderCrystal.class, var1, 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelEnderCrystal(0.0F, true);
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelEnderCrystal var3)) {
         return null;
      } else {
         return var2.equals("cube") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_3, 0) : (var2.equals("glass") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_3, 1) : (var2.equals("base") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectionFieldGroup_3, 2) : null));
      }
   }

   public String[] getTextArray() {
      return new String[]{"cube", "glass", "base"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      Render var4 = (Render)var3.G().get(EntityEnderCrystal.class);
      if (!(var4 instanceof RenderEnderCrystal var5)) {
         Config.warn("Not an instance of RenderEnderCrystal: " + String.valueOf(var4));
         return null;
      } else if (!Reflector.reflectorField_38.exists()) {
         Config.warn("Field not found: RenderEnderCrystal.modelEnderCrystal");
         return null;
      } else {
         Reflector.setFieldValue(var5, Reflector.reflectorField_38, var1);
         var5.shadowSize = var2;
         return var5;
      }
   }
}
