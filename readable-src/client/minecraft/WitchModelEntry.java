package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWitch;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderWitch;
import net.minecraft.entity.monster.EntityWitch;

public class WitchModelEntry extends CustomEntityModel {
   public WitchModelEntry() {
      super(EntityWitch.class, "witch", 0.5F);
   }

   public ModelBase getModelBase() {
      return new ModelWitch(0.0F);
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelWitch var3)) {
         return null;
      } else {
         return var2.equals("mole") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectorField_53) : (var2.equals("hat") ? (ModelRenderer)Reflector.getFieldValue(var3, Reflector.reflectorField_54) : (var2.equals("head") ? var3.villagerHead : (var2.equals("body") ? var3.villagerBody : (var2.equals("arms") ? var3.villagerArms : (var2.equals("left_leg") ? var3.leftVillagerLeg : (var2.equals("right_leg") ? var3.rightVillagerLeg : (var2.equals("nose") ? var3.U : null)))))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"mole", "head", "body", "arms", "right_leg", "left_leg", "nose"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      RenderManager var3 = Minecraft.getMinecraft().getRenderManager();
      RenderWitch var4 = new RenderWitch(var3);
      var4.mainModel = var1;
      var4.shadowSize = var2;
      return var4;
   }
}
