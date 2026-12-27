package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.passive.EntityWolf;

public class ModelWolf extends CustomEntityModel {
   public ModelWolf() {
      super(EntityWolf.class, "wolf", 0.5F);
   }

   public ModelBase getModelBase() {
      return new net.minecraft.client.model.ModelWolf();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof net.minecraft.client.model.ModelWolf var3)) {
         return null;
      } else {
         return var2.equals("head") ? var3.wolfHeadMain : (var2.equals("body") ? var3.s : (var2.equals("leg1") ? var3.f : (var2.equals("leg2") ? var3.r : (var2.equals("leg3") ? var3.q : (var2.equals("leg4") ? var3.X : (var2.equals("tail") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectorField_57) : (var2.equals("mane") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectorField_58) : null)))))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"head", "body", "leg1", "leg2", "leg3", "leg4", "tail", "mane"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderWolf var4 = new RenderWolf(var3, var1, var2);
      return var4;
   }
}
