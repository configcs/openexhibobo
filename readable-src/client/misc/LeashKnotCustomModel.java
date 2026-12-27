package client.misc;

import client.minecraft.ModelTextureBinding;
import client.minecraft.Reflector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelLeashKnot;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderLeashKnot;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.src.Config;

public class LeashKnotCustomModel extends CustomEntityModel {
   public LeashKnotCustomModel() {
      super(EntityLeashKnot.class, "lead_knot", 0.0F);
   }

   public ModelBase getModelBase() {
      return new ModelLeashKnot();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelLeashKnot var3)) {
         return null;
      } else {
         return var2.equals("knot") ? var3.t : null;
      }
   }

   public String[] getTextArray() {
      return new String[]{"knot"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderLeashKnot var4 = new RenderLeashKnot(var3);
      if (!Reflector.reflectorField_46.exists()) {
         Config.warn("Field not found: RenderLeashKnot.leashKnotModel");
         return null;
      } else {
         Reflector.setFieldValue(var4, Reflector.reflectorField_46, var1);
         var4.shadowSize = var2;
         return var4;
      }
   }
}
